-- =============================================
-- Schema SQL - Sistema de Perfumaria (MySQL 8)
-- O H2 nao e utilizado por este schema.
-- Somente banco novo/vazio. Nao e migracao nem script reexecutavel.
-- Para banco existente, consultar docs/persistencia.md e docs/sql/railway-reconcile.sql.
-- =============================================


CREATE TABLE IF NOT EXISTS TipoUsuario (
    idTipoUsuario BIGINT       NOT NULL AUTO_INCREMENT,
    funcao        VARCHAR(45)  NOT NULL,
    PRIMARY KEY (idTipoUsuario),
    CONSTRAINT uq_tipousuario_funcao UNIQUE (funcao)
);

CREATE TABLE IF NOT EXISTS Organizacao (
    idOrganizacao   BIGINT      NOT NULL AUTO_INCREMENT,
    nome            VARCHAR(45) NOT NULL,
    limite          INT         NULL,
    fkDono          BINARY(16)  NULL,
    PRIMARY KEY (idOrganizacao),
    CONSTRAINT uq_organizacao_nome UNIQUE (nome)
);

CREATE TABLE IF NOT EXISTS Categoria (
    idCategoria BIGINT      NOT NULL AUTO_INCREMENT,
    nome        VARCHAR(45) NOT NULL,
    PRIMARY KEY (idCategoria),
    CONSTRAINT uq_categoria_nome UNIQUE (nome)
);
CREATE TABLE IF NOT EXISTS TipoProduto (
    idTipoProduto BIGINT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(30) NOT NULL,
    descricao VARCHAR(45) NOT NULL,
    PRIMARY KEY (idTipoProduto),
    CONSTRAINT uq_tipo_produto_codigo UNIQUE (codigo)
);

CREATE TABLE IF NOT EXISTS Cliente (
    idCliente    BIGINT      NOT NULL AUTO_INCREMENT,
    nome         VARCHAR(45) NOT NULL,
    cpf          VARCHAR(11) NULL,
    dataCadastro DATE        NOT NULL,
    telefone     VARCHAR(11) NULL,
    email        VARCHAR(100) NOT NULL,
    status       INT         NOT NULL DEFAULT 1,
    fkOrganizacao BIGINT     NOT NULL,
    PRIMARY KEY (idCliente),
    CONSTRAINT uq_cliente_telefone UNIQUE (telefone),
    CONSTRAINT uq_cliente_email UNIQUE (email),
    CONSTRAINT fk_cliente_organizacao FOREIGN KEY (fkOrganizacao) REFERENCES Organizacao (idOrganizacao)
);

CREATE TABLE IF NOT EXISTS Usuario (
    idUsuario           BINARY(16)  NOT NULL,
    nome                VARCHAR(45) NOT NULL,
    email               VARCHAR(45) NOT NULL,
    senha               VARCHAR(60) NOT NULL,
    fkTipoUsuario       BIGINT      NOT NULL,
    status              INT         NOT NULL DEFAULT 1,
    fkOrganizacao       BIGINT      NOT NULL,
    versaoAutenticacao  INT         NOT NULL DEFAULT 0,
    PRIMARY KEY (idUsuario),
    CONSTRAINT uq_usuario_email UNIQUE (email),
    CONSTRAINT fk_usuario_tipo_usuario
        FOREIGN KEY (fkTipoUsuario)
        REFERENCES TipoUsuario (idTipoUsuario),
    CONSTRAINT fk_usuario_organizacao
        FOREIGN KEY (fkOrganizacao)
        REFERENCES Organizacao (idOrganizacao)
);

CREATE TABLE IF NOT EXISTS PerguntaSegurancaUsuario (
    idPerguntaSeguranca BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    fkUsuario BINARY(16) NOT NULL,
    ordem SMALLINT NOT NULL CHECK (ordem BETWEEN 1 AND 3),
    pergunta VARCHAR(255) NOT NULL,
    respostaHash VARCHAR(255) NOT NULL,
    criadoEm TIMESTAMP NOT NULL,
    atualizadoEm TIMESTAMP NOT NULL,
    CONSTRAINT uq_pergunta_usuario_ordem UNIQUE (fkUsuario, ordem),
    CONSTRAINT fk_pergunta_usuario FOREIGN KEY (fkUsuario) REFERENCES Usuario(idUsuario) ON DELETE CASCADE
);
CREATE INDEX ix_pergunta_usuario ON PerguntaSegurancaUsuario(fkUsuario);

