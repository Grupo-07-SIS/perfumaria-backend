# Spring Security + JWT — Explicação da Arquitetura

---

## 1. AutenticacaoEntryPoint pode ser substituído por um handler?

Sim. O `AutenticacaoEntryPoint` **já é** um handler — ele implementa `AuthenticationEntryPoint`, que é a interface do Spring Security para tratar falhas de autenticação.

O nome "EntryPoint" confunde, mas na prática ele é um **error handler** específico para quando alguém tenta acessar um endpoint protegido sem estar autenticado. Ele decide qual resposta HTTP enviar (401 ou 403).

Você poderia substituí-lo por:
- Um `@ControllerAdvice` que captura `AuthenticationException` — mas o Spring Security intercepta **antes** de chegar no DispatcherServlet, então o `@ControllerAdvice` **não** pegaria esses erros.
- Um lambda direto no `SecurityConfiguracao`:

```java
.exceptionHandling(handling -> handling
    .authenticationEntryPoint((request, response, authException) -> {
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
    }))
```

**Conclusão:** pode simplificar com lambda, mas não pode substituir por `@ControllerAdvice`. A interface `AuthenticationEntryPoint` é o mecanismo correto.

---

## 2. O trecho do Header Authorization: Bearer serve apenas para dev?

Na prática, **depende da estratégia de autenticação escolhida:**

| Cenário | Mecanismo |
|---------|-----------|
| Browser (frontend React/Vue) | Cookie HttpOnly (mais seguro contra XSS) |
| Swagger UI / Postman / testes | Header `Authorization: Bearer` |
| Comunicação server-to-server (microserviços) | Header `Authorization: Bearer` |
| Apps mobile (Android/iOS) | Header `Authorization: Bearer` |

Se a API atende **apenas** um frontend web, o cookie é suficiente e o header Bearer seria de fato só para dev/testes. Mas se a API atende mobile ou outros serviços, o header Bearer é **necessário em produção** também.

No caso desse projeto (perfumaria com frontend web), o Bearer provavelmente serve mais para **Swagger e Postman em dev**, sim.

---

## 3. Muita coisa usa Servlet manual — isso é comum com JWT?

Sim, é **normal e intencional**. Motivo:

O Spring Security opera na camada de **filtros Servlet**, que roda **antes** do Spring MVC (controllers). O fluxo é:

```
Requisição HTTP
  → Servlet Filter Chain (Spring Security vive aqui)
    → DispatcherServlet (Spring MVC)
      → Controller
```

Por isso:
- `AutenticacaoFilter` estende `OncePerRequestFilter` (filtro Servlet) — ele precisa interceptar **antes** de qualquer controller
- `AutenticacaoEntryPoint` usa `HttpServletResponse.sendError()` — porque erros de auth acontecem antes do Spring MVC
- `GerenciadorTokenJwt` e `AutenticacaoProvider` não são `@Component`/`@Service` — são instanciados manualmente como `@Bean` no `SecurityConfiguracao`

**Por que beans manuais (e não @Component)?**

Porque essas classes precisam receber dependências específicas no construtor que o Spring não resolveria automaticamente na ordem correta. O `SecurityConfiguracao` controla a criação:

```java
@Bean
public AutenticacaoFilter jwtAuthenticationFilterBean() {
    return new AutenticacaoFilter(autenticacaoService, jwtAuthenticationUtilBean());
}
```

Isso garante que o `GerenciadorTokenJwt` já esteja pronto quando o `AutenticacaoFilter` for criado. É um padrão comum em configurações de segurança.

---

## 4. O Provider serve apenas para autenticação de login com credenciais do banco?

**Sim, exatamente.** O `AutenticacaoProvider` tem uma única responsabilidade:

