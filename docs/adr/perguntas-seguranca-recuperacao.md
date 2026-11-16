# ADR — Segurança da conta e recuperação limitada

Status: aceita; escopo backend + SQL. Data: 2026-11-14.

## Decisões e motivos

- Contract-First: contrato público em OpenAPI; arquitetura em camadas DTO → Controller → Service → Repository. Domínio Segurança da Conta, sem arquitetura hexagonal. TDD/BDD e exemplos parametrizados para regras de negócio.
- Usuario 1:N PerguntaSegurancaUsuario; produto permite zero ou exatamente três. UNIQUE por usuário/ordem e CHECK 1..3 impedem mais de três. Lock pessimista do usuário serializa substituição/recuperação; validação completa e transação impedem gravação parcial. Uma coleção incompleta importada é considerada indisponível, nunca autenticadora.
- Apenas perguntas recebem `trim()` antes de validar/persistir, comparação distinta case-sensitive após trim. Respostas são sequências exatas, inclusive espaços, acentos, pontuação e NFC/NFD. Não brancas e até 1024 bytes UTF-8. UTF-16 malformado é rejeitado para evitar substituições silenciosas no encoding.
- PBKDF2-HMAC-SHA256 separado, formato `{pbkdf2-sha256-v1}` + salt/hash hexadecimal (Spring v5.8: 310000 iterações, salt16, hash256). BCrypt trunca/limita entradas longas, portanto não serve para respostas. Senhas continuam BCrypt, novas senhas 8..72 bytes UTF-8, confirmação exata.
- Email só identifica; NÃO prova posse. Sem email/SMS/MFA, perguntas retornadas a quem conhece email implicam enumeração e exposição residual. Erro genérico para ausente/inativo/incompleto e respostas incorretas; não afirmar que isso elimina enumeração. Perguntas de baixa entropia não tornam o fluxo invulnerável. Administrador orienta o usuário, mas não há bypass implementado.
- Tokens opacos SecureRandom32/Base64URL, somente SHA256 persistido. Fases PERGUNTAS (10min), REDEFINICAO (5min), CONSUMIDA/REVOGADA. Só `X-Recuperacao-Token`, sem URL/storage/logs. Nunca UserDetails/JWT/SecurityContext. Novo desafio revoga o anterior, mas não apaga limites.
- Locks: Usuario → RecuperacaoSenha → mutex de limites no banco. O mutex preexistente resolve corrida na primeira inserção de chave, inclusive múltiplas instâncias. É uma serialização global simples; custo de throughput aceito nesta versão. Otimização futura por upsert/locks por chave exige preservar a ordem e testar concorrência. JDBC participa da mesma transação JPA.
- Recuperação executa com isolamento READ_COMMITTED; estados dos limites são lidos com SELECT FOR UPDATE após o mutex. Evita snapshots antigos sob REPEATABLE READ padrão do MySQL, perda de incrementos e reutilização concorrente de autorização. Validação de concorrência automatizada em H2; MySQL real continua obrigatório antes de produção.
- Limite global por conta: cinco falhas em janela FIXA de oito horas desde primeira falha. Tentativas posteriores não estendem a janela. Ao atingir a quinta falha: 429 e desafio revogado. Ao expirar: contador zero; próxima falha inicia nova janela. Sucesso, login, novo desafio ou reinício não zeram antecipadamente. Expiração é aplicada atomicamente no acesso (ou purge), sem exigir timer por conta.
- Início separado persistente: padrão cinco/15min por email e vinte/15min por IP. Verificação/redefinição: vinte requisições/15min por IP, inclusive tokens ausentes/invalidos; mais conservador que contar apenas respostas erradas. Configuráveis por ambiente. Contador por desafio máximo cinco; validações malformadas não são comparações de respostas e não incrementam conta, mas contam IP. Bloqueios não afetam login normal.
- `noRollbackFor=SegurancaException` no orquestrador E no participante de limites: erros esperados fazem commit das falhas/quotas. Falhas inesperadas de SQL/encoder fazem rollback. Nenhum erro de domínio é lançado depois de mudar senha; consumo, BCrypt, revogação de todos e incremento versão são uma transação.
- Chaves HMAC: `RECUPERACAO_HMAC_SECRET` Base64 ≥32 bytes, OU derivação HMAC-SHA256 da chave JWT com contexto `perfumaria/recuperacao/limites/v1`. Sem novo segredo hardcoded. Produção exige JWT_SECRET forte, privado e estável; o fallback JWT legado do desenvolvimento NÃO é seguro para produção. Todas instâncias usam mesmos segredos. Mudança do HMAC altera identidade das quotas: coordenar rotação sem apagar contadores ativos (aguardar fim das janelas/manutenção).
- `versaoAutenticacao` no JWT; banco e conta ativa sempre consultados. Legado sem claim só versão zero. Reset incrementa versão e revoga JWTs anteriores. Alteração de status também impede login/filtro. Status/versão/senha permanecem JsonIgnore no resumo HTTP.
- Publicação somente por método+path para login/logout/csrf e três POSTs recovery. Cookies antigos são ignorados nessas rotas. GET CSRF materializa cookie HttpOnly XSRF-TOKEN e JSON com header X-CSRF-TOKEN. PUT perguntas exige CSRF tanto bearer quanto cookie. CORS com origens explícitas, Retry-After exposto. CSRF das demais escritas legadas por cookie continua dívida explícita fora deste escopo. `/auth/**` não é mais público.
- TLS e cookie.secure em produção. H2 em memória não garante persistência entre processos: produção deve usar MySQL persistente. IP é `remoteAddr`; forwarded headers desativados. Proxy confiável requer configuração explícita de infraestrutura; nunca aceitar X-Forwarded-For arbitrário. Default SameSite=Lax atende origens locais same-site; implantação cross-site requer revisão deliberada de SameSite=None+Secure/CORS.
- Cache-Control no-store em respostas/erros desta feature; ErrorResponseDTO utiliza campo `message`, não `mensagem`; 429 com Retry-After em segundos. Logs não incluem payloads, tokens, hashes ou valores bind. Auditoria apenas evento/outcome sem conteúdo sensível; não habilitar request-body logging em proxy/APM.
- Purge opcional por ambiente, retenção default um dia após expiração, nunca remove perguntas/mutex. Transações separadas para tokens e limites: nunca segura simultaneamente seus locks, não adquire usuário depois. Não apaga quota vigente.

