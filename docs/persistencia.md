# Persistencia: H2 e MySQL

## Scripts mantidos

Os quatro arquivos estao em `src\main\resources`:

| Ambiente | Estrutura | Dados base | Execucao |
| --- | --- | --- | --- |
| H2 local/testes | `schemah2.sql` | `datah2.sql` | Automatica com perfil dev ou test |
| MySQL | `schema.sql` | `data.sql` | Manual em banco vazio, estrutura antes dos dados |

Os scripts de criacao e carga inicial nao atualizam bancos existentes. A migracao
controlada do tipo de produto esta documentada abaixo. Nunca execute uma carga
inicial novamente sobre dados reais nem apague tabelas para corrigir uma
incompatibilidade sem backup e um plano de migracao especifico.

## H2

Ative `dev` para usar `application-dev.properties`, com H2, dados de exemplo,
console e JWT local descartavel, sem configurar MySQL ou editar arquivos:

```powershell
mvn "-Dspring-boot.run.profiles=dev" spring-boot:run
```

Na IDE, basta definir o perfil ativo como `dev`. Para producao, mantenha
`SPRING_PROFILES_ACTIVE=prod` no Railway, nunca `dev`. Sem perfil, a configuracao
padrao continua sendo MySQL de producao. Os testes com perfil `test` usam
`src\test\resources\application-test.properties`, sem depender do Railway.
O Hibernate nao altera o schema H2 (`ddl-auto=none`). O banco em memoria perde
os dados quando a aplicacao termina.

## MySQL / Railway

Configure `SPRING_PROFILES_ACTIVE=prod` no backend e referencie as variaveis
`MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER` e `MYSQLPASSWORD` do servico
MySQL. Informe tambem `JWT_SECRET`, Base64 com pelo menos 32 bytes aleatorios.

Para preparar um banco novo:

1. Mantenha o MySQL ligado e suspenda o backend.
2. Confirme a conexao e o banco selecionado no DBeaver.
3. Execute `schema.sql` inteiro com Alt+X, parando no primeiro erro.
4. Execute `data.sql` uma unica vez, tambem parando no primeiro erro.
5. Se a carga falhar, execute `ROLLBACK` na mesma conexao; nao continue ate COMMIT.
6. Publique o backend atualizado, que ja usa `ddl-auto=validate` para validar
   sem alterar tabelas. Remova eventuais overrides `update` no Railway.

O perfil `prod` usa `sql.init.mode=never`: nenhum seed e executado no deploy.
O padrao `ddl-auto=validate` nao cria nem modifica tabelas: uma incompatibilidade
impede a inicializacao. Prepare o schema manualmente antes do primeiro deploy;
mudancas em bancos existentes exigem migracoes controladas.

### Migracao do tipo de produto

Antes de publicar a versao que filtra produtos por tipo, faca backup e execute
uma unica vez `docs/migrations/2026-10-28-tipo-produto-estatico.sql` no banco
MySQL. A migracao cria o catalogo estatico `TipoProduto` (PERFUME,
BODY_SPLASH e OUTRO) e associa cada registro existente sem apagar produtos ou
categorias. Body Splash e identificado pelos precos existentes, pela categoria
legada ou pelo valor legado do campo de tipo; esse campo antigo e removido
somente depois da conversao. As quatro familias olfativas sao recriadas apenas
se estiverem ausentes; categorias antigas permanecem intactas. Os schemas para
novos bancos definem a tabela `TipoProduto` e a FK `fkTipoProduto`, tanto no
MySQL quanto no H2 local/testes.

## IDs e dados base

Todos os 12 IDs numericos usam AUTO_INCREMENT no MySQL. `Usuario.idUsuario`
e UUID gerado pelo Hibernate: H2 armazena UUID nativo e MySQL usa BINARY(16).
O seed MySQL usa `UUID_TO_BIN(UUID())` sem swap.

Os perfis de demonstracao usam IDs estaveis 1 e 2, mesmo com AUTO_INCREMENT.
No MySQL, o proximo ID avanca automaticamente; no seed H2, a identidade
de TipoUsuario e reiniciada em 3. Isso e exclusivo da carga inicial local.

A organizacao e criada sem dono; o usuario e inserido em seguida e entao
`fkDono` e atualizado. Clientes recebem organizacao no INSERT. Os seeds
informam o status dos precos fracionados explicitamente.

Ambas as cargas incluem 2 perfis, 1 organizacao, 4 usuarios, 4 categorias,
3 clientes, 1 fornecedor, 4 enderecos, 14 produtos, 3 precos de decant,
3 precos de body splash e nenhuma venda.

As contas usam senhas de demonstracao conhecidas (`admin123` e `123123`).
Troque-as antes de uso publico; o seed nao e provisionamento seguro de producao.
Defaults SQL nao substituem NULL explicito enviado pela aplicacao.
