-- Migração MANUAL do refactor da API para MySQL 8.
-- Este arquivo não é Flyway e não deve ser executado automaticamente na inicialização.
-- Faça backup, teste em homologação e execute cada fase depois de revisar os SELECTs.

SET @schema_name = DATABASE();

DROP PROCEDURE IF EXISTS add_column_if_missing;
DELIMITER $$
CREATE PROCEDURE add_column_if_missing(
    IN table_name_param VARCHAR(64),
    IN column_name_param VARCHAR(64),
    IN column_definition_param VARCHAR(255)
)
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = @schema_name
          AND TABLE_NAME = table_name_param
          AND COLUMN_NAME = column_name_param
    ) THEN
        SET @ddl = CONCAT(
            'ALTER TABLE `', table_name_param, '` ADD COLUMN `',
            column_name_param, '` ', column_definition_param
        );
        PREPARE statement_to_run FROM @ddl;
        EXECUTE statement_to_run;
        DEALLOCATE PREPARE statement_to_run;
    END IF;
END$$
DELIMITER ;

-- Fase 1: colunas novas inicialmente anuláveis para permitir backfill seguro.
CALL add_column_if_missing('Cliente', 'email', 'VARCHAR(100) NULL');
CALL add_column_if_missing('Fornecedor', 'cnpj', 'VARCHAR(14) NULL');
CALL add_column_if_missing('Fornecedor', 'numero', 'VARCHAR(45) NULL');

CALL add_column_if_missing('Produto', 'precoPago', 'DOUBLE NULL');
CALL add_column_if_missing('Produto', 'precoVenda', 'DOUBLE NULL');
CALL add_column_if_missing('Produto', 'volume', 'DOUBLE NULL');
CALL add_column_if_missing('Produto', 'medida', 'VARCHAR(45) NULL');
CALL add_column_if_missing('Produto', 'genero', 'VARCHAR(45) NULL');
CALL add_column_if_missing('Produto', 'estoqueAtual', 'INT NULL DEFAULT 0');

CALL add_column_if_missing('Venda', 'subtotal', 'DOUBLE NULL DEFAULT 0');
CALL add_column_if_missing('Venda', 'tipoVenda', 'VARCHAR(15) NULL');
CALL add_column_if_missing('Venda', 'canalVendaOnline', 'VARCHAR(15) NULL');
CALL add_column_if_missing('Venda', 'desconto', 'DOUBLE NULL DEFAULT 0');
CALL add_column_if_missing('Venda', 'tipoDesconto', 'VARCHAR(15) NULL');
CALL add_column_if_missing('Venda', 'dataEnvio', 'TIMESTAMP NULL');
CALL add_column_if_missing('Venda', 'valorFrete', 'DOUBLE NULL DEFAULT 0');
CALL add_column_if_missing('Venda', 'status', 'VARCHAR(15) NULL');