1. Recebe email + senha (vindos do `POST /login`)
2. Busca o usuário no banco via `AutenticacaoService.loadUserByUsername()`
3. Compara a senha digitada com o hash BCrypt do banco via `passwordEncoder.matches()`
4. Se bater → retorna um `UsernamePasswordAuthenticationToken` (autenticação válida)
5. Se não bater → lança `BadCredentialsException`

**Ele NÃO retorna o token JWT.** Ele apenas confirma que as credenciais são válidas. Quem gera o token é o `GerenciadorTokenJwt`, chamado pelo `UsuarioService`:

```
Provider: "credenciais OK ✓" → retorna Authentication
UsuarioService: pega Authentication → GerenciadorTokenJwt.generateToken() → retorna token
```

---

## 5. O que é JJWT?

**JJWT** (Java JWT) é uma biblioteca open-source para criar e validar tokens JWT em Java.

- **Repositório:** github.com/jwtk/jjwt
- **Pacote:** `io.jsonwebtoken`
- **Versão usada:** 0.12.x

**JWT (JSON Web Token)** é um padrão (RFC 7519) para transmitir informações de forma compacta e verificável. Um token tem 3 partes separadas por `.`:

```
eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ1c2VyQGVtYWlsLmNvbSIsImV4cCI6MTcxMn0.abc123signature
|_______Header_______|  |______________Payload_______________|  |___Assinatura___|
```

| Parte | Conteúdo | Criptografado? |
|-------|----------|----------------|
| **Header** | Algoritmo (HS256) e tipo (JWT) | Não, apenas Base64 |
| **Payload** | Dados do usuário (email, roles, expiração) | Não, apenas Base64 |
| **Signature** | HMAC-SHA256(header + payload, chave secreta) | Sim |

**Importante:** o payload **não é criptografado**, apenas codificado em Base64. Qualquer pessoa pode decodificar e ler. A assinatura serve para garantir que o conteúdo **não foi alterado** — não para esconder informações. Por isso nunca coloque senhas no token.

A JJWT cuida de:
- Criar tokens com `Jwts.builder()`
- Parsear e validar assinatura com `Jwts.parser()`
- Lançar exceções específicas: `ExpiredJwtException`, `MalformedJwtException`, `SecurityException`

---

## 6. Explicação da classe GerenciadorTokenJwt

Essa classe é o **utilitário central de JWT** do projeto. Ela faz 3 coisas:

### 6.1 Gerar token (`generateToken`)
```
Authentication (login OK) → monta payload com claims → assina com chave secreta → retorna String JWT
```

Claims incluídos:
- `sub` (subject): email do usuário
- `authorities`: roles separadas por vírgula ("ROLE_USER,ROLE_ADMIN")
- `iat` (issued at): quando foi criado
- `exp` (expiration): quando expira

### 6.2 Extrair informações (`getUsernameFromToken`, `getExpirationDateFromToken`)
```
Token JWT → parseia com chave secreta → extrai claims do payload → retorna valor
```

### 6.3 Validar token (`validateToken`)
```
Token + UserDetails → extrai username do token → compara com UserDetails → verifica expiração → true/false
```

**Propriedades usadas (application.properties):**
- `jwt.secret`: chave secreta em Base64 (mínimo 32 bytes para HS256)
- `jwt.validity`: tempo de validade em segundos (ex: 3600 = 1h)

---

## 7. Explicação detalhada do SecurityConfiguracao

É a **classe central** que configura todo o Spring Security. Quebrada por seção:

### 7.1 Annotations
```java
@Configuration        // Classe de configuração Spring (define @Beans)
@EnableWebSecurity    // Ativa o Spring Security via código Java
@EnableMethodSecurity // Permite usar @PreAuthorize nos controllers
```

### 7.2 `filterChain()` — a cadeia de segurança

Este método define **como cada requisição é processada**:

