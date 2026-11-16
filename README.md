# Segurança da conta — perguntas e recuperação

Contrato completo: [openapi/perfumaria-api.yaml](openapi/perfumaria-api.yaml). Decisões/regras/BDD: [docs/adr/perguntas-seguranca-recuperacao.md](docs/adr/perguntas-seguranca-recuperacao.md). [Migração incremental MySQL](docs/adr/perguntas-seguranca-recuperacao.md#script-incremental-mysql): aplicar uma vez após backup, antes do deploy; não usar schema H2 sobre MySQL.

| Método e rota | Resposta / autorização |
|---|---|
| GET /usuarios/me/perguntas-seguranca/status | JWT; `{quantidade,completo}` |
| GET /usuarios/me/perguntas-seguranca | JWT; array `[{ordem,pergunta}]` |
| PUT /usuarios/me/perguntas-seguranca | JWT+CSRF; `{senhaAtual,perguntas:[{ordem,pergunta,resposta}]}` →204 |
| GET /auth/csrf | Público; cookie XSRF-TOKEN + `{token,headerName}` (X-CSRF-TOKEN) |
| POST /auth/recuperacao-senha/iniciar | `{email}` →`{tokenDesafio,expiraEm,perguntas:[{ordem,pergunta}]}` |
| POST /auth/recuperacao-senha/verificar | Header X-Recuperacao-Token desafio; `{respostas:[{ordem,resposta}]}` →`{tokenRedefinicao,expiraEm}` |
| POST /auth/recuperacao-senha/redefinir | Mesmo header com reset; `{novaSenha,confirmacao}` →204, semJWT/login |

Datas ISO UTC. Erros JSON usam ErrorResponseDTO com `message`; 429 expõe Retry-After (segundos). Fetch CSRF/PUT com credentials include; recovery com credentials omit e tokens apenas em memória. Três pares, ordens1..3, perguntas trim/distintas1..255; respostas preservadas não brancas1..1024 bytes UTF-8. Senha nova8..72 bytes UTF-8. BCrypt só senhas; respostas PBKDF2 versionado. Desafio10min/reset5min. Falhas globais5/8h desde primeira, sem janela deslizante; início5/email+20/IP por15min e verificações20/IP por15min configuráveis.

Produção: banco persistente, timezone UTC, charset utf8mb4, TLS, cookie.secure=true, JWT_SECRET forte privado (o fallback legado é apenas desenvolvimento); RECUPERACAO_HMAC_SECRET opcional Base64 >=32bytes ou chave derivada separadamente da JWT. Mesmos segredos em todas instâncias/reinícios. Rotação exige coordenação das quotas. Configurar datasource MySQL, dialect apropriado e `spring.sql.init.mode=never` após aplicar script/migração; não expor H2 console em produção. Não confiar em forwarded headers arbitrários. Ver ADR para risco de enumeração, política CSRF seletiva e purge opcional.

Testes novos JUnit/MockMvc exercitam a cadeia real Spring Security. Executar Maven test/verify, sem necessidade de iniciar aplicação. Nenhuma alteração frontend nesta entrega.

# Perfumaria Backend

API REST desenvolvida com **Spring Boot** para o sistema de gerenciamento de uma perfumaria.

## Inativacao definitiva de produtos

`DELETE /produtos/{id}` define `status=0` no produto e nos registros vinculados de
`DecantsPreco` e `BodySplashPreco`, na mesma transacao. Nenhum registro, preco,
estoque ou vinculo com itens de venda e apagado. Para produtos sem fracionados,
somente o produto e inativado. Chamadas repetidas continuam retornando 204.

Produtos e precos inativos nao podem ser alterados, reativados ou usados em novas
vendas. Para comercializar novamente, cadastre um novo produto, mesmo com o mesmo
nome, e novos precos vinculados ao novo ID. Os endpoints DELETE de precos
fracionados tambem inativam definitivamente, sem excluir seus registros.

A listagem de produtos retorna ativos por padrao; `status=0` permite consultar
inativos. A consulta do produto por ID preserva acesso aos registros inativos.
Listagens e buscas de precos fracionados retornam somente precos ativos vinculados
a produtos ativos; consultas por ID de precos inativos retornam 404, sem apagar
os registros do banco. As respostas de precos incluem `status`. Os selects por
categoria e a busca de itens para venda excluem inativos. O historico de vendas
continua usando os dados gravados no momento da venda.

O H2 inicializado por `schemah2.sql` ja inclui as novas colunas e chaves estrangeiras
sem exclusao em cascata.

---

## 📋 Pré-requisitos

Antes de começar, certifique-se de ter instalado:

- [Java 17+](https://adoptium.net/)
- [Maven 3.8+](https://maven.apache.org/download.cgi)
- [Git](https://git-scm.com/)
- MySQL para producao; o H2 para desenvolvimento local ja vem como dependencia

---

## 🚀 Como rodar o projeto

### 1. Clone o repositório

```bash
git clone https://github.com/Grupo-07-SIS/perfumaria-backend.git
cd perfumaria-backend
```

### 2. Escolha o ambiente

O `src/main/resources/application.properties` esta configurado para producao
MySQL por padrao. Para executar localmente com H2 e dados de exemplo, sem editar
arquivos nem configurar MySQL, use:

```powershell
mvn "-Dspring-boot.run.profiles=dev" spring-boot:run
```

Na IDE, selecione `dev` em Active profiles (ou defina `SPRING_PROFILES_ACTIVE=dev`
somente na configuracao de execucao local). `application-dev.properties` prepara
o H2 automaticamente, com console em `/h2-console` e chave JWT descartavel.
No Railway, mantenha `SPRING_PROFILES_ACTIVE=prod`, nunca `dev`.
Os testes usam H2 pelo arquivo exclusivo `src/test/resources/application-test.properties`.
Em producao, configure `JWT_SECRET` com uma chave Base64 aleatoria de pelo menos
32 bytes. O console H2 fica desabilitado em producao.

### Banco MySQL no Railway

O servidor usa a variavel `PORT` fornecida pelo Railway, com `8080` como padrao
local. Se houver um Target Port configurado em Networking, ele deve corresponder
a porta do servidor.

No perfil `prod`, o CORS permite `https://perfumaria-frontend.vercel.app`.
Para substituir a lista, configure `CORS_ALLOWED_ORIGINS` no servico do backend
com origens completas separadas por virgulas, sem barra final. Nao use `*`,
pois a API permite credenciais. Os perfis locais preservam as origens localhost.

No serviço da API, selecione o perfil `prod` e vincule as variáveis do serviço
MySQL do mesmo projeto/ambiente:

| Variável na API | Referência do serviço MySQL |
| --- | --- |
| `SPRING_PROFILES_ACTIVE` | valor `prod` |
| `MYSQLHOST` | `MYSQLHOST` |
| `MYSQLPORT` | `MYSQLPORT` |
| `MYSQLDATABASE` | `MYSQLDATABASE` |
| `MYSQLUSER` | `MYSQLUSER` |
| `MYSQLPASSWORD` | `MYSQLPASSWORD` |
| `JWT_SECRET` | segredo Base64 aleatório com pelo menos 32 bytes |

No Railway, use referências de variáveis do serviço MySQL em vez de copiar
credenciais para o repositório. O perfil `prod` conecta pelo host interno,
desabilita a inicialização dos scripts SQL e usa `ddl-auto=validate` para
conferir as tabelas sem altera-las. Prepare a estrutura antes do deploy.
Mudancas futuras de schema exigem migracoes controladas e backup.

Os dados de demonstração não são carregados em produção. Esta API ainda não tem
fluxo de cadastro inicial de organização/administrador; após a criação das
tabelas, é necessário provisionar o primeiro administrador por um procedimento
controlado antes de ser possível autenticar e usar as demais seções.

#### Scripts de dados H2 e MySQL

`src\main\resources\datah2.sql` preserva a massa H2 e e carregado
automaticamente no desenvolvimento e nos testes. O arquivo
`src\main\resources\data.sql` contem a mesma massa base adaptada ao MySQL 8,
para carga manual nas tabelas criadas por `schema.sql` (UUID em `BINARY(16)`).
O perfil `prod` continua sem executar scripts de dados automaticamente.

No perfil `dev`, `datah2.sql` tambem carrega 42 vendas sinteticas nas ultimas
seis semanas, para popular a dashboard. A variavel de sessao H2 configurada em
`application-dev.properties` ativa essa parte do script apenas em desenvolvimento;
o perfil `test` e o MySQL nao a executam. Reiniciar o H2 em memoria apaga as
alteracoes locais e recria os dados de exemplo.

O H2 usa explicitamente `schemah2.sql` e `datah2.sql`; `schema.sql` e exclusivo
do MySQL em banco novo/vazio. `TipoUsuario` e `CodigoRecuperacao` geram IDs por
IDENTITY. Os perfis da demonstracao continuam com IDs explicitos 1/2.
Consulte [as instrucoes de persistencia](docs/persistencia.md) para preparar
um banco novo. Os scripts de estrutura/dados nao sao migracoes para bancos
existentes. `ddl-auto=update` pode nao
corrigir AUTO_INCREMENT de uma PK existente.

Para uma demonstracao, abra `data.sql` no DBeaver conectado ao banco correto e
use **Alt+X (Executar script SQL)**. Execute apenas em tabelas vazias, uma unica
vez. Se uma tentativa anterior inseriu registros, nao repita a carga inteira:
confira o estado antes de prosseguir. Configure o executor para parar no primeiro
erro e execute `ROLLBACK` se ocorrer uma falha, sem continuar ate o `COMMIT`.
O script nao altera tabelas nem desabilita chaves estrangeiras.

Esta carga inclui contas com senhas de teste conhecidas (`admin123` e `123123`):
nao a use como provisionamento seguro de producao. Altere as senhas antes de
expor essas contas. A massa MySQL nao inclui vendas.

### 3. Compile e execute

**Desenvolvimento local (H2):**
```powershell
mvn "-Dspring-boot.run.profiles=dev" spring-boot:run
```

**Gerando o JAR e executando:**
```bash
mvn clean package -DskipTests
java -jar target/perfumaria-backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
```

Para producao, selecione `prod` no lugar de `dev` e forneca as variaveis MySQL
e JWT indicadas acima. Variaveis `SPRING_DATASOURCE_*` definidas externamente
sobrescrevem os arquivos: nao use overrides de producao na execucao local.

### 4. Acesse a aplicação

Por padrão, a API estará disponível em:

```
http://localhost:8080
```

Se o Swagger/OpenAPI estiver configurado:

```
http://localhost:8080/swagger-ui.html
```

### Segurança da conta

As operações abaixo exigem JWT e confirmam a senha atual antes de alterar as credenciais:

- `PATCH /auth/alterar-senha` recebe `senhaAtual` e `novaSenha` (6 a 100 caracteres).
- `PATCH /auth/alterar-email` recebe `senhaAtual` e `novoEmail` (máximo de 45 caracteres).

Ambas retornam `AuthTokenResponseDTO` e renovam o cookie `authToken`. E-mail duplicado
retorna `409`; senha atual incorreta retorna `401`. Como os JWTs são stateless, tokens
emitidos antes da troca de senha continuam válidos até expirarem; a validade padrão é
configurada por `JWT_VALIDITY` (3600 segundos por padrão). A troca de e-mail invalida
tokens antigos porque o subject deixa de corresponder ao usuário cadastrado.

### Paginação e filtros

As listagens `GET /produtos`, `GET /clientes`, `GET /vendas`, `GET /decants` e `GET /body-splash` usam `page` (padrão `0`) e `size` (padrão `20`) e retornam o envelope paginado do Spring (`content`, `totalElements`, `totalPages` e demais metadados).

- Produtos: `status`, `marca`, `nome`, `categoriaId`, `estoqueMin`, `estoqueMax` e `ordenacao` (`campo,direcao`). Os limites de estoque sao inclusivos e nao negativos.
- Clientes: `status`, `nome` e `email`.
- Vendas: `tipoVenda`, `vendaFinalizada`, `vendaCancelada`, `canalVendaOnline` e `nomeCliente`.
- Decants e Body Splash: `perfumeId` e `produtoId`, respectivamente.
- Dashboard: `GET /dashboard/kpis` aceita `dataInicio` e `dataFim` opcionais no formato `yyyy-MM-dd`.

### Dashboard administrativo

Todas as rotas `/dashboard` exigem JWT e perfil `ADMIN`. O backend deriva a organização
do usuário autenticado; não existe parâmetro de organização confiável enviado pelo cliente.
Escopo inclui vendas, clientes, listas e agregações da organização atual; estoque crítico
já usa o mesmo escopo. A API responde `401` sem autenticação, `403` para funcionário e
`400` para período/parâmetros inválidos.

- `GET /dashboard/kpis?dataInicio&dataFim`: KPIs e comparação com período anterior.

A resposta de `/dashboard/kpis` inclui `vendasPeriodo`, `faturamentoPeriodo`,
`margemLucro` e `produtosCriticos`. Os campos `ticketMedio` e `clientesCadastrados`
foram removidos do contrato.
A comparação percentual usa o período anterior de mesma duração e fica em zero
se ambas as datas não forem informadas. Base anterior zero resulta em 100% quando
o valor atual é diferente de zero, ou zero quando ambos são zero.

- `GET /dashboard/vendas-recentes`: até seis vendas da organização. `dataVenda` é `YYYY-MM-DD`
  calculado a partir de `dataHoraVenda`, mantendo o formato usado pelo front.
- `GET /dashboard/estoque-critico`: até quatro produtos críticos.
- `GET /dashboard/top-produtos?dataInicio&dataFim`: até cinco produtos por quantidade.
- `GET /dashboard/distribuicao-categorias?dataInicio&dataFim`: receita líquida por categoria.
- `GET /dashboard/series-temporais?dataInicio&dataFim&agrupamento=HORA|DIA|MES`: buckets
  preenchidos com zero, usando intervalo de datas inclusivo.

Vendas no KPI/séries incluem pendentes e finalizadas, mas excluem canceladas. Apenas vendas
finalizadas compõem faturamento. Receita, categoria e margem usam o mesmo valor líquido por
item: `precoTotal do item - parcela proporcional do desconto da venda`; `PERCENTUAL` é
percentual do subtotal e `VALOR` é moeda. Desconto é limitado ao subtotal; frete não é receita
nem reduz margem. A margem percentual é `(receita líquida dos itens - custo histórico) /
receita líquida dos itens * 100`. Valores são BRL em decimal. Cliente cadastrado é cliente ativo na organização,
independente das datas selecionadas. Todos os agrupamentos usam `dataHoraVenda`,
horário local de parede `America/Sao_Paulo`, sem conversão de fuso.
Não se usa `dataEnvio` como hora da venda.

`dataHoraVenda` é obrigatório e é a única data persistida da venda. Filtros por período
incluem o dia final inteiro, até o início do dia seguinte (exclusivo). Listagens e vendas
recentes são ordenadas por data e hora, com desempate por ID. Para compatibilidade,
`dataVenda` continua nas respostas como a data extraída de `dataHoraVenda`; `/vendas`
também retorna o horário completo em `dataHora`.

Cada item grava o custo total do momento da venda. Produtos inteiros usam `precoPago ×
quantidade`; fracionados usam `precoPago × volumeMl / volume do produto × quantidade`.
Custos/volumes ausentes ou inválidos impedem a venda em vez de serem tratados como zero.

Vendas online pelo WhatsApp aceitam `codigoRastreio` opcional no `PATCH /vendas/{id}`,
somente se o estado resultante for `FINALIZADA`, `ONLINE` e `WHATSAPP`. O front pode
salvar o código e finalizar a venda na mesma requisição enviando `codigoRastreio` e
`status: "FINALIZADA"`; também pode adicionar ou alterar o código de uma venda já
finalizada. PATCH que adiciona ou mantém rastreio em estado incompatível retorna 400,
inclusive para venda pendente com código legado.

`DELETE /vendas/{id}/codigo-rastreio` remove apenas o código e retorna 204 mesmo se
ele já estiver ausente. Exige perfil ADMIN e venda da organização autenticada;
venda inexistente ou de outra organização retorna 404. Remova o código antes de
mudar para um estado incompatível. Omitir `codigoRastreio` ou enviar `null` no PATCH
não remove o código.

### Breaking changes

Na tela de produtos, cada pagina usa `size=10`. A ordenacao aceita `nome`, `marca`, `categoriaNome`, `volume`, `estoqueAtual`, `precoVenda`, `precoCompra`, `margem` e `dataCadastro`, com direcao `asc` ou `desc` e desempate por ID. A margem segue a formula da resposta: `(precoVenda - precoCompra) / precoCompra * 100`; custo zero ou ausente resulta em margem nula. O status de estoque e ordenado por `estoqueAtual`.

### Produtos para testar paginacao

Com a API local iniciada, execute na raiz do backend:

```powershell
./http-client/seed-products.ps1
```

O script usa a conta de desenvolvimento do `datah2.sql`, adiciona 23 produtos com prefixo `Paginacao` e preserva os registros existentes. Execucoes repetidas nao duplicam os produtos. Busque `Paginacao` no frontend para ver paginas com 10, 10 e 3 itens; sem filtro, o total inclui os produtos anteriores.

Para outra instancia local, use `-BaseUri http://localhost:8081`. Para outra conta, use `-Credential (Get-Credential)` no seu terminal. O script recusa hosts nao locais.

A configuracao local usa H2 em memoria: reiniciar a API aplica as alteracoes Java, mas descarta os dados dessa instancia. Execute o script novamente depois do reinicio. Ele nao altera `datah2.sql` nem a massa dos demais testes.

### Compatibilidade das listagens

Listagens antes documentadas como arrays agora são paginadas. Produto ganhou `genero`, `medida` e `estoqueAtual`, com `volume` opcional; Cliente passou a exigir e retornar `email`; Fornecedor passou a exigir e retornar `cnpj`; e Venda usa os enums `tipoVenda`, `canalVendaOnline`, `tipoDesconto` e `status`. Decant usa `perfumeId`/`perfumeNome`, enquanto a resposta de Body Splash retorna `produtoNome` sem `produtoId`. Rotas específicas de filtros e endpoints antigos de Dashboard/relatórios foram retirados; rotas legadas ainda mapeadas permanecem documentadas.

---

## 🧪 Executando os testes

```bash
./mvnw test
```

---

## 🏗️ Arquitetura em Camadas

O projeto segue o padrão de **Arquitetura em Camadas** (Layered Architecture), que organiza o código em responsabilidades bem definidas, facilitando manutenção, testabilidade e escalabilidade.

```
┌──────────────────────────────────────┐
│            Controller Layer          │  ← Recebe as requisições HTTP
├──────────────────────────────────────┤
│             Service Layer            │  ← Contém as regras de negócio
├──────────────────────────────────────┤
│           Repository Layer           │  ← Acesso ao banco de dados
├──────────────────────────────────────┤
│             Model Layer              │  ← Entidades do domínio
└──────────────────────────────────────┘
```

### Descrição de cada camada

| Camada | Pacote | Responsabilidade |
|---|---|---|
| **Controller** | `controller/` | Recebe as requisições HTTP (GET, POST, PUT, DELETE), valida os dados de entrada via DTOs e delega o processamento para a camada de serviço. Retorna as respostas ao cliente. |
| **Service** | `service/` | Contém toda a lógica de negócio da aplicação. Orquestra as operações entre diferentes repositórios, aplica validações de negócio e transforma dados entre DTOs e entidades. |
| **Repository** | `repository/` | Responsável pela comunicação com o banco de dados. Utiliza Spring Data JPA para operações CRUD e pode conter queries personalizadas via JPQL ou SQL nativo. |
| **Model** | `model/` | Define as entidades JPA que mapeiam as tabelas do banco de dados. Contém os atributos, relacionamentos e anotações de mapeamento (`@Entity`, `@Table`, etc.). |
| **DTO** | `dto/` | Objetos de Transferência de Dados (Data Transfer Objects). Utilizados para trafegar apenas os dados necessários entre as camadas, evitando expor diretamente as entidades do banco. |
| **Config** | `config/` | Classes de configuração da aplicação, como configuração de segurança (Spring Security), CORS, beans personalizados, Swagger/OpenAPI, entre outros. |
| **Exception** | `exception/` | Centraliza o tratamento de erros e exceções da aplicação. Contém exceções customizadas e um `@ControllerAdvice` para retornar respostas de erro padronizadas. |

---

## 📁 Estrutura de Pastas

```
perfumaria-backend/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── perfumaria/
│   │   │           ├── PerfumariaApplication.java   # Classe principal (ponto de entrada)
│   │   │           ├── controller/                  # Controllers REST
│   │   │           ├── service/                     # Lógica de negócio
│   │   │           ├── repository/                  # Interfaces JPA Repository
│   │   │           ├── model/                       # Entidades JPA
│   │   │           ├── dto/                         # DTOs de request e response
│   │   │           ├── config/                      # Configurações (Security, CORS, etc.)
│   │   │           └── exception/                   # Exceções e tratamento de erros
│   │   └── resources/
│   │       ├── application.properties               # Configurações da aplicação
│   │       └── static/                              # Arquivos estáticos (se necessário)
│   └── test/
│       └── java/
│           └── com/
│               └── perfumaria/                      # Testes unitários e de integração
├── pom.xml                                          # Dependências e configuração do Maven
└── README.md
```

---

## 🛠️ Tecnologias Utilizadas

- **Java 17**
- **Spring Boot 3**
- **Spring Data JPA** — persistência de dados
- **Spring Web** — criação da API REST
- **Spring Validation** — validação de dados de entrada
- **Hibernate** — ORM para mapeamento objeto-relacional
- **MySQL / H2** — banco de dados
- **Maven** — gerenciamento de dependências e build

---

## 👥 Grupo 07 — SIS