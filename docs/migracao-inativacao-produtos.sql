-- MySQL: executar uma vez em bancos existentes, antes de publicar a nova API.
-- Os nomes das constraints abaixo correspondem ao schema do projeto.
ALTER TABLE DecantsPreco ADD COLUMN status TINYINT NOT NULL DEFAULT 1;
ALTER TABLE BodySplashPreco ADD COLUMN status TINYINT NOT NULL DEFAULT 1;

UPDATE DecantsPreco d
JOIN Produto p ON p.idProduto = d.Produto_idProduto
SET d.status = 0
WHERE p.status = 0;

UPDATE BodySplashPreco b
JOIN Produto p ON p.idProduto = b.Produto_idProduto
SET b.status = 0
WHERE p.status = 0;

ALTER TABLE DecantsPreco
    DROP FOREIGN KEY fk_decants_produto,
    ADD CONSTRAINT fk_decants_produto FOREIGN KEY (Produto_idProduto)
        REFERENCES Produto (idProduto) ON DELETE RESTRICT;

ALTER TABLE BodySplashPreco
    DROP FOREIGN KEY fk_bodysplash_produto,
    ADD CONSTRAINT fk_bodysplash_produto FOREIGN KEY (Produto_idProduto)
        REFERENCES Produto (idProduto) ON DELETE RESTRICT;
