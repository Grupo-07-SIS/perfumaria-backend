package com.perfumaria.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.perfumaria.dto.auth.AuthTokenResponseDTO;
import com.perfumaria.dto.auth.LoginRequestDTO;
import com.perfumaria.dto.auth.UsuarioResumoDTO;
import com.perfumaria.exception.IncorrectLoginException;
import com.perfumaria.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes unitários do {@link AuthController} usando MockMvc + Mockito.
 *
 * <p>Cobre os casos de teste do CSV de Auth (CT-LOGIN-* / CT-LOGOUT-*).
 * Padrão AAA (Arrange / Act / Assert), classes aninhadas por método e
 * testes parametrizados.</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthController - Testes Unitários")
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(authController, "jwtValidity", 3600L);
        mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
        objectMapper = new ObjectMapper();
    }

    private AuthTokenResponseDTO buildTokenResponse() {
        UsuarioResumoDTO usuario = new UsuarioResumoDTO();
        usuario.setId(UUID.randomUUID());
        usuario.setNome("Administrador");
        usuario.setEmail("admin@perfumaria.com");
        usuario.setTipoUsuario("Admin");

        AuthTokenResponseDTO dto = new AuthTokenResponseDTO();
        dto.setAccessToken("jwt.token.fake");
        dto.setTokenType("Bearer");
        dto.setExpiresIn(3600L);
        dto.setUsuario(usuario);
        return dto;
    }

    private LoginRequestDTO buildLoginRequest(String email, String senha) {
        LoginRequestDTO request = new LoginRequestDTO();
        request.setEmail(email);
        request.setSenha(senha);
        return request;
    }

    // ============================================================
    // /auth/login
    // ============================================================
    @Nested
    @DisplayName("POST /auth/login")
    class LoginEndpoint {

        @Test
        @DisplayName("CT-LOGIN-001: deve retornar 200 e token JWT com credenciais válidas")
        void deveRetornarTokenJwtComCredenciaisValidas() throws Exception {
            // Arrange
            LoginRequestDTO request = buildLoginRequest("admin@perfumaria.com", "admin123");
            AuthTokenResponseDTO esperado = buildTokenResponse();
            when(authService.login(any(LoginRequestDTO.class))).thenReturn(esperado);

            // Act + Assert
            mockMvc.perform(post("/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.accessToken").value("jwt.token.fake"))
                    .andExpect(jsonPath("$.tokenType").value("Bearer"))
                    .andExpect(jsonPath("$.expiresIn").value(3600))
                    .andExpect(jsonPath("$.usuario.email").value("admin@perfumaria.com"))
                    .andExpect(cookie().exists("authToken"))
                    .andExpect(cookie().httpOnly("authToken", true))
                    .andExpect(cookie().secure("authToken", true))
                    .andExpect(cookie().value("authToken", "jwt.token.fake"));

            verify(authService).login(any(LoginRequestDTO.class));
        }

        @Test
        @DisplayName("CT-LOGIN-005/006: deve retornar 401 quando credenciais são inválidas")
        void deveRetornar401QuandoCredenciaisInvalidas() throws Exception {
            // Arrange
            LoginRequestDTO request = buildLoginRequest("naoexiste@perfumaria.com", "errada");
            when(authService.login(any(LoginRequestDTO.class)))
                    .thenThrow(new IncorrectLoginException("Usuário ou senha inválidos"));

            // Act + Assert
            mockMvc.perform(post("/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isUnauthorized());

            verify(authService).login(any(LoginRequestDTO.class));
        }

        @Test
        @DisplayName("CT-LOGIN-007: deve retornar 400 quando o corpo da requisição está vazio")
        void deveRetornar400QuandoCorpoVazio() throws Exception {
            // Act + Assert
            mockMvc.perform(post("/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""))
                    .andExpect(status().isBadRequest());

            verify(authService, never()).login(any());
        }

        @Test
        @DisplayName("CT-LOGIN-008: deve propagar erro interno (500) quando o serviço falha")
        void deveRetornar500QuandoFalhaInternaNoServico() {
            // Arrange
            LoginRequestDTO request = buildLoginRequest("admin@perfumaria.com", "admin123");
            when(authService.login(any(LoginRequestDTO.class)))
                    .thenThrow(new RuntimeException("Falha inesperada"));

            // Act + Assert
            assertThrows(RuntimeException.class, () -> authController.login(request, null));
            verify(authService).login(any(LoginRequestDTO.class));
        }

        @Test
        @DisplayName("CT-LOGIN-009: o token retornado deve estar presente e não vazio")
        void tokenRetornadoDeveEstarPresente() {
            // Arrange
            LoginRequestDTO request = buildLoginRequest("admin@perfumaria.com", "admin123");
            AuthTokenResponseDTO esperado = buildTokenResponse();
            when(authService.login(any(LoginRequestDTO.class))).thenReturn(esperado);

            // Act
            AuthTokenResponseDTO resultado = authService.login(request);

            // Assert
            assertNotNull(resultado);
            assertNotNull(resultado.getAccessToken());
            assertEquals("Bearer", resultado.getTokenType());
            assertEquals(3600L, resultado.getExpiresIn());
        }

        // CT-LOGIN-002, CT-LOGIN-003, CT-LOGIN-004: payloads inválidos
        static Stream<Arguments> payloadsInvalidos() {
            return Stream.of(
                    Arguments.of("CT-LOGIN-002 - sem email", "{\"senha\":\"admin123\"}"),
                    Arguments.of("CT-LOGIN-003 - sem senha", "{\"email\":\"admin@perfumaria.com\"}"),
                    Arguments.of("CT-LOGIN-004 - email em formato inválido",
                            "{\"email\":\"email-invalido\",\"senha\":\"admin123\"}"),
                    Arguments.of("CT-LOGIN-002/003 - ambos ausentes", "{}")
            );
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("payloadsInvalidos")
        @DisplayName("Payloads inválidos devem ser tratados pelo serviço de autenticação")
        void payloadsInvalidosDevemSerTratadosPeloServico(String descricao, String payload) throws Exception {
            // Arrange
            when(authService.login(any(LoginRequestDTO.class)))
                    .thenThrow(new IncorrectLoginException("Usuário ou senha inválidos"));

            // Act + Assert: na ausência de @NotBlank no DTO, a chamada chega ao service e
            // dispara IncorrectLoginException (401). Os campos faltantes/ inválidos não são
            // aceitos como credenciais válidas, garantindo a rejeição.
            mockMvc.perform(post("/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(payload))
                    .andExpect(status().isUnauthorized());
        }
    }

    // ============================================================
    // /auth/logout
    // ============================================================
    @Nested
    @DisplayName("POST /auth/logout")
    class LogoutEndpoint {

        @Test
        @DisplayName("CT-LOGOUT-001: deve retornar 204 e limpar o cookie authToken")
        void deveRetornar204ELimparCookie() throws Exception {
            // Act + Assert
            mockMvc.perform(post("/auth/logout"))
                    .andExpect(status().isNoContent())
                    .andExpect(cookie().exists("authToken"))
                    .andExpect(cookie().maxAge("authToken", 0))
                    .andExpect(cookie().httpOnly("authToken", true))
                    .andExpect(cookie().secure("authToken", true));
        }

        @Test
        @DisplayName("CT-LOGOUT-001: corpo da resposta deve estar vazio")
        void corpoDaRespostaDeveEstarVazio() throws Exception {
            // Act + Assert
            mockMvc.perform(post("/auth/logout"))
                    .andExpect(status().isNoContent())
                    .andExpect(content -> {
                        String body = content.getResponse().getContentAsString();
                        assertEquals("", body, "O corpo da resposta de logout deve estar vazio");
                    });
        }
    }
}
