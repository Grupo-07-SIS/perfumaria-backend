-- Migração MANUAL para MySQL. Nunca executar automaticamente na inicialização.
-- 1) Execute o arquivo inteiro uma vez. O preflight deve interromper por falta de mapas.
-- 2) Revise as listagens de registros legados sem organização e insira uma linha
--    explícita em cada tabela de mapeamento para cada registro aplicável.
-- 3) Execute novamente o arquivo: preflight interrompe sem atribuições completas.
-- Não há fallback para Perfumaria Central (nem qualquer outra organização).

DELIMITER //
DROP PROCEDURE IF EXISTS preparar_schema_dashboard//
CREATE PROCEDURE preparar_schema_dashboard()
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE()
                   AND table_name = 'Cliente' AND column_name = 'fkOrganizacao') THEN
        ALTER TABLE Cliente ADD COLUMN fkOrganizacao INT NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE()
                   AND table_name = 'Venda' AND column_name = 'fkOrganizacao') THEN
        ALTER TABLE Venda ADD COLUMN fkOrganizacao INT NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE()
                   AND table_name = 'Venda' AND column_name = 'dataHoraVenda') THEN
        ALTER TABLE Venda ADD COLUMN dataHoraVenda TIMESTAMP NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE()
                   AND table_name = 'ItensVenda' AND column_name = 'custoTotalSnapshot') THEN
        ALTER TABLE ItensVenda ADD COLUMN custoTotalSnapshot DOUBLE NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM information_schema.table_constraints WHERE constraint_schema = DATABASE()
                   AND table_name = 'Cliente' AND constraint_name = 'fk_cliente_organizacao') THEN
        ALTER TABLE Cliente ADD CONSTRAINT fk_cliente_organizacao
            FOREIGN KEY (fkOrganizacao) REFERENCES Organizacao(idOrganizacao);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM information_schema.table_constraints WHERE constraint_schema = DATABASE()
                   AND table_name = 'Venda' AND constraint_name = 'fk_venda_organizacao') THEN
        ALTER TABLE Venda ADD CONSTRAINT fk_venda_organizacao
            FOREIGN KEY (fkOrganizacao) REFERENCES Organizacao(idOrganizacao);
    END IF;
END//
CALL preparar_schema_dashboard()//
DROP PROCEDURE preparar_schema_dashboard//
DELIMITER ;

CREATE TABLE IF NOT EXISTS MigracaoClienteOrganizacao (
    idCliente INT NOT NULL PRIMARY KEY,
    idOrganizacao INT NOT NULL,
    CONSTRAINT fk_mig_cliente FOREIGN KEY (idCliente) REFERENCES Cliente(idCliente),
    CONSTRAINT fk_mig_cliente_org FOREIGN KEY (idOrganizacao) REFERENCES Organizacao(idOrganizacao)
);

CREATE TABLE IF NOT EXISTS MigracaoVendaOrganizacao (
    idVenda INT NOT NULL PRIMARY KEY,
    idOrganizacao INT NOT NULL,
    CONSTRAINT fk_mig_venda FOREIGN KEY (idVenda) REFERENCES Venda(idVenda),
    CONSTRAINT fk_mig_venda_org FOREIGN KEY (idOrganizacao) REFERENCES Organizacao(idOrganizacao)
);

-- Preencha manualmente com IDs conferidos; exemplos deliberadamente omitidos:
-- INSERT INTO MigracaoClienteOrganizacao (idCliente, idOrganizacao) VALUES (..., ...);
-- INSERT INTO MigracaoVendaOrganizacao (idVenda, idOrganizacao) VALUES (..., ...);

