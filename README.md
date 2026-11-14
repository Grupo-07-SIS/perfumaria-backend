# Segurança da conta — perguntas e recuperação

Contrato completo: [openapi/perfumaria-api.yaml](openapi/perfumaria-api.yaml). Decisões/regras/BDD: [docs/adr/perguntas-seguranca-recuperacao.md](docs/adr/perguntas-seguranca-recuperacao.md). Migração incremental MySQL: [docs/migracao-perguntas-seguranca.sql](docs/migracao-perguntas-seguranca.sql), aplicar uma vez após backup, antes do deploy; não usar schema H2 sobre MySQL.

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

---

## 📋 Pré-requisitos

Antes de começar, certifique-se de ter instalado:

- [Java 17+](https://adoptium.net/)
- [Maven 3.8+](https://maven.apache.org/download.cgi) ou use o wrapper `./mvnw` incluso no projeto
- [Git](https://git-scm.com/)
- Um banco de dados relacional (ex: MySQL, PostgreSQL) ou H2 para testes locais

---

## 🚀 Como rodar o projeto

### 1. Clone o repositório

```bash
git clone https://github.com/Grupo-07-SIS/perfumaria-backend.git
cd perfumaria-backend
```

### 2. Configure as variáveis de ambiente

As credenciais do banco de dados são lidas de variáveis de ambiente para evitar que dados sensíveis sejam expostos no código. Defina as seguintes variáveis no seu ambiente:

```bash
export DB_URL=jdbc:mysql://localhost:3306/perfumaria?serverTimezone=UTC
export DB_USERNAME=seu_usuario
export DB_PASSWORD=sua_senha
```

Ou crie um arquivo `.env` na raiz do projeto (não commitar — adicione ao `.gitignore`).

O arquivo `src/main/resources/application.properties` já usa essas variáveis com valores padrão de exemplo:

```properties
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/perfumaria?serverTimezone=UTC}
spring.datasource.username=${DB_USERNAME:seu_usuario}
spring.datasource.password=${DB_PASSWORD:sua_senha}
```

> **Dica:** Para rodar localmente sem um banco externo, você pode usar o banco em memória H2 adicionando a dependência no `pom.xml` e configurando:
> ```properties
> spring.datasource.url=jdbc:h2:mem:perfumaria
> spring.datasource.driver-class-name=org.h2.Driver
> spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
> spring.h2.console.enabled=true
> ```

### 3. Compile e execute

**Com Maven Wrapper (recomendado):**
```bash
./mvnw spring-boot:run
```

**Com Maven instalado globalmente:**
```bash
mvn spring-boot:run
```

**Gerando o JAR e executando:**
```bash
mvn clean package -DskipTests
java -jar target/perfumaria-backend-0.0.1-SNAPSHOT.jar
```

### 4. Acesse a aplicação

Por padrão, a API estará disponível em:

```
http://localhost:8080
```

Se o Swagger/OpenAPI estiver configurado:

```
http://localhost:8080/swagger-ui.html
```

### Paginação e filtros

As listagens `GET /produtos`, `GET /clientes`, `GET /vendas`, `GET /decants` e `GET /body-splash` usam `page` (padrão `0`) e `size` (padrão `20`) e retornam o envelope paginado do Spring (`content`, `totalElements`, `totalPages` e demais metadados).

- Produtos: `status`, `marca`, `genero`, `medida`, `nome`, `categoriaId` e `ordenacao` (`campo,direcao`).
- Clientes: `status`, `nome` e `email`.
- Vendas: `tipoVenda`, `vendaFinalizada`, `vendaCancelada`, `canalVendaOnline` e `nomeCliente`.
- Decants e Body Splash: `perfumeId` e `produtoId`, respectivamente.
- Dashboard: `GET /dashboard/kpis` aceita `dataInicio` e `dataFim` opcionais no formato `yyyy-MM-dd`.

### Breaking changes

Listagens antes documentadas como arrays agora são paginadas. Produto ganhou `genero`, `medida` e `estoqueAtual`, com `volume` opcional; Cliente passou a exigir e retornar `email`; Fornecedor passou a exigir e retornar `cnpj`; e Venda usa os enums `tipoVenda`, `canalVendaOnline`, `tipoDesconto` e `status`. Decant usa `perfumeId`/`perfumeNome`, enquanto a resposta de Body Splash retorna `produtoNome` sem `produtoId`. Rotas específicas de filtros e endpoints antigos de Dashboard/relatórios foram retirados; rotas legadas ainda mapeadas permanecem documentadas.

Para atualizar manualmente um banco MySQL existente, revise e execute [docs/migracao-refactor-api.sql](docs/migracao-refactor-api.sql). O projeto não usa Flyway.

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