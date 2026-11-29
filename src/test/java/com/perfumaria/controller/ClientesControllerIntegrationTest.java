package com.perfumaria.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.perfumaria.dto.cliente.ClienteRequestDTO;
import com.perfumaria.dto.endereco.EnderecoRequestDTO;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integração do {@link ClientesController} executados contra o
 * contexto completo do Spring Boot, incluindo o filtro JWT, o
 * {@code AuthenticationManager} e o banco H2 carregado por {@code datah2.sql}.
 *
 * <p>Cobre os casos CT-CLIENTES-* do CSV, com foco principal nos cenários de
 * integração (CT-CLIENTES-038 até 044) e nos contratos de resposta.</p>
 *
 * <p>Os testes executam a cadeia de filtros e a autorização por método do
 * Spring Security. A matriz de perfis usa o contexto de autenticação de teste
 * com identidades existentes no H2, e requisições anônimas verificam o contrato
 * 401.</p>
 */
@SpringBootTest
@ActiveProfiles("test")
@WithMockUser(username = "admin@perfumaria.com", roles = "ADMIN")
@DisplayName("ClientesController - Testes de Integração")
class ClientesControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).apply(springSecurity()).build();
    }

    private ClienteRequestDTO buildClienteRequest(String nome, String telefone) {
        ClienteRequestDTO request = new ClienteRequestDTO();
        request.setNome(nome);
        request.setCpf("529.982.247-25");
        request.setTelefone(telefone);
        request.setEmail("cliente." + UUID.randomUUID() + "@example.com");

        EnderecoRequestDTO endereco = new EnderecoRequestDTO();
        endereco.setLogradouro("Av. Paulista");
        endereco.setNumero("1000");
        endereco.setComplemento("Sala 1");
        endereco.setCep("01310-100");
        endereco.setBairro("Bela Vista");
        endereco.setCidade("Sao Paulo");
        endereco.setUf("SP");
        request.setEndereco(endereco);

        return request;
    }

    /** Cria um cliente novo via API com telefone único e devolve o id criado. */
    private long criarClienteRetornandoId(String nome) throws Exception {
        // Telefone aleatório (11 dígitos)
        String telUnico = "11" + (long) (Math.random() * 900_000_000L + 100_000_000L);
        // Nome único curto (a coluna NOME tem VARCHAR(45))
        String nomeUnico = (nome + " " + UUID.randomUUID().toString().substring(0, 6));
        if (nomeUnico.length() > 40) {
            nomeUnico = nomeUnico.substring(0, 40);
        }
        ClienteRequestDTO req = buildClienteRequest(nomeUnico, telUnico);
        MvcResult result = mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("id").asLong();
    }

    @Nested
    @DisplayName("Permissoes e isolamento por organizacao")
    class PermissoesEOrganizacao {

        @Test
        @Transactional
        @WithMockUser(username = "carlos@perfumaria.com", roles = "FUNCIONARIO")
        @DisplayName("FUNCIONARIO pode selecionar cliente, cadastrar pelo PDV e registrar venda")
        void funcionarioPodeUsarClientesNoFluxoDeVenda() throws Exception {
            mockMvc.perform(get("/clientes")
                            .param("page", "0")
                            .param("size", "100")
                            .param("status", "1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].status").value(1))
                    .andExpect(jsonPath("$.content[*].nome",
                            org.hamcrest.Matchers.hasItem("Maria Silva")));

            ClienteRequestDTO request = buildClienteRequest(
                    "Cliente PDV " + UUID.randomUUID().toString().substring(0, 6),
                    "11" + (long) (Math.random() * 900_000_000L + 100_000_000L));
            MvcResult cadastro = mockMvc.perform(post("/clientes")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andReturn();

            long clienteId = objectMapper.readTree(cadastro.getResponse().getContentAsString())
                    .get("id").asLong();
            Integer organizacaoUsuario = jdbcTemplate.queryForObject(
                    "select fkOrganizacao from Usuario where email = ?",
                    Integer.class, "carlos@perfumaria.com");
            Integer organizacaoCliente = jdbcTemplate.queryForObject(
                    "select fkOrganizacao from Cliente where idCliente = ?",
                    Integer.class, clienteId);
            assertEquals(organizacaoUsuario, organizacaoCliente,
                    "O cliente deve ser associado à organização do funcionário autenticado");

            mockMvc.perform(post("/vendas")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"clienteId":%d,"forma":"Pix","tipoVenda":"PRESENCIAL",
                                     "itens":[{"produtoId":1,"quantidade":1}]}
                                    """.formatted(clienteId)))
                    .andExpect(status().isCreated());
        }

        @Test
        @Transactional
        @WithMockUser(username = "carlos@perfumaria.com", roles = "FUNCIONARIO")
        @DisplayName("FUNCIONARIO recebe os mesmos erros de validação e duplicidade no cadastro PDV")
        void funcionarioRecebe400E409AoCadastrarClienteInvalidoOuDuplicado() throws Exception {
            mockMvc.perform(post("/clientes")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"nome":"","telefone":"11912345678","email":"invalido"}
                                    """))
                    .andExpect(status().isBadRequest());

            mockMvc.perform(post("/clientes")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"nome":"Telefone duplicado","telefone":"11999998888","cpf":"52998224725",
                                     "email":"%s"}
                                    """.formatted(UUID.randomUUID() + "@example.com")))
                    .andExpect(status().isConflict());
        }

        @Test
        @Transactional
        @WithMockUser(username = "carlos@perfumaria.com", roles = "FUNCIONARIO")
        @DisplayName("FUNCIONARIO permanece restrito às operações administrativas de clientes")
        void funcionarioNaoPodeAlterarOuInativarClienteAdministrativamente() throws Exception {
            long clienteId = jdbcTemplate.queryForObject(
                    "select idCliente from Cliente where email = ?",
                    Long.class, "maria@email.com");
            ClienteRequestDTO request = buildClienteRequest("Maria Silva", "11999998888");
            String payload = objectMapper.writeValueAsString(request);

            mockMvc.perform(get("/clientes/{id}", clienteId))
                    .andExpect(status().isForbidden());
            mockMvc.perform(put("/clientes/{id}", clienteId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(payload))
                    .andExpect(status().isForbidden());
            mockMvc.perform(delete("/clientes/{id}", clienteId))
                    .andExpect(status().isForbidden());
            mockMvc.perform(patch("/clientes/{id}/reativar", clienteId))
                    .andExpect(status().isForbidden());
        }

        @Test
        @Transactional
        @WithMockUser(username = "carlos@perfumaria.com", roles = "FUNCIONARIO")
        @DisplayName("FUNCIONARIO não pode consultar nem vender clientes de outra organização")
        void funcionarioNaoAcessaClienteDeOutraOrganizacao() throws Exception {
            String sufixo = UUID.randomUUID().toString();
            String nomeOrganizacao = "Outra " + sufixo.substring(0, 8);
            jdbcTemplate.update("insert into Organizacao (nome, limite) values (?, ?)",
                    nomeOrganizacao, 10);
            Integer outraOrganizacao = jdbcTemplate.queryForObject(
                    "select idOrganizacao from Organizacao where nome = ?",
                    Integer.class, nomeOrganizacao);
            jdbcTemplate.update("""
                    insert into Cliente
                        (nome, dataCadastro, telefone, email, status, fkOrganizacao)
                    values (?, CURRENT_DATE, ?, ?, 1, ?)
                    """,
                    "Cliente isolado", "11" + (long) (Math.random() * 900_000_000L + 100_000_000L),
                    sufixo + "@example.com", outraOrganizacao);
            Long clienteOutraOrganizacao = jdbcTemplate.queryForObject(
                    "select idCliente from Cliente where email = ?",
                    Long.class, sufixo + "@example.com");

            mockMvc.perform(get("/clientes")
                            .param("page", "0")
                            .param("size", "100")
                            .param("status", "1")
                            .param("busca", sufixo))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalElements").value(0));

            mockMvc.perform(post("/vendas")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"clienteId":%d,"forma":"Pix","tipoVenda":"PRESENCIAL",
                                     "itens":[{"produtoId":1,"quantidade":1}]}
                                    """.formatted(clienteOutraOrganizacao)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @Transactional
        @DisplayName("Listagem e cadastro de clientes exigem autenticação")
        void listagemECadastroDeClientesExigemAutenticacao() throws Exception {
            mockMvc.perform(get("/clientes").with(anonymous()))
                    .andExpect(status().isUnauthorized());
            mockMvc.perform(post("/clientes")
                            .with(anonymous())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(buildClienteRequest(
                                    "Cliente anonimo", "11912345678"))))
                    .andExpect(status().isUnauthorized());
        }
    }

    // ============================================================
    // GET /clientes
    // ============================================================
    @Nested
    @DisplayName("GET /clientes")
    class ListarClientes {

        @Test
        @DisplayName("CT-CLIENTES-001/006: retorna 200 com lista de clientes (formato JSON, contrato)")
        void listarRetornaArrayJson() throws Exception {
            mockMvc.perform(get("/clientes"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.number").value(0))
                    .andExpect(jsonPath("$.size").value(20))
                    .andExpect(jsonPath("$.content[0].id").exists())
                    .andExpect(jsonPath("$.content[0].nome").exists())
                    .andExpect(jsonPath("$.content[0].telefone").exists())
                    .andExpect(jsonPath("$.content[0].email").exists())
                    .andExpect(jsonPath("$.content[0].status").exists());
        }

        @Test
        @DisplayName("busca por nome preserva status e paginação")
        void deveBuscarPorNomeMantendoStatusEPaginacao() throws Exception {
            assertBuscaRetornaCliente("mArIa", "Maria Silva");
        }

        @Test
        @DisplayName("busca por email preserva status e paginação")
        void deveBuscarPorEmailMantendoStatusEPaginacao() throws Exception {
            assertBuscaRetornaCliente("JOAO@EMAIL.COM", "Joao Santos");
        }

        @Test
        @DisplayName("busca por telefone preserva status e paginação")
        void deveBuscarPorTelefoneMantendoStatusEPaginacao() throws Exception {
            assertBuscaRetornaCliente("11977776666", "Ana Oliveira");
        }

        private void assertBuscaRetornaCliente(String busca, String nomeEsperado) throws Exception {
            mockMvc.perform(get("/clientes")
                            .param("page", "0")
                            .param("size", "1")
                            .param("status", "1")
                            .param("busca", busca))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.number").value(0))
                    .andExpect(jsonPath("$.size").value(1))
                    .andExpect(jsonPath("$.totalElements").value(1))
                    .andExpect(jsonPath("$.content[0].nome").value(nomeEsperado));
        }
    }

    // ============================================================
    // POST /clientes
    // ============================================================
    @Nested
    @DisplayName("POST /clientes")
    class CriarCliente {

        @Test
        @DisplayName("CT-CLIENTES-007/015: cria cliente com 201 e contrato ClienteResponseDTO")
        void criarRetorna201EContrato() throws Exception {
            // Arrange
            ClienteRequestDTO req = buildClienteRequest("Carlos Souza", "11955554444");

            // Act + Assert
            mockMvc.perform(post("/clientes")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").exists())
                    .andExpect(jsonPath("$.nome").value("Carlos Souza"))
                    .andExpect(jsonPath("$.cpf").value("52998224725"))
                    .andExpect(jsonPath("$.telefone").value("11955554444"))
                    .andExpect(jsonPath("$.dataCadastro").exists())
                    .andExpect(jsonPath("$.status").value(1))
                    .andExpect(jsonPath("$.endereco").exists())
                    .andExpect(jsonPath("$.endereco.cep").value("01310-100"));
        }

        @Test
        @Transactional
        @DisplayName("CPF obrigatório e persistido ao atualizar cliente legado")
        void exigeCpfEAtualizaClienteLegado() throws Exception {
            long id = jdbcTemplate.queryForObject("select idCliente from Cliente where email = ?",
                    Long.class, "maria@email.com");
            ClienteRequestDTO request = buildClienteRequest("Maria Silva", "11999998888");
            request.setEmail("maria@email.com");
            request.setCpf(null);
            mockMvc.perform(put("/clientes/{id}", id).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
            request.setCpf("11111111111");
            mockMvc.perform(put("/clientes/{id}", id).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
            request.setCpf("529.982.247-25");
            mockMvc.perform(put("/clientes/{id}", id).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.cpf").value("52998224725"));
            entityManager.flush();
            entityManager.clear();
            mockMvc.perform(get("/clientes/{id}", id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.cpf").value("52998224725"));
        }

        @Test
        @Transactional
        @DisplayName("Cadastro rejeita CPF ausente ou inválido")
        void cadastroExigeCpfValido() throws Exception {
            ClienteRequestDTO request = buildClienteRequest("Cliente CPF", "11911112222");
            for (String cpf : new String[] { null, "123", "52998224726", "00000000000" }) {
                request.setCpf(cpf);
                mockMvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                        .andExpect(status().isBadRequest());
            }
        }

        @Test
        @DisplayName("CT-CLIENTES-013: telefone duplicado retorna 409")
        void criarComTelefoneDuplicadoRetorna409() throws Exception {
            // Arrange — telefone existente em datah2.sql (Maria Silva = 11999998888)
            ClienteRequestDTO req = buildClienteRequest("Outra Pessoa", "11999998888");

            // Act + Assert
            mockMvc.perform(post("/clientes")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isConflict());
        }

        @Test
        @DisplayName("CT-CLIENTES-009: corpo vazio retorna 400")
        void criarComCorpoVazioRetorna400() throws Exception {
            mockMvc.perform(post("/clientes")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-CLIENTES-014: JSON malformado retorna 400")
        void criarComJsonMalformadoRetorna400() throws Exception {
            mockMvc.perform(post("/clientes")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nome\":"))
                    .andExpect(status().isBadRequest());
        }

        // CT-CLIENTES-010: campos obrigatórios ausentes
        static Stream<Arguments> camposObrigatoriosAusentes() {
            return Stream.of(
                    Arguments.of("CT-CLIENTES-010 - sem nome", "{\"telefone\":\"11900001111\"}"),
                    Arguments.of("CT-CLIENTES-010 - sem telefone", "{\"nome\":\"Teste\"}"),
                    Arguments.of("CT-CLIENTES-010 - todos ausentes", "{}")
            );
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("camposObrigatoriosAusentes")
        @DisplayName("Campos obrigatórios ausentes retornam 400")
        void camposObrigatoriosAusentesRetornam400(String descricao, String payload) throws Exception {
            mockMvc.perform(post("/clientes")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(payload))
                    .andExpect(status().isBadRequest());
        }
    }

    // ============================================================
    // GET /clientes?nome=
    // ============================================================
    @Nested
    @DisplayName("GET /clientes?nome=")
    class BuscarPorNome {

        @Test
        @DisplayName("CT-CLIENTES-016/017: busca parcial retorna clientes correspondentes")
        void buscaParcialRetornaCorrespondentes() throws Exception {
            // datah2.sql contém "Maria Silva", "Joao Santos", "Ana Oliveira"
                mockMvc.perform(get("/clientes").param("nome", "  AnA  "))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content[0].nome", org.hamcrest.Matchers.containsStringIgnoringCase("ana")));
        }

        @Test
        @DisplayName("CT-CLIENTES-018: termo sem resultados retorna lista vazia")
        void termoSemMatchesRetornaVazio() throws Exception {
                mockMvc.perform(get("/clientes").param("nome", "xyz_nao_existe_zzz"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content.length()").value(0));
        }

        @Test
        @DisplayName("CT-CLIENTES-019: parâmetro nome ausente retorna listagem completa")
        void parametroAusenteRetornaListagemCompleta() throws Exception {
            mockMvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
        }

        @Test
        @DisplayName("CT-CLIENTES-020: parâmetro nome vazio não aplica filtro")
        void parametroVazioNaoAplicaFiltro() throws Exception {
            mockMvc.perform(get("/clientes").param("nome", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
        }

        @Test
        @DisplayName("endpoint legado não possui mais handler de busca")
        void endpointLegadoFoiRemovido() throws Exception {
            mockMvc.perform(get("/clientes/busca").param("nome", "ana"))
                    .andExpect(status().isNotFound());
        }
    }

    // ============================================================
    // PUT /clientes/{id}
    // ============================================================
    @Nested
    @DisplayName("PUT /clientes/{id}")
    class AtualizarCliente {

        @Test
        @DisplayName("CT-CLIENTES-024/032: atualizar cliente existente retorna 200 e dados refletidos")
        void atualizarClienteExistente() throws Exception {
            // Arrange — cria um cliente para evitar conflito com dados base
            long id = criarClienteRetornandoId("Atualizar Original");

            ClienteRequestDTO update = buildClienteRequest("Atualizar Modificado", "11900007777");

            // Act + Assert
            mockMvc.perform(put("/clientes/{id}", id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(update)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id))
                    .andExpect(jsonPath("$.nome").value("Atualizar Modificado"))
                    .andExpect(jsonPath("$.telefone").value("11900007777"))
                    .andExpect(jsonPath("$.endereco.cep").value("01310-100"));
        }

        @Test
        @DisplayName("CT-CLIENTES-025: atualizar inexistente retorna 404")
        void atualizarInexistenteRetorna404() throws Exception {
            ClienteRequestDTO req = buildClienteRequest("Fantasma", "11900008888");
            mockMvc.perform(put("/clientes/{id}", 999_999L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-CLIENTES-027: corpo vazio retorna 400")
        void atualizarComCorpoVazioRetorna400() throws Exception {
            mockMvc.perform(put("/clientes/{id}", 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-CLIENTES-029: ID textual retorna 404")
        void idTextualRetorna404() throws Exception {
            ClienteRequestDTO req = buildClienteRequest("Teste", "11900009999");
            mockMvc.perform(put("/clientes/{id}", "abc")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isNotFound());
        }
    }

        @Nested
        @Transactional
        @DisplayName("PATCH /clientes/{id}/reativar")
        class ReativarCliente {

        @Test
        void deveReativarAposSoftDeleteEPreservarDados() throws Exception {
            long id = criarClienteRetornandoId("Reativar");
            MvcResult original = mockMvc.perform(get("/clientes/{id}", id))
                .andExpect(status().isOk()).andReturn();
            String dadosOriginais = original.getResponse().getContentAsString();
            String email = objectMapper.readTree(dadosOriginais).get("email").asText();

            mockMvc.perform(delete("/clientes/{id}", id))
                .andExpect(status().isNoContent());
            mockMvc.perform(get("/clientes/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(0));
            mockMvc.perform(get("/clientes").param("status", "0").param("busca", email))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(id));

            mockMvc.perform(patch("/clientes/{id}/reativar", id))
                .andExpect(status().isOk())
                .andExpect(content().json(dadosOriginais));

            entityManager.flush();
            entityManager.clear();
            mockMvc.perform(get("/clientes/{id}", id))
                .andExpect(status().isOk())
                .andExpect(content().json(dadosOriginais));
            mockMvc.perform(get("/clientes").param("status", "1").param("busca", email))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(id));
            mockMvc.perform(get("/clientes").param("status", "0").param("busca", email))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
        }

        @Test
        void deveAceitarReativacaoRepetidaDeClienteAtivo() throws Exception {
            long id = criarClienteRetornandoId("Reativar Ativo");
            MvcResult primeira = mockMvc.perform(patch("/clientes/{id}/reativar", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(1)).andReturn();

            mockMvc.perform(patch("/clientes/{id}/reativar", id))
                .andExpect(status().isOk())
                .andExpect(content().json(primeira.getResponse().getContentAsString()));
        }

        @Test
        void deveRetornar404ParaClienteInexistente() throws Exception {
            mockMvc.perform(patch("/clientes/{id}/reativar", 999_999L))
                .andExpect(status().isNotFound());
        }

        @Test
        void deveRetornar404ParaIdTextual() throws Exception {
            mockMvc.perform(patch("/clientes/{id}/reativar", "abc"))
                .andExpect(status().isNotFound());
        }

        @Test
        void deveRejeitarReativacaoSemAutenticacao() throws Exception {
            long id = criarClienteRetornandoId("Reativar Anonimo");
            mockMvc.perform(delete("/clientes/{id}", id))
                .andExpect(status().isNoContent());

            mockMvc.perform(patch("/clientes/{id}/reativar", id).with(anonymous()))
                .andExpect(status().isUnauthorized());

            mockMvc.perform(get("/clientes/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(0));
        }

        @Test
        void deveRejeitarReativacaoSemPerfilAdmin() throws Exception {
            long id = criarClienteRetornandoId("Reativar Proibido");
            mockMvc.perform(delete("/clientes/{id}", id))
                .andExpect(status().isNoContent());

            mockMvc.perform(patch("/clientes/{id}/reativar", id)
                    .with(user("vendedor").roles("VENDEDOR")))
                .andExpect(status().isForbidden());

            mockMvc.perform(get("/clientes/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(0));
        }
        }

        // ============================================================
        // DELETE /clientes/{id}
    // ============================================================
    @Nested
    @DisplayName("DELETE /clientes/{id}")
    class RemoverCliente {

        @Test
        @DisplayName("CT-CLIENTES-033: remover cliente existente retorna 204")
        void removerClienteExistente() throws Exception {
            long id = criarClienteRetornandoId("Para Remover");
            mockMvc.perform(delete("/clientes/{id}", id))
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("CT-CLIENTES-034: remover inexistente retorna 404")
        void removerInexistenteRetorna404() throws Exception {
            mockMvc.perform(delete("/clientes/{id}", 999_999L))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-CLIENTES-037: ID textual retorna 404")
        void idTextualRetorna404() throws Exception {
            mockMvc.perform(delete("/clientes/{id}", "abc"))
                .andExpect(status().isNotFound());
        }
    }

    // ============================================================
    // Cenários de integração entre endpoints (CT-038 até CT-044)
    // ============================================================
    @Nested
    @DisplayName("Integração entre endpoints")
    class FluxosCompletos {

        @Test
        @DisplayName("CT-CLIENTES-039: cliente criado consta na listagem")
        void clienteCriadoConstaNaListagem() throws Exception {
            // Arrange
            String nomeBase = "IntList";
            long id = criarClienteRetornandoId(nomeBase);

            // Act + Assert
            MvcResult listResult = mockMvc.perform(get("/clientes"))
                    .andExpect(status().isOk()).andReturn();
            String body = listResult.getResponse().getContentAsString();
            assertTrue(body.contains("\"id\":" + id), "Cliente recém-criado deveria aparecer na listagem");
        }

        @Test
        @DisplayName("CT-CLIENTES-040: cliente criado aparece na busca por nome")
        void clienteCriadoApareceNaBusca() throws Exception {
            // Arrange
            String nomeUnico = "Bsc" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
            criarClienteRetornandoId(nomeUnico);

            // Act + Assert
                mockMvc.perform(get("/clientes").param("nome", nomeUnico))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));
        }

        @Test
        @DisplayName("CT-CLIENTES-041/042: atualização reflete na listagem e busca por nome")
        void atualizacaoRefleteEmListagemEBusca() throws Exception {
            // Arrange
            long id = criarClienteRetornandoId("Antes");
            String novoNome = "Dps" + UUID.randomUUID().toString().substring(0, 6);
            ClienteRequestDTO update = buildClienteRequest(novoNome, "11" + (long) (Math.random() * 900_000_000L + 100_000_000L));

            // Act
            mockMvc.perform(put("/clientes/{id}", id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(update)))
                    .andExpect(status().isOk());

            // Assert — listagem
            MvcResult listResult = mockMvc.perform(get("/clientes"))
                    .andExpect(status().isOk()).andReturn();
            assertTrue(listResult.getResponse().getContentAsString().contains(novoNome),
                    "Nome atualizado deveria aparecer na listagem");

            // Assert — busca por nome
                mockMvc.perform(get("/clientes").param("nome", novoNome))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)))
                    .andExpect(jsonPath("$.content[0].nome").value(novoNome));
        }

        @Test
        @DisplayName("CT-CLIENTES-038/043/044: cliente removido não permanece acessível em listagem nem busca")
        void clienteRemovidoNaoApareceMaisNaListagemNemBusca() throws Exception {
            // Arrange
            String nomeUnico = "Rem" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
            long id = criarClienteRetornandoId(nomeUnico);

            // Act
            mockMvc.perform(delete("/clientes/{id}", id))
                    .andExpect(status().isNoContent());

            // Assert — busca pelo nome único: se ainda aparecer, deve estar inativo (status=0)
                MvcResult buscaResult = mockMvc.perform(get("/clientes").param("nome", nomeUnico))
                    .andExpect(status().isOk()).andReturn();
            JsonNode body = objectMapper.readTree(buscaResult.getResponse().getContentAsString());
                for (JsonNode item : body.get("content")) {
                if (item.get("id").asLong() == id) {
                    assertEquals(0, item.get("status").asInt(),
                            "Cliente removido deveria estar inativo (status=0) na busca");
                }
            }
        }
    }
}
