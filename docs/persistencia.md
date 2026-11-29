# Persistencia: H2 e MySQL

## Scripts mantidos

Os quatro arquivos estao em `src\main\resources`:

| Ambiente | Estrutura | Dados base | Execucao |
| --- | --- | --- | --- |
| H2 local | `schemah2.sql` | `datah2.sql` | Automatica com perfil dev |
| H2 testes | `schemah2.sql` | `datah2.sql` | Automatica com perfil test |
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
os dados quando a aplicacao termina. Apenas o perfil `dev` configura a variavel
de sessao H2 que ativa as 42 vendas sinteticas de `datah2.sql`, distribuidas nos
ultimos 42 dias, com itens, custos e estoque consistentes, para demonstrar a
dashboard. No perfil `test`, ou sem essa variavel, o script mantem apenas os
dados base e nao altera o estoque para vendas. Para uma carga manual com as
vendas, execute `SET @perfumaria_vendas_dev = TRUE;` na mesma conexao H2 antes
de `datah2.sql`.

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

### CPF de clientes

Para um banco MySQL existente, faca backup e, com escritas suspensas, execute
uma unica vez antes de publicar o backend atualizado:

```sql
ALTER TABLE Cliente ADD COLUMN cpf VARCHAR(11) NULL;
```

O DDL faz commit implicito. A coluna permanece nula para clientes antigos;
novos cadastros e edicoes exigem CPF valido. Nao execute em bancos novos que
ja usam o schema atualizado. A migracao nao foi executada no banco real.

### Tipos de produto suportados

O catalogo atual aceita apenas `PERFUME` e `BODY_SPLASH`. Decants sao
apresentacoes fracionadas de perfumes, nao um terceiro tipo de cadastro.
Os seeds nao incluem `OUTRO` nem o antigo creme de exemplo. Criacao e edicao
rejeitam outros tipos mesmo quando um banco antigo ainda possui essa entrada.

Em bancos existentes, a mudanca dos seeds nao remove registros. Revise os
produtos legados antes de publica-la; use a inativacao do produto para retira-lo
do catalogo sem apagar o historico. Nao converta cremes em perfumes e nao exclua
vendas para ajustar a distribuicao. Uma venda legada de tipo nao suportado gera
erro explicito nesse indicador, em vez de ocultar receita ou soma-la a Decants.

### Migracao legada do tipo de produto

Antes de publicar a versao que filtra produtos por tipo, faca backup e execute
uma unica vez o bloco abaixo no banco MySQL existente, com escritas suspensas.
A migracao abaixo preserva o catalogo legado `TipoProduto` (PERFUME,
BODY_SPLASH e OUTRO) para associar registros historicos sem apagar produtos ou
categorias. Body Splash e identificado pelos precos existentes, pela categoria
legada ou pelo valor legado do campo de tipo; esse campo antigo e removido
somente depois da conversao. As quatro familias olfativas sao recriadas apenas
se estiverem ausentes; categorias antigas permanecem intactas. Os schemas para
novos bancos definem a tabela `TipoProduto` e a FK `fkTipoProduto`, tanto no
MySQL quanto no H2 local/testes.

DDL MySQL faz commit implicito: se a execucao for interrompida, inspecione o
estado antes de retomar. Nao aplique esta migracao em bancos novos que ja usam
o schema atual.