CREATE TABLE IF NOT EXISTS RecuperacaoSenha (
    idRecuperacao BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    fkUsuario BINARY(16) NOT NULL,
    tokenDesafioHash CHAR(64) NOT NULL UNIQUE,
    tokenRedefinicaoHash CHAR(64) UNIQUE,
    fase VARCHAR(24) NOT NULL CHECK (fase IN ('PERGUNTAS','REDEFINICAO','CONSUMIDA','REVOGADA')),
    tentativas SMALLINT NOT NULL DEFAULT 0,
    criadoEm TIMESTAMP NOT NULL,
    expiraEm TIMESTAMP NOT NULL,
    consumidoEm TIMESTAMP,
    CONSTRAINT fk_recuperacao_usuario FOREIGN KEY (fkUsuario) REFERENCES Usuario(idUsuario) ON DELETE CASCADE
);
CREATE INDEX ix_recuperacao_usuario_fase ON RecuperacaoSenha(fkUsuario, fase);
CREATE INDEX ix_recuperacao_expira ON RecuperacaoSenha(expiraEm);

CREATE TABLE IF NOT EXISTS LimiteRecuperacaoSenha (
    chaveHash CHAR(64) NOT NULL,
    escopo VARCHAR(32) NOT NULL,
    inicioJanela DATETIME(6) NOT NULL,
    expiraEm DATETIME(6) NOT NULL,
    contador INT NOT NULL DEFAULT 0 CHECK (contador >= 0),
    bloqueadoAte DATETIME(6),
    PRIMARY KEY (chaveHash, escopo)
);
CREATE INDEX ix_limite_expira ON LimiteRecuperacaoSenha(expiraEm);
-- Mutex compartilhado entre instâncias; não contém segredo ou dado pessoal.
INSERT INTO LimiteRecuperacaoSenha (chaveHash, escopo, inicioJanela, expiraEm, contador)
SELECT REPEAT('0', 64), 'MUTEX', TIMESTAMP '2000-01-01 00:00:00', TIMESTAMP '9999-01-01 00:00:00', 0
WHERE NOT EXISTS (SELECT 1 FROM LimiteRecuperacaoSenha WHERE escopo = 'MUTEX');
ALTER TABLE Organizacao ADD CONSTRAINT fk_organizacao_dono
    FOREIGN KEY (fkDono) REFERENCES Usuario (idUsuario) ON DELETE RESTRICT;

