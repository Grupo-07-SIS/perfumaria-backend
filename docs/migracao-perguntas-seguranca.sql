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