## Exemplos BDD / aceitação

1. Given três perguntas com espaços e respostas exatas, When cadastro com senha atual+CSRF, Then perguntas trimmed, respostas PBKDF2, status completo e 204.
2. Given `João, Silva.`, When qualquer caixa/acentuação/pontuação/espaço/sequência Unicode muda, Then erro único; diferenças além byte72 também falham.
3. Given primeira falha em T, When quinta falha em T+7h, Then bloqueio termina em T+8h e Retry-After=3600, não T+15h; novo desafio não burla.
4. Given autorização válida, When dois resets simultâneos, Then um único sucesso e versão incrementada uma vez; JWT antigo falha e nova senha exige novo login.
5. Given cookie JWT antigo, When recuperação pública, Then cookie ignorado e nenhuma sessão nova é emitida.

## Migração / rollback

Backup antes da migração incremental MySQL (>=8.0.16), executar uma vez com escrituras suspensas. DDL faz commit implícito. Não remover CodigoRecuperacao/colunas legadas. Deploy schema antes do backend. Rollback da aplicação preserva tabelas/hash/versão; não executar rollback destrutivo. Versão zero preserva JWT legado só até primeira alteração de credenciais.

### Script incremental MySQL

Selecione o banco existente e execute o bloco uma única vez após o backup, antes
do deploy. Para banco novo, use `schema.sql` em vez desta migração.