CREATE TABLE IF NOT EXISTS CodigoRecuperacao (
    idCodigoRecuperacao BIGINT NOT NULL AUTO_INCREMENT,
    codigo           INT      NOT NULL,
    fkUsuario        BINARY(16) NOT NULL,
    status           INT      NOT NULL DEFAULT 1,
    PRIMARY KEY (idCodigoRecuperacao),
    CONSTRAINT uq_codigo_recuperacao UNIQUE (codigo),
    CONSTRAINT fk_codigo_usuario
        FOREIGN KEY (fkUsuario)
        REFERENCES Usuario (idUsuario)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Fornecedor (
    idFornecedor  BIGINT      NOT NULL AUTO_INCREMENT,
    fkOrganizacao BIGINT      NOT NULL,
    nome          VARCHAR(45) NOT NULL,
    cnpj          VARCHAR(14) NOT NULL,
    numero        VARCHAR(45) NULL,
    email         VARCHAR(45) NULL,
    PRIMARY KEY (idFornecedor),
    CONSTRAINT uq_fornecedor_cnpj UNIQUE (cnpj),
    CONSTRAINT uq_fornecedor_email UNIQUE (email),
    CONSTRAINT uq_fornecedor_telefone UNIQUE (numero),
    CONSTRAINT fk_fornecedor_organizacao
        FOREIGN KEY (fkOrganizacao)
        REFERENCES Organizacao (idOrganizacao)
);

CREATE TABLE IF NOT EXISTS Produto (
    idProduto                 BIGINT      NOT NULL AUTO_INCREMENT,
    nome                      VARCHAR(45) NOT NULL,
    marca                     VARCHAR(45) NULL,
    precoPago                 DOUBLE      NULL,
    precoVenda                DOUBLE      NOT NULL,
    dataCadastro              DATE        NOT NULL,
    fkCategoria               BIGINT      NOT NULL,
    fkTipoProduto             BIGINT      NOT NULL DEFAULT 1,
    status                    INT         NOT NULL DEFAULT 1,
    volume                    DOUBLE      NULL,
    medida                    VARCHAR(45) NULL,
    genero                    VARCHAR(45) NULL,
    estoqueAtual              INT         NOT NULL DEFAULT 0,
    Organizacao_idOrganizacao BIGINT      NOT NULL,
    PRIMARY KEY (idProduto),
    CONSTRAINT fk_produto_categoria
        FOREIGN KEY (fkCategoria)
        REFERENCES Categoria (idCategoria),
    CONSTRAINT fk_produto_tipo
        FOREIGN KEY (fkTipoProduto)
        REFERENCES TipoProduto (idTipoProduto),
    CONSTRAINT fk_produto_organizacao
        FOREIGN KEY (Organizacao_idOrganizacao)
        REFERENCES Organizacao (idOrganizacao)
);

CREATE TABLE IF NOT EXISTS DecantsPreco (
    idDecantsPreco    BIGINT         NOT NULL AUTO_INCREMENT,
    status            INT            NOT NULL DEFAULT 1,
    Produto_idProduto BIGINT         NOT NULL,
    preco2ml          DECIMAL(10,2)  NULL,
    preco3ml          DECIMAL(10,2)  NULL,
    preco5ml          DECIMAL(10,2)  NULL,
    preco10ml         DECIMAL(10,2)  NULL,
    PRIMARY KEY (idDecantsPreco),
    CONSTRAINT uq_decants_produto UNIQUE (Produto_idProduto),
    CONSTRAINT fk_decants_produto
        FOREIGN KEY (Produto_idProduto)
        REFERENCES Produto (idProduto)
);

CREATE TABLE IF NOT EXISTS BodySplashPreco (
    idBodySplashPreco BIGINT         NOT NULL AUTO_INCREMENT,
    status            INT            NOT NULL DEFAULT 1,
    Produto_idProduto BIGINT         NOT NULL,
    preco10ml         DECIMAL(10,2)  NULL,
    preco15ml         DECIMAL(10,2)  NULL,
    preco20ml         DECIMAL(10,2)  NULL,
    preco25ml         DECIMAL(10,2)  NULL,
    preco30ml         DECIMAL(10,2)  NULL,
    PRIMARY KEY (idBodySplashPreco),
    CONSTRAINT uq_bodysplash_produto UNIQUE (Produto_idProduto),
    CONSTRAINT fk_bodysplash_produto
        FOREIGN KEY (Produto_idProduto)
        REFERENCES Produto (idProduto)
);

CREATE TABLE IF NOT EXISTS Venda (
    idVenda          BIGINT      NOT NULL AUTO_INCREMENT,
    fkCliente        BIGINT      NOT NULL,
    dataHoraVenda    TIMESTAMP   NOT NULL,
    valorTotal       DOUBLE      NOT NULL DEFAULT 0,
    subtotal         DOUBLE      NULL     DEFAULT 0,
    tipoVenda        VARCHAR(15) NOT NULL,
    canalVendaOnline VARCHAR(15) NULL,
    desconto         DOUBLE      NULL     DEFAULT 0,
    tipoDesconto     VARCHAR(15) NULL,
    tipo              VARCHAR(45) NULL,
    dataEnvio        TIMESTAMP   NULL,
    valorFrete       DOUBLE      NULL     DEFAULT 0,
    codigoRastreio   VARCHAR(100) NULL,
    status            VARCHAR(15) NOT NULL DEFAULT 'PENDENTE',
    estoqueReservado  BOOLEAN     NOT NULL DEFAULT FALSE,
    fkOrganizacao     BIGINT      NOT NULL,
    PRIMARY KEY (idVenda),
    CONSTRAINT chk_venda_tipo CHECK (tipoVenda IN ('PRESENCIAL', 'ONLINE')),
    CONSTRAINT chk_venda_canal CHECK (canalVendaOnline IS NULL OR canalVendaOnline IN ('WHATSAPP', 'SITE')),
    CONSTRAINT chk_venda_tipo_desconto CHECK (tipoDesconto IS NULL OR tipoDesconto IN ('VALOR', 'PERCENTUAL')),
    CONSTRAINT chk_venda_status CHECK (status IN ('PENDENTE', 'FINALIZADA', 'CANCELADA')),
    CONSTRAINT chk_venda_tipo_canal CHECK (
        (tipoVenda = 'ONLINE' AND canalVendaOnline IS NOT NULL)
        OR (tipoVenda = 'PRESENCIAL' AND canalVendaOnline IS NULL)
    ),
    CONSTRAINT fk_venda_cliente
        FOREIGN KEY (fkCliente)
        REFERENCES Cliente (idCliente),
    CONSTRAINT fk_venda_organizacao
        FOREIGN KEY (fkOrganizacao)
        REFERENCES Organizacao (idOrganizacao)
);

CREATE TABLE IF NOT EXISTS ItensVenda (
    idItensVenda BIGINT NOT NULL AUTO_INCREMENT,
    fkProduto    BIGINT NOT NULL,
    fkCliente    BIGINT NOT NULL,
    fkVenda      BIGINT NOT NULL,
    quantidade   INT    NOT NULL DEFAULT 1,
    precoTotal   DOUBLE NOT NULL,
    custoTotalSnapshot DOUBLE NOT NULL,
    tipoItem     VARCHAR(30) NULL,
    volumeMl     INT NULL,
    valorUnitario DOUBLE NULL,
    nomeItem     VARCHAR(200) NULL,
    PRIMARY KEY (idItensVenda),
    CONSTRAINT fk_itens_produto
        FOREIGN KEY (fkProduto)
        REFERENCES Produto (idProduto),
    CONSTRAINT fk_itens_cliente
        FOREIGN KEY (fkCliente)
        REFERENCES Cliente (idCliente),
    CONSTRAINT fk_itens_venda
        FOREIGN KEY (fkVenda)
        REFERENCES Venda (idVenda)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Endereco (
    idEndereco           BIGINT      NOT NULL AUTO_INCREMENT,
    logradouro          VARCHAR(45) NULL,
    cep                 VARCHAR(45) NULL,
    numero              VARCHAR(45) NULL,
    complemento         VARCHAR(45) NULL,
    bairro              VARCHAR(45) NULL,
    fkFornecedor        BIGINT      NULL,
    fkCliente           BIGINT      NULL,
    cidade              VARCHAR(45) NULL,
    uf                  VARCHAR(45) NULL,
    PRIMARY KEY (idEndereco),
    CONSTRAINT chk_endereco_uf CHECK (uf IN (
        'AC','AL','AP','AM','BA','CE','DF','ES','GO','MA',
        'MT','MS','MG','PA','PB','PR','PE','PI','RJ','RN',
        'RS','RO','RR','SC','SP','SE','TO'
    )),
    CONSTRAINT uq_endereco_fornecedor UNIQUE (fkFornecedor),
    CONSTRAINT uq_endereco_cliente UNIQUE (fkCliente),
    CONSTRAINT fk_endereco_fornecedor
        FOREIGN KEY (fkFornecedor)
        REFERENCES Fornecedor (idFornecedor)
        ON DELETE SET NULL,
    CONSTRAINT fk_endereco_cliente
        FOREIGN KEY (fkCliente)
        REFERENCES Cliente (idCliente)
        ON DELETE SET NULL
);