```sql
-- Run once on an existing MySQL database after creating a backup.
-- Adds a lookup table and a separate product-type FK. Existing categories and
-- product rows are retained; olfactory categories are never used as product types.
-- The legacy tipoProduto string is copied before it is removed.
CREATE TABLE TipoProduto (
    idTipoProduto BIGINT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(30) NOT NULL,
    descricao VARCHAR(45) NOT NULL,
    PRIMARY KEY (idTipoProduto),
    CONSTRAINT uq_tipo_produto_codigo UNIQUE (codigo)
);

INSERT INTO TipoProduto (codigo, descricao) VALUES
    ('PERFUME', 'Perfume'),
    ('BODY_SPLASH', 'Body Splash'),
    ('OUTRO', 'Outro');

ALTER TABLE Produto
    ADD COLUMN fkTipoProduto BIGINT NULL;

UPDATE Produto p
JOIN TipoProduto t
  ON t.codigo = UPPER(REPLACE(TRIM(p.tipoProduto), ' ', '_'))
SET p.fkTipoProduto = t.idTipoProduto
WHERE p.tipoProduto IS NOT NULL;

UPDATE Produto p
JOIN TipoProduto t ON t.codigo = 'BODY_SPLASH'
LEFT JOIN Categoria c ON c.idCategoria = p.fkCategoria
LEFT JOIN BodySplashPreco b ON b.Produto_idProduto = p.idProduto
SET p.fkTipoProduto = t.idTipoProduto
WHERE p.fkTipoProduto IS NULL
  AND (b.Produto_idProduto IS NOT NULL
       OR LOWER(c.nome) = LOWER('Body Splash'));

UPDATE Produto p
JOIN TipoProduto t ON t.codigo = 'OUTRO'
LEFT JOIN Categoria c ON c.idCategoria = p.fkCategoria
SET p.fkTipoProduto = t.idTipoProduto
WHERE p.fkTipoProduto IS NULL
  AND LOWER(c.nome) = LOWER('Creme');

UPDATE Produto p
JOIN TipoProduto t ON t.codigo = 'PERFUME'
SET p.fkTipoProduto = t.idTipoProduto
WHERE p.fkTipoProduto IS NULL;

ALTER TABLE Produto
    MODIFY COLUMN fkTipoProduto BIGINT NOT NULL,
    ADD CONSTRAINT fk_produto_tipo
        FOREIGN KEY (fkTipoProduto) REFERENCES TipoProduto (idTipoProduto);

ALTER TABLE Produto
    DROP COLUMN tipoProduto;

-- Restore the four olfactory families without deleting legacy category rows.
INSERT INTO Categoria (nome)
SELECT 'Amadeirados' WHERE NOT EXISTS (SELECT 1 FROM Categoria WHERE nome = 'Amadeirados');
INSERT INTO Categoria (nome)
SELECT 'Ambarados' WHERE NOT EXISTS (SELECT 1 FROM Categoria WHERE nome = 'Ambarados');
INSERT INTO Categoria (nome)
SELECT 'Cítricos' WHERE NOT EXISTS (SELECT 1 FROM Categoria WHERE nome = 'Cítricos');
INSERT INTO Categoria (nome)
SELECT 'Florais' WHERE NOT EXISTS (SELECT 1 FROM Categoria WHERE nome = 'Florais');
```

Para a seguranca da conta, use a
[migracao incremental de perguntas de seguranca](adr/perguntas-seguranca-recuperacao.md#script-incremental-mysql).

## Fuso horario

`dataHoraVenda` e as datas de cadastro guardam o horario de Brasilia
(`America/Sao_Paulo`) como `LocalDateTime`/`LocalDate`, sem fuso. Como o Hibernate
usa `hibernate.jdbc.time_zone=UTC`, a JVM precisa rodar em UTC para que o valor
gravado seja igual ao lido pela aplicacao e ao usado pelas funcoes SQL do dashboard
(`hour`, `day`). Por isso `PerfumariaApplication` define o fuso padrao da JVM como
UTC na inicializacao, tanto localmente quanto no Railway. Nao remova essa linha:
com a JVM em Brasilia, o historico de vendas exibiria 3 horas a menos que o grafico.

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
3 clientes, 1 fornecedor, 4 enderecos, 13 produtos (8 perfumes e 5 body splash), 3 precos de decant,
3 precos de body splash e nenhuma venda. A carga adicional exclusiva de `dev`
acrescenta 42 vendas ao H2 e ajusta o estoque dos produtos relacionados.

As contas usam senhas de demonstracao conhecidas (`admin123` e `123123`).
Troque-as antes de uso publico; o seed nao e provisionamento seguro de producao.
Defaults SQL nao substituem NULL explicito enviado pela aplicacao.