```sql
-- MySQL >=8.0.16; aplicar UMA VEZ após backup, em janela de manutenção.
-- Selecionar o banco de destino antes. Nenhum DROP, nenhuma alteração do legado.
-- DDL MySQL faz commit implícito: validar cada etapa e registrar aplicação.
ALTER TABLE Usuario ADD COLUMN versaoAutenticacao INT NOT NULL DEFAULT 0;

CREATE TABLE IF NOT EXISTS PerguntaSegurancaUsuario (
    idPerguntaSeguranca BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    fkUsuario BINARY(16) NOT NULL,
    ordem SMALLINT NOT NULL CHECK (ordem BETWEEN 1 AND 3),
    pergunta VARCHAR(255) NOT NULL,
    respostaHash VARCHAR(255) NOT NULL,
    criadoEm TIMESTAMP(6) NOT NULL,
    atualizadoEm TIMESTAMP(6) NOT NULL,
    CONSTRAINT uq_pergunta_usuario_ordem UNIQUE (fkUsuario, ordem),
    INDEX ix_pergunta_usuario (fkUsuario),
    CONSTRAINT fk_pergunta_usuario FOREIGN KEY (fkUsuario) REFERENCES Usuario(idUsuario) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS RecuperacaoSenha (
    idRecuperacao BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    fkUsuario BINARY(16) NOT NULL,
    tokenDesafioHash CHAR(64) NOT NULL UNIQUE,
    tokenRedefinicaoHash CHAR(64) UNIQUE,
    fase VARCHAR(24) NOT NULL CHECK (fase IN ('PERGUNTAS','REDEFINICAO','CONSUMIDA','REVOGADA')),
    tentativas SMALLINT NOT NULL DEFAULT 0,
    criadoEm TIMESTAMP(6) NOT NULL,
    expiraEm TIMESTAMP(6) NOT NULL,
    consumidoEm TIMESTAMP(6) NULL,
    INDEX ix_recuperacao_usuario_fase (fkUsuario, fase),
    INDEX ix_recuperacao_expira (expiraEm),
    CONSTRAINT fk_recuperacao_usuario FOREIGN KEY (fkUsuario) REFERENCES Usuario(idUsuario) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS LimiteRecuperacaoSenha (
    chaveHash CHAR(64) NOT NULL,
    escopo VARCHAR(32) NOT NULL,
    inicioJanela DATETIME(6) NOT NULL,
    expiraEm DATETIME(6) NOT NULL,
    contador INT NOT NULL DEFAULT 0 CHECK (contador >= 0),
    bloqueadoAte DATETIME(6) NULL,
    PRIMARY KEY (chaveHash, escopo),
    INDEX ix_limite_expira (expiraEm)
) ENGINE=InnoDB;
INSERT INTO LimiteRecuperacaoSenha (chaveHash, escopo, inicioJanela, expiraEm, contador)
SELECT REPEAT('0', 64), 'MUTEX', '2000-01-01', '9999-01-01', 0
WHERE NOT EXISTS (SELECT 1 FROM LimiteRecuperacaoSenha WHERE escopo = 'MUTEX');

-- Se interrompido após ALTER: inspecionar INFORMATION_SCHEMA.COLUMNS; retomar
-- somente os CREATE/INSERT restantes. Não reaplicar ALTER se a coluna existe.
-- Não adicionar perguntas ou respostas aos usuários existentes.
-- H2 de desenvolvimento usa schemah2.sql (UUID); esta migração é exclusivamente MySQL.
```

### Integração com origin/main
- Preservados configuração de produção MySQL/validate, perfis dev/test separados, origem CORS por perfil, validação do segredo JWT, organização e propriedade no resumo autenticado e alterações autenticadas de email/senha.
- UUID de Usuario e suas FKs usam BINARY(16) em MySQL e UUID em schemah2.sql; a migração incremental acompanha esse contrato remoto. Não aplicar a migração anterior CHAR(36) em banco BINARY(16).
- Alterações autenticadas de senha/email usam READ_COMMITTED e lock pessimista do Usuario, revogam capabilities pendentes e incrementam versão JWT; a sessão retornada usa a nova versão e preserva organização. Recuperação continua sem login automático.
- Testes de persistência abrangem também as novas entidades. Fixtures de produto seguem tipoProduto independente da categoria olfativa; nenhuma regra de segurança foi relaxada.

Modelo Workbench deve ser atualizado por reverse engineering com ferramenta compatível; não editar arquivo binário manualmente. Diferenças prévias entre schemas de outras áreas não fazem parte desta migração.