```java
http
  .headers(...)           // Desabilita X-Frame-Options (para H2 console em dev)
  .cors(...)              // Habilita CORS com config customizada
  .csrf(disable)          // Desabilita CSRF (não precisa em API stateless com JWT)
  .authorizeHttpRequests  // Define rotas públicas vs protegidas
  .exceptionHandling      // Define handler para erros de auth (EntryPoint)
  .sessionManagement      // STATELESS: sem sessão HTTP no servidor
  .addFilterBefore(...)   // Adiciona filtro JWT antes do filtro padrão
```

**Por que desabilitar CSRF?**
CSRF protege contra ataques onde um site malicioso faz requests usando os cookies do usuário. Em APIs JWT stateless, o token vai no header `Authorization`, que browsers não enviam automaticamente em requests cross-origin. Sem cookie de sessão → sem risco de CSRF.

**Por que STATELESS?**
O servidor não armazena nenhuma sessão. Cada request carrega seu próprio token JWT. Isso permite escalar horizontalmente (vários servidores, sem compartilhar estado).

### 7.3 `authManager()` — gerenciador de autenticação

Registra o `AutenticacaoProvider` customizado. Quando alguém faz login, o `AuthenticationManager` delega para o Provider, que valida email/senha contra o banco.

### 7.4 Beans criados manualmente

| Bean | Classe | Responsabilidade |
|------|--------|-----------------|
| `jwtAuthenticationFilterBean()` | `AutenticacaoFilter` | Intercepta requests e valida JWT |
| `jwtAuthenticationUtilBean()` | `GerenciadorTokenJwt` | Gera/parseia/valida tokens |
| `passwordEncoder()` | `BCryptPasswordEncoder` | Hash de senhas |

### 7.5 `corsConfigurationSource()` — política de CORS

Configura quais origens podem acessar a API. `allowCredentials(true)` é necessário para enviar cookies cross-origin, e exige origens explícitas (não pode usar `*`).

---

## 8. O UsuarioService chama um dos configs para enviar o token na resposta?

Sim. O fluxo do login no `UsuarioService.autenticar()`:

```java
// 1. Monta credenciais
UsernamePasswordAuthenticationToken credentials = new UsernamePasswordAuthenticationToken(email, senha);

// 2. AuthenticationManager → delega para AutenticacaoProvider → valida no banco
Authentication authentication = authenticationManager.authenticate(credentials);

// 3. Busca o usuário completo do banco (para montar a resposta)
Usuario usuarioAutenticado = usuarioRepository.findByEmail(email);

// 4. Registra autenticação no contexto da thread
SecurityContextHolder.getContext().setAuthentication(authentication);

// 5. GerenciadorTokenJwt gera o token JWT
String token = gerenciadorTokenJwt.generateToken(authentication);

// 6. Monta DTO com dados do usuário + token
return UsuarioMapper.of(usuarioAutenticado, token);
```

Então sim: o `UsuarioService` usa o `AuthenticationManager` (que internamente usa o `AutenticacaoProvider`) para validar credenciais, e depois usa o `GerenciadorTokenJwt` para gerar o token que vai na resposta.

---

## 9. Por que o AutenticacaoService implementa UserDetailsService?

`UserDetailsService` é uma **interface do Spring Security** com um único método:

```java
UserDetails loadUserByUsername(String username);
```

O Spring Security **exige** essa interface para saber **como carregar um usuário do banco de dados**. Ela é usada em dois momentos:

1. **No login** (via `AutenticacaoProvider`): busca o usuário pelo email para comparar a senha
2. **No filtro JWT** (via `AutenticacaoFilter`): após extrair o username do token, carrega os dados completos do usuário para registrar no SecurityContext

Sem essa interface, o Spring Security não sabe onde seus usuários estão armazenados (banco, LDAP, memória etc.). Implementar `UserDetailsService` é o contrato que diz: "meus usuários estão nesse banco, busque assim".

O retorno `UserDetails` é outro contrato do Spring Security — um objeto que contém username, password (hash) e authorities (roles/permissões). No projeto, o `UsuarioDetalhesDto` implementa `UserDetails` e encapsula a entidade `Usuario`.

