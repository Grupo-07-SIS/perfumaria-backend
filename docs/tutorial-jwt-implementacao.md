# Tutorial: Implementação de JWT no Projeto Perfumaria Backend

## Índice

1. [Visão Geral](#1-visão-geral)
2. [Dependências](#2-dependências)
3. [Configuração (application.properties)](#3-configuração-applicationproperties)
4. [Arquitetura dos Componentes](#4-arquitetura-dos-componentes)
5. [Passo a Passo da Implementação](#5-passo-a-passo-da-implementação)
   - [5.1 UsuarioRepository](#51-usuariorepository)
   - [5.2 UsuarioDetalhesDto (UserDetails)](#52-usuariodetalhesdto-userdetails)
   - [5.3 AutenticacaoService (UserDetailsService)](#53-autenticacaoservice-userdetailsservice)
   - [5.4 GerenciadorTokenJwt](#54-gerenciadortokenjwt)
   - [5.5 AutenticacaoProvider](#55-autenticacaoprovider)
   - [5.6 AutenticacaoFilter (OncePerRequestFilter)](#56-autenticacaofilter-oncerequestfilter)
   - [5.7 AutenticacaoEntryPoint](#57-autenticacaoentrypoint)
   - [5.8 SecurityConfiguracao](#58-securityconfiguracao)
6. [Fluxo Completo de Autenticação](#6-fluxo-completo-de-autenticação)
7. [Como Usar no Controller](#7-como-usar-no-controller)
8. [Testando com Swagger / Postman](#8-testando-com-swagger--postman)
9. [Checklist de Implementação](#9-checklist-de-implementação)

---

## 1. Visão Geral

A autenticação JWT (JSON Web Token) permite que a API valide a identidade do usuário em cada requisição sem manter estado no servidor (stateless). O fluxo é:

```
┌─────────────────────────────────────────────────────────────────┐
│                    FLUXO DE AUTENTICAÇÃO JWT                     │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  1. LOGIN                                                        │
│     POST /auth/login {email, senha}                              │
│       → AuthenticationManager.authenticate()                     │
│         → AutenticacaoProvider.authenticate()                    │
│           → AutenticacaoService.loadUserByUsername() [busca DB]  │
│           → BCrypt.matches(senha, hash)                          │
│       → GerenciadorTokenJwt.generateToken(authentication)        │
│       ← Retorna JWT ao client                                   │
│                                                                  │
│  2. REQUISIÇÕES AUTENTICADAS                                     │
│     GET /produtos  (Header: Authorization: Bearer <token>)       │
│       → AutenticacaoFilter.doFilterInternal()                    │
│         → Extrai token do header/cookie                          │
│         → GerenciadorTokenJwt.getUsernameFromToken()             │
│         → GerenciadorTokenJwt.validateToken()                    │
│         → SecurityContext recebe autenticação                    │
│       → Controller processa normalmente                          │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

---

## 2. Dependências

No `pom.xml`, são necessárias:

```xml
<!-- Spring Security -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>

<!-- JJWT (JSON Web Token) -->
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.6</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.12.6</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.12.6</version>
    <scope>runtime</scope>
</dependency>
```

**Por que 3 artefatos JJWT?**
- `jjwt-api`: interfaces e classes públicas (compile-time)
- `jjwt-impl`: implementação interna (runtime)
- `jjwt-jackson`: serialização JSON (runtime)

Essa separação segue o princípio de baixo acoplamento — seu código só depende da API.

---

## 3. Configuração (application.properties)

```properties
# Chave secreta para assinar tokens (Base64, mínimo 256 bits / 32 bytes)
# ⚠️ Em produção, use variável de ambiente: ${JWT_SECRET}
jwt.secret=${JWT_SECRET:c2VjcmV0LWtleS1wZXJmdW1hcmlhLWJhY2tlbmQtand0LXNlY3JldC1rZXktMjU2Yml0cw==}

# Validade do token em segundos (3600 = 1 hora)
jwt.validity=${JWT_VALIDITY:3600}
```

**Gerando uma chave segura:**
```bash
# Gera uma chave aleatória de 256 bits em Base64
openssl rand -base64 32
```

---

## 4. Arquitetura dos Componentes

```
┌──────────────────────────────────────────────────────────────────┐
│                      COMPONENTES DE SEGURANÇA                     │
├──────────────────────────────────────────────────────────────────┤
│                                                                   │
│  config/                                                          │
│  ├── SecurityConfiguracao.java     ← Configuração central         │
│  │     Define filtros, CORS, CSRF, sessão, URLs públicas          │
│  │                                                                │
│  ├── AutenticacaoFilter.java       ← Filtro JWT (por requisição)  │
│  │     Extrai e valida token do header/cookie                     │
│  │                                                                │
│  ├── AutenticacaoProvider.java     ← Validação de credenciais     │
│  │     BCrypt.matches(senha, hash)                                │
│  │                                                                │
│  ├── AutenticacaoEntryPoint.java   ← Handler de erro 401/403     │
│  │     Retorna status HTTP correto em falhas de auth              │
│  │                                                                │
│  └── GerenciadorTokenJwt.java      ← Utilitário JWT              │
│        Gera, parseia e valida tokens                              │
│                                                                   │
│  service/                                                         │
│  ├── AutenticacaoService.java      ← UserDetailsService          │
│  │     Busca usuário no banco por email                           │
│  │                                                                │
│  └── UsuarioService.java           ← Lógica de negócio           │
│        Login, criação de usuário                                  │
│                                                                   │
│  dto/auth/                                                        │
│  └── UsuarioDetalhesDto.java       ← Adapter UserDetails         │
│        Adapta Usuario para Spring Security                        │
│                                                                   │
│  repository/                                                      │
│  └── UsuarioRepository.java        ← JPA Repository              │
│        findByEmail()                                              │
│                                                                   │
└──────────────────────────────────────────────────────────────────┘
```

---

## 5. Passo a Passo da Implementação

### 5.1 UsuarioRepository

**Arquivo:** `src/main/java/com/perfumaria/repository/UsuarioRepository.java`

O repository precisa ter o método `findByEmail` para que o Spring Security consiga buscar o usuário pelo email (que é o username de autenticação).

```java
package com.perfumaria.repository;

import com.perfumaria.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {
    Optional<Usuario> findByEmail(String email);
}
```

**Por que `Optional`?** Permite tratar a ausência do usuário de forma segura, sem retornar `null`.

---

### 5.2 UsuarioDetalhesDto (UserDetails)

**Arquivo:** `src/main/java/com/perfumaria/dto/auth/UsuarioDetalhesDto.java`

O Spring Security não trabalha diretamente com a entidade `Usuario`. Ele espera um `UserDetails`. Essa classe é o **adapter** que converte a entidade do seu projeto para o formato que o Spring Security entende.

```java
package com.perfumaria.dto.auth;

import com.perfumaria.model.Usuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.*;

public class UsuarioDetalhesDto implements UserDetails {

    private final String nome;
    private final String email;
    private final String senha;

    public UsuarioDetalhesDto(Usuario usuario) {
        this.nome = usuario.getNome();
        this.email = usuario.getEmail();
        this.senha = usuario.getSenha();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public String getPassword() { return senha; }

    @Override
    public String getUsername() { return email; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}
```

**Pontos importantes:**
- `getUsername()` retorna o **email**, pois é usado como identificador de login
- `getPassword()` retorna a **senha hashada** (BCrypt) — o Spring Security compara internamente
- `getAuthorities()` retorna as **roles/permissões** do usuário

---

### 5.3 AutenticacaoService (UserDetailsService)

**Arquivo:** `src/main/java/com/perfumaria/service/AutenticacaoService.java`

Implementa `UserDetailsService`, a interface do Spring Security para carregar usuários do banco. O Spring Security chama `loadUserByUsername()` automaticamente durante a autenticação.

```java
@Service
public class AutenticacaoService implements UserDetailsService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(username);

        if (usuarioOpt.isEmpty()) {
            throw new UsernameNotFoundException(
                String.format("usuário: %s não encontrado", username));
        }

        return new UsuarioDetalhesDto(usuarioOpt.get());
    }
}
```

**Fluxo:**
1. Spring Security chama `loadUserByUsername("email@exemplo.com")`
2. Busca no banco via `UsuarioRepository.findByEmail()`
3. Converte `Usuario` → `UsuarioDetalhesDto` (que implementa `UserDetails`)
4. Retorna para o Spring Security comparar a senha

---

### 5.4 GerenciadorTokenJwt

**Arquivo:** `src/main/java/com/perfumaria/config/GerenciadorTokenJwt.java`

Responsável por toda operação com tokens JWT: gerar, extrair dados, validar.

**Métodos principais:**

| Método | Descrição |
|--------|-----------|
| `generateToken(Authentication)` | Gera um token JWT assinado com as claims do usuário |
| `getUsernameFromToken(String)` | Extrai o email (subject) do token |
| `validateToken(String, UserDetails)` | Verifica se token é válido (assinatura + expiração + username) |
| `getExpirationDateFromToken(String)` | Extrai a data de expiração |

**Estrutura de um token JWT gerado:**

```
Header:  {"alg": "HS256"}
Payload: {
  "sub": "usuario@email.com",        ← subject (email)
  "authorities": "ROLE_USER",        ← permissões
  "iat": 1713142800,                 ← issued at (timestamp)
  "exp": 1713146400                  ← expiration (timestamp)
}
Signature: HMAC-SHA256(header + payload, secret_key)
```

**Configuração via `@Value`:**
- `jwt.secret` → chave para assinar/verificar (Base64)
- `jwt.validity` → tempo de expiração em segundos

---

### 5.5 AutenticacaoProvider

**Arquivo:** `src/main/java/com/perfumaria/config/AutenticacaoProvider.java`

Provider customizado que define **como** as credenciais são validadas no login.

```
POST /auth/login → AuthenticationManager → AutenticacaoProvider
                                            ├── loadUserByUsername() → busca no banco
                                            └── BCrypt.matches(senha, hash) → compara
```

O `PasswordEncoder` (BCrypt) faz a comparação de forma segura — não é possível reverter o hash, apenas verificar se a senha digitada corresponde.

---

### 5.6 AutenticacaoFilter (OncePerRequestFilter)

**Arquivo:** `src/main/java/com/perfumaria/config/AutenticacaoFilter.java`

Filtro que intercepta **toda requisição HTTP** e verifica se há um token JWT válido. Ele é executado antes dos controllers.

**Estratégia de extração do token (dupla origem):**

```
Requisição HTTP
  ↓
  1. Verifica cookie "authToken" (prioridade para browsers)
  ↓ não encontrou?
  2. Verifica header "Authorization: Bearer <token>"
  ↓ encontrou token?
  3. JJWT parseia e valida assinatura + expiração
  ↓ válido?
  4. Carrega UserDetails do banco
  5. Registra autenticação no SecurityContext
  ↓
  Controller processa a requisição
```

**Por que `OncePerRequestFilter`?** Garante que o filtro execute exatamente **uma vez por requisição**, mesmo que a requisição seja redirecionada internamente.

---

### 5.7 AutenticacaoEntryPoint

**Arquivo:** `src/main/java/com/perfumaria/config/AutenticacaoEntryPoint.java`

Handler chamado quando uma requisição a um endpoint protegido falha na autenticação.

| Exceção | Status HTTP | Significado |
|---------|-------------|-------------|
| `BadCredentialsException` | 401 Unauthorized | Credenciais inválidas |
| `InsufficientAuthenticationException` | 401 Unauthorized | Sem token no header |
| Outras | 403 Forbidden | Autenticado, mas sem permissão |

---

### 5.8 SecurityConfiguracao

**Arquivo:** `src/main/java/com/perfumaria/config/SecurityConfiguracao.java`

Configuração central que conecta todos os componentes:

```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfiguracao {
    // ...
}
```

**Beans registrados:**

| Bean | Responsabilidade |
|------|-----------------|
| `filterChain` | Cadeia de filtros (CORS, CSRF, URLs, sessão) |
| `authManager` | Gerencia autenticação com o AutenticacaoProvider |
| `jwtAuthenticationFilterBean` | Instancia o filtro JWT |
| `jwtAuthenticationUtilBean` | Instancia o gerenciador de tokens |
| `passwordEncoder` | BCryptPasswordEncoder |
| `corsConfigurationSource` | Política de CORS para o frontend |

**URLs públicas (sem autenticação):**
- `/swagger-ui/**`, `/v3/api-docs/**` — documentação
- `/auth/**` — login/logout
- `/error/**` — páginas de erro

**Decisões de segurança:**
- **CSRF desabilitado**: APIs stateless com JWT não precisam (o token não é enviado automaticamente como cookies de sessão)
- **Sessão STATELESS**: o servidor não armazena sessão, cada requisição é autenticada pelo token
- **Filtro JWT antes do UsernamePasswordAuthenticationFilter**: garante que o token seja validado primeiro

---

## 6. Fluxo Completo de Autenticação

### Login (primeira vez)

```
Cliente                        Servidor
  │                               │
  │  POST /auth/login             │
  │  {email, senha}               │
  │ ─────────────────────────────>│
  │                               │ AutenticacaoProvider
  │                               │   ├── loadUserByUsername(email)
  │                               │   │   └── SELECT * FROM usuario WHERE email = ?
  │                               │   └── BCrypt.matches(senha, hash_do_banco)
  │                               │
  │                               │ GerenciadorTokenJwt.generateToken()
  │                               │   └── Jwts.builder()
  │                               │         .subject(email)
  │                               │         .claim("authorities", "ROLE_USER")
  │                               │         .expiration(agora + 1h)
  │                               │         .signWith(secretKey)
  │                               │         .compact()
  │                               │
  │  200 OK                       │
  │  {accessToken: "eyJ...",      │
  │   tokenType: "Bearer",        │
  │   expiresIn: 3600,            │
  │   usuario: {id, nome, email}} │
  │ <─────────────────────────────│
```

### Requisição autenticada

```
Cliente                        Servidor
  │                               │
  │  GET /produtos                │
  │  Authorization: Bearer eyJ... │
  │ ─────────────────────────────>│
  │                               │ AutenticacaoFilter
  │                               │   ├── extrairToken() → "eyJ..."
  │                               │   ├── getUsernameFromToken() → "usuario@email.com"
  │                               │   ├── loadUserByUsername() → UserDetails
  │                               │   └── validateToken() → true
  │                               │   └── SecurityContext.setAuthentication()
  │                               │
  │                               │ ProdutosController.listar()
  │                               │   └── processa normalmente
  │                               │
  │  200 OK                       │
  │  [{produto1}, {produto2}]     │
  │ <─────────────────────────────│
```

---

## 7. Como Usar no Controller

O `AuthController` já está preparado. Para implementar o login com o `UsuarioService`:

```java
@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticação")
public class AuthController {

    @Autowired
    private UsuarioService usuarioService;

    @PostMapping("/login")
    public ResponseEntity<AuthTokenResponseDTO> login(@RequestBody LoginRequestDTO request) {
        AuthTokenResponseDTO response = usuarioService.autenticar(
            request.getEmail(), request.getSenha()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        SecurityContextHolder.clearContext();
        return ResponseEntity.noContent().build();
    }
}
```

**Para acessar o usuário autenticado em qualquer controller:**

```java
@GetMapping("/meu-perfil")
public ResponseEntity<?> meuPerfil() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    String email = auth.getName(); // email do usuário autenticado
    // buscar dados do usuário pelo email...
    return ResponseEntity.ok(...);
}
```

---

## 8. Testando com Swagger / Postman

### Swagger UI

1. Acesse `http://localhost:8080/swagger-ui.html`
2. Execute `POST /auth/login` com email e senha
3. Copie o `accessToken` da resposta
4. Clique no botão **Authorize** (cadeado) no topo da página
5. Cole o token no campo (formato: `Bearer eyJ...`)
6. Agora todas as requisições incluirão o token automaticamente

### Postman

1. Execute `POST /auth/login` com body JSON:
   ```json
   {"email": "usuario@email.com", "senha": "senha123"}
   ```
2. Copie o `accessToken` da resposta
3. Em outras requisições, vá em **Authorization** → **Type: Bearer Token** → cole o token

### cURL

```bash
# Login
TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"usuario@email.com","senha":"senha123"}' \
  | jq -r '.accessToken')

# Requisição autenticada
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/produtos
```

---

## 9. Checklist de Implementação

- [x] Adicionar dependências JJWT no `pom.xml`
- [x] Adicionar `spring-boot-starter-security` no `pom.xml`
- [x] Configurar `jwt.secret` e `jwt.validity` no `application.properties`
- [x] Criar `UsuarioRepository` com `findByEmail()`
- [x] Criar `UsuarioDetalhesDto` (implements `UserDetails`)
- [x] Criar `AutenticacaoService` (implements `UserDetailsService`)
- [x] Criar `GerenciadorTokenJwt` (gerar/validar tokens)
- [x] Criar `AutenticacaoProvider` (validar credenciais com BCrypt)
- [x] Criar `AutenticacaoFilter` (interceptar requisições e validar JWT)
- [x] Criar `AutenticacaoEntryPoint` (handler 401/403)
- [x] Criar `SecurityConfiguracao` (configurar filter chain, CORS, CSRF, sessão)
- [x] Adicionar `/auth/**` nas URLs permitidas
- [ ] Implementar lógica real no `AuthController` (chamar `UsuarioService`)
- [ ] Cadastrar um usuário com senha BCrypt no banco para testar
- [ ] Testar login e requisições autenticadas

---

> **⚠️ Segurança em produção:**
> - Nunca commite a chave JWT real — use variáveis de ambiente (`JWT_SECRET`)
> - Use HTTPS para proteger o token em trânsito
> - Defina um tempo de expiração adequado (ex: 1h para access token)
> - Considere implementar refresh tokens para renovação silenciosa