DELIMITER //
DROP PROCEDURE IF EXISTS validar_migracao_dashboard//
CREATE PROCEDURE validar_migracao_dashboard()
BEGIN
    IF EXISTS (SELECT 1 FROM Cliente c LEFT JOIN MigracaoClienteOrganizacao m USING (idCliente)
               WHERE c.fkOrganizacao IS NULL AND m.idCliente IS NULL) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Mapeie explicitamente todos os clientes legados sem organizacao';
    END IF;
    IF EXISTS (SELECT 1 FROM Venda v LEFT JOIN MigracaoVendaOrganizacao m USING (idVenda)
               WHERE v.fkOrganizacao IS NULL AND m.idVenda IS NULL) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Mapeie explicitamente todas as vendas legadas sem organizacao';
    END IF;
    IF EXISTS (SELECT 1 FROM Venda v
               JOIN MigracaoVendaOrganizacao mv ON mv.idVenda = v.idVenda
               JOIN Cliente c ON c.idCliente = v.fkCliente
               LEFT JOIN MigracaoClienteOrganizacao mc ON mc.idCliente = c.idCliente
               WHERE mv.idOrganizacao <> COALESCE(c.fkOrganizacao, mc.idOrganizacao)) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'A organizacao da venda deve coincidir com a do cliente';
    END IF;
    IF EXISTS (SELECT 1 FROM ItensVenda i JOIN Venda v ON v.idVenda = i.fkVenda
               JOIN MigracaoVendaOrganizacao mv ON mv.idVenda = v.idVenda
               JOIN Produto p ON p.idProduto = i.fkProduto
               WHERE COALESCE(p.Organizacao_idOrganizacao, -1) <> mv.idOrganizacao) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Venda contem produto de outra organizacao';
    END IF;
    IF EXISTS (SELECT 1 FROM ItensVenda i JOIN Produto p ON p.idProduto = i.fkProduto
               WHERE (p.precoPago IS NULL OR p.precoPago < 0)
                  OR (i.tipoItem IN ('DECANT', 'BODY_SPLASH_FRACIONADO')
                      AND (i.volumeMl IS NULL OR i.volumeMl <= 0 OR p.volume IS NULL OR p.volume <= 0
                           OR p.medida IS NULL OR p.medida NOT IN ('ML', 'L')
                           OR i.volumeMl > CASE WHEN p.medida = 'L' THEN p.volume * 1000 ELSE p.volume END))) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Custos/volumes do catalogo insuficientes para backfill seguro';
    END IF;

    START TRANSACTION;
    UPDATE Cliente c JOIN MigracaoClienteOrganizacao m ON m.idCliente = c.idCliente
    SET c.fkOrganizacao = m.idOrganizacao
    WHERE c.fkOrganizacao IS NULL;
    UPDATE Venda v JOIN MigracaoVendaOrganizacao m ON m.idVenda = v.idVenda
    SET v.fkOrganizacao = m.idOrganizacao
    WHERE v.fkOrganizacao IS NULL;
    UPDATE ItensVenda i JOIN Produto p ON p.idProduto = i.fkProduto
    SET i.custoTotalSnapshot = p.precoPago * i.quantidade
        * CASE WHEN i.tipoItem IN ('DECANT', 'BODY_SPLASH_FRACIONADO')
               THEN i.volumeMl / CASE WHEN p.medida = 'L' THEN p.volume * 1000 ELSE p.volume END
               ELSE 1 END
    WHERE i.custoTotalSnapshot IS NULL;
    COMMIT;
END//
CALL validar_migracao_dashboard()//
DROP PROCEDURE validar_migracao_dashboard//
DELIMITER ;

ALTER TABLE Cliente MODIFY fkOrganizacao INT NOT NULL;
ALTER TABLE Venda MODIFY fkOrganizacao INT NOT NULL;
ALTER TABLE ItensVenda MODIFY custoTotalSnapshot DOUBLE NOT NULL;

-- Verifique e arquive os resultados antes de remover as tabelas de mapeamento.
SELECT COUNT(*) AS clientes_sem_organizacao FROM Cliente WHERE fkOrganizacao IS NULL;
SELECT COUNT(*) AS vendas_sem_organizacao FROM Venda WHERE fkOrganizacao IS NULL;
SELECT COUNT(*) AS itens_sem_custo_snapshot FROM ItensVenda WHERE custoTotalSnapshot IS NULL;
