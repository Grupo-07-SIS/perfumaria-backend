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