---

## 10. Fluxo completo da arquitetura

### Login (POST /usuarios/login)

```
Cliente (Browser/Postman)
  │
  ▼
┌──────────────────────────────────────────────┐
│            Spring Security Filters            │
│  AutenticacaoFilter: sem token → passa direto │
│  (URL está em URLS_PERMITIDAS)                │
└──────────────────────┬───────────────────────┘
                       ▼
┌──────────────────────────────────────────────┐
│              AuthController                   │
│  Recebe {email, senha}                        │
│  Chama UsuarioService.autenticar()            │
└──────────────────────┬───────────────────────┘
                       ▼
┌──────────────────────────────────────────────┐
│              UsuarioService                   │
│  1. Cria UsernamePasswordAuthenticationToken  │
│  2. Chama AuthenticationManager.authenticate()│
└──────────────────────┬───────────────────────┘
                       ▼
┌──────────────────────────────────────────────┐
│          AuthenticationManager                 │
│  Delega para AutenticacaoProvider              │
└──────────────────────┬───────────────────────┘
                       ▼
┌──────────────────────────────────────────────┐
│          AutenticacaoProvider                  │
│  1. AutenticacaoService.loadUserByUsername()   │
│     → Busca no banco via UsuarioRepository    │
│     → Retorna UserDetails                     │
│  2. BCrypt.matches(senhaDigitada, hashBanco)  │
│  3. OK → retorna Authentication              │
│     FALHA → BadCredentialsException           │
└──────────────────────┬───────────────────────┘
                       ▼
┌──────────────────────────────────────────────┐
│          UsuarioService (continuação)          │
│  3. GerenciadorTokenJwt.generateToken()       │
│     → Cria JWT com email, roles, expiração    │
│  4. Retorna DTO com dados do usuário + token  │
└──────────────────────┬───────────────────────┘
                       ▼
            Resposta: { token, usuario }
```

### Requisição autenticada (ex: GET /produtos)

```
Cliente (Browser/Postman)
  │  Header: Authorization: Bearer <token>
  │  (ou Cookie: authToken=<token>)
  ▼
┌──────────────────────────────────────────────┐
│          AutenticacaoFilter                    │
│  1. Extrai token (cookie ou header)           │
│  2. GerenciadorTokenJwt.getUsernameFromToken()│
│  3. AutenticacaoService.loadUserByUsername()   │
│  4. GerenciadorTokenJwt.validateToken()        │
│  5. Registra no SecurityContextHolder          │
└──────────────────────┬───────────────────────┘
                       ▼
┌──────────────────────────────────────────────┐
│        Spring Security (authorizeRequests)     │
│  Verifica se o usuário tem acesso à rota      │
│  OK → continua | FALHA → 403 Forbidden        │
└──────────────────────┬───────────────────────┘
                       ▼
┌──────────────────────────────────────────────┐
│              Controller                        │
│  Processa a requisição normalmente            │
└──────────────────────┬───────────────────────┘
                       ▼
              Resposta: 200 OK + dados
```

### Requisição sem token em rota protegida

```
Cliente (sem token)
  │
  ▼
┌──────────────────────────────────────────────┐
│          AutenticacaoFilter                    │
│  Sem token → não registra autenticação        │
│  → passa para o próximo filtro                │
└──────────────────────┬───────────────────────┘
                       ▼
┌──────────────────────────────────────────────┐
│        Spring Security (authorizeRequests)     │
│  Rota exige autenticação, mas não há          │
│  → Chama AutenticacaoEntryPoint               │
└──────────────────────┬───────────────────────┘
                       ▼
┌──────────────────────────────────────────────┐
│          AutenticacaoEntryPoint                │
│  → Retorna 401 Unauthorized                   │
└──────────────────────────────────────────────┘
```