CREATE TABLE IF NOT EXISTS DecantsPreco (
    idDecantsPreco INT NOT NULL AUTO_INCREMENT,
    Produto_idProduto INT NOT NULL,
    preco2ml DECIMAL(10,2) NULL,
    preco3ml DECIMAL(10,2) NULL,
    preco5ml DECIMAL(10,2) NULL,
    preco10ml DECIMAL(10,2) NULL,
    PRIMARY KEY (idDecantsPreco),
    CONSTRAINT uq_decants_produto UNIQUE (Produto_idProduto),
    CONSTRAINT fk_decants_produto FOREIGN KEY (Produto_idProduto)
        REFERENCES Produto (idProduto) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS BodySplashPreco (
    idBodySplashPreco INT NOT NULL AUTO_INCREMENT,
    Produto_idProduto INT NOT NULL,
    preco10ml DECIMAL(10,2) NULL,
    preco15ml DECIMAL(10,2) NULL,
    preco20ml DECIMAL(10,2) NULL,
    preco25ml DECIMAL(10,2) NULL,
    preco30ml DECIMAL(10,2) NULL,
    PRIMARY KEY (idBodySplashPreco),
    CONSTRAINT uq_bodysplash_produto UNIQUE (Produto_idProduto),
    CONSTRAINT fk_bodysplash_produto FOREIGN KEY (Produto_idProduto)
        REFERENCES Produto (idProduto) ON DELETE CASCADE
);

-- Fase 2: BACKFILL obrigatório antes de NOT NULL/UNIQUE.
-- Cliente.email e Fornecedor.cnpj não podem ser inferidos com segurança.
-- Preencha valores reais; não use placeholders em produção.
SELECT idCliente, nome, email
FROM Cliente
WHERE email IS NULL OR TRIM(email) = '';

SELECT email, COUNT(*) AS quantidade
FROM Cliente
WHERE email IS NOT NULL AND TRIM(email) <> ''
GROUP BY LOWER(TRIM(email))
HAVING COUNT(*) > 1;

SELECT idFornecedor, nome, cnpj
FROM Fornecedor
WHERE cnpj IS NULL OR cnpj NOT REGEXP '^[0-9]{14}$';

SELECT cnpj, COUNT(*) AS quantidade
FROM Fornecedor
WHERE cnpj IS NOT NULL
GROUP BY cnpj
HAVING COUNT(*) > 1;

-- Se o schema antigo tinha Produto.preco, copie-o para precoVenda após confirmar
-- a semântica local. Exemplo manual: UPDATE Produto SET precoVenda = preco
-- WHERE precoVenda IS NULL;
SELECT idProduto, nome, precoVenda
FROM Produto
WHERE precoVenda IS NULL;

-- ATENÇÃO: ajuste os dados legados de Venda manualmente.
-- tipoVenda aceita PRESENCIAL/ONLINE; canalVendaOnline aceita WHATSAPP/SITE e
-- deve ser preenchido apenas para ONLINE; tipoDesconto aceita VALOR/PERCENTUAL;
-- status aceita PENDENTE/FINALIZADA/CANCELADA. Não deduza esses valores sem
-- validar as antigas colunas tipo, flags e regras de negócio do seu banco.
SELECT idVenda, tipo, tipoVenda, canalVendaOnline, tipoDesconto, status
FROM Venda
WHERE tipoVenda IS NULL
   OR tipoVenda NOT IN ('PRESENCIAL', 'ONLINE')
   OR status IS NULL
   OR status NOT IN ('PENDENTE', 'FINALIZADA', 'CANCELADA')
   OR (tipoVenda = 'ONLINE' AND canalVendaOnline NOT IN ('WHATSAPP', 'SITE'))
   OR (tipoVenda = 'PRESENCIAL' AND canalVendaOnline IS NOT NULL);

-- Fase 3: execute SOMENTE quando os SELECTs anteriores não retornarem pendências.
-- ALTER TABLE Cliente MODIFY email VARCHAR(100) NOT NULL;
-- CREATE UNIQUE INDEX uq_cliente_email ON Cliente (email);
-- ALTER TABLE Fornecedor MODIFY cnpj VARCHAR(14) NOT NULL;
-- CREATE UNIQUE INDEX uq_fornecedor_cnpj ON Fornecedor (cnpj);
-- ALTER TABLE Produto MODIFY precoVenda DOUBLE NOT NULL;
-- ALTER TABLE Produto MODIFY estoqueAtual INT NOT NULL DEFAULT 0;
-- ALTER TABLE Venda MODIFY tipoVenda VARCHAR(15) NOT NULL;
-- ALTER TABLE Venda MODIFY status VARCHAR(15) NOT NULL DEFAULT 'PENDENTE';

-- Antes de criar índices, confirme se já existem com nomes diferentes.
SELECT TABLE_NAME, INDEX_NAME, COLUMN_NAME
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = @schema_name
  AND TABLE_NAME IN ('Cliente', 'Fornecedor', 'DecantsPreco', 'BodySplashPreco')
ORDER BY TABLE_NAME, INDEX_NAME, SEQ_IN_INDEX;

DROP PROCEDURE IF EXISTS add_column_if_missing;