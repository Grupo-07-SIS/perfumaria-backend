-- =============================================
-- Dados iniciais para testes (H2)
-- =============================================

-- Tipos de usuario
INSERT INTO TipoUsuario (idTipoUsuario, funcao) VALUES (1, 'Admin');
INSERT INTO TipoUsuario (idTipoUsuario, funcao) VALUES (2, 'Funcionario');
-- H2 nao avanca a identidade ao receber um ID explicito, ao contrario do MySQL.
ALTER TABLE TipoUsuario ALTER COLUMN idTipoUsuario RESTART WITH 3;

-- Organizacoes
INSERT INTO Organizacao (nome, limite) VALUES ('Perfumaria Central', 10);

-- Usuario admin para testes (senha: admin123 -> BCrypt hash)
INSERT INTO Usuario (idUsuario, nome, email, senha, fkTipoUsuario, status, fkOrganizacao)
SELECT RANDOM_UUID(), 'Administrador', 'admin@perfumaria.com',
       '$2a$10$5BTghTYS9QyGhxWr8A3EMeiWnK0W.izDv0hHPPO8aOmfgX2BmG50O',
       tu.idTipoUsuario, 1, o.idOrganizacao
FROM TipoUsuario tu
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE tu.funcao = 'Admin';

-- Funcionarios de teste (senha: admin123 -> BCrypt hash)
UPDATE Organizacao SET fkDono = (
    SELECT idUsuario FROM Usuario WHERE email = 'admin@perfumaria.com'
)
WHERE idOrganizacao = (SELECT fkOrganizacao FROM Usuario WHERE email = 'admin@perfumaria.com');

INSERT INTO Usuario (idUsuario, nome, email, senha, fkTipoUsuario, status, fkOrganizacao)
SELECT RANDOM_UUID(), 'Carlos Souza', 'carlos@perfumaria.com',
       '$2a$10$5BTghTYS9QyGhxWr8A3EMeiWnK0W.izDv0hHPPO8aOmfgX2BmG50O',
       tu.idTipoUsuario, 1, o.idOrganizacao
FROM TipoUsuario tu
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE tu.funcao = 'Funcionario';

INSERT INTO Usuario (idUsuario, nome, email, senha, fkTipoUsuario, status, fkOrganizacao)
SELECT RANDOM_UUID(), 'Beatriz Lima', 'beatriz@perfumaria.com',
       '$2a$10$5BTghTYS9QyGhxWr8A3EMeiWnK0W.izDv0hHPPO8aOmfgX2BmG50O',
       tu.idTipoUsuario, 1, o.idOrganizacao
FROM TipoUsuario tu
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE tu.funcao = 'Funcionario';

-- Funcionario de teste solicitado (senha: 123123 -> BCrypt hash)
INSERT INTO Usuario (idUsuario, nome, email, senha, fkTipoUsuario, status, fkOrganizacao)
SELECT RANDOM_UUID(), 'Funcionario Teste', 'teste@teste.com',
       '$2a$10$GWwqaEBYk/ee.dW3.c/pJetI7fvhdvqAREpqgNqle619McWRrjDfy',
       tu.idTipoUsuario, 1, o.idOrganizacao
FROM TipoUsuario tu
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE tu.funcao = 'Funcionario';

-- Categorias
INSERT INTO Categoria (nome) VALUES ('Amadeirados');
INSERT INTO Categoria (nome) VALUES ('Ambarados');
INSERT INTO Categoria (nome) VALUES ('Cítricos');
INSERT INTO Categoria (nome) VALUES ('Florais');

INSERT INTO TipoProduto (idTipoProduto, codigo, descricao) VALUES (1, 'PERFUME', 'Perfume');
INSERT INTO TipoProduto (idTipoProduto, codigo, descricao) VALUES (2, 'BODY_SPLASH', 'Body Splash');
INSERT INTO TipoProduto (idTipoProduto, codigo, descricao) VALUES (3, 'OUTRO', 'Outro');
ALTER TABLE TipoProduto ALTER COLUMN idTipoProduto RESTART WITH 4;

-- Clientes
INSERT INTO Cliente (nome, dataCadastro, telefone, email, status, fkOrganizacao)
SELECT 'Maria Silva', '2026-01-15', '11999998888', 'maria@email.com', 1, idOrganizacao
FROM Organizacao WHERE nome = 'Perfumaria Central';
INSERT INTO Cliente (nome, dataCadastro, telefone, email, status, fkOrganizacao)
SELECT 'Joao Santos', '2026-02-20', '11988887777', 'joao@email.com', 1, idOrganizacao
FROM Organizacao WHERE nome = 'Perfumaria Central';
INSERT INTO Cliente (nome, dataCadastro, telefone, email, status, fkOrganizacao)
SELECT 'Ana Oliveira', '2026-03-10', '11977776666', 'ana@email.com', 1, idOrganizacao
FROM Organizacao WHERE nome = 'Perfumaria Central';

-- Fornecedores
INSERT INTO Fornecedor (fkOrganizacao, nome, cnpj, email)
SELECT idOrganizacao, 'Natura', '12345678000195', 'contato@natura.com'
FROM Organizacao
WHERE nome = 'Perfumaria Central';

-- Enderecos de clientes e fornecedores
INSERT INTO Endereco (logradouro, cep, numero, complemento, bairro, fkCliente, cidade, uf)
SELECT 'Rua das Flores', '01234-567', '123', 'Apto 42', 'Centro', c.idCliente, 'Sao Paulo', 'SP'
FROM Cliente c
WHERE c.telefone = '11999998888';

INSERT INTO Endereco (logradouro, cep, numero, complemento, bairro, fkCliente, cidade, uf)
SELECT 'Rua Augusta', '01305-000', '500', NULL, 'Consolacao', c.idCliente, 'Sao Paulo', 'SP'
FROM Cliente c
WHERE c.telefone = '11988887777';

INSERT INTO Endereco (logradouro, cep, numero, complemento, bairro, fkCliente, cidade, uf)
SELECT 'Rua Oscar Freire', '01426-001', '200', 'Casa', 'Jardins', c.idCliente, 'Sao Paulo', 'SP'
FROM Cliente c
WHERE c.telefone = '11977776666';

INSERT INTO Endereco (logradouro, cep, numero, complemento, bairro, fkFornecedor, cidade, uf)
SELECT 'Av. Paulista', '01310-100', '1000', 'Sala 5', 'Bela Vista', f.idFornecedor, 'Sao Paulo', 'SP'
FROM Fornecedor f
WHERE f.email = 'contato@natura.com';

-- Produtos para vendas
INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, fkTipoProduto, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Sauvage', 'Dior', 350, 599.90, '2026-01-01', c.idCategoria, 1, 1, 100, 'ML', 'MASCULINO', 12, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Amadeirados';

INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, fkTipoProduto, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Bleu de Chanel', 'Chanel', 400, 699.90, '2026-01-02', c.idCategoria, 1, 1, 100, 'ML', 'MASCULINO', 8, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Amadeirados';

INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, fkTipoProduto, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Le Male', 'Jean Paul Gaultier', 300, 499.90, '2026-01-03', c.idCategoria, 1, 1, 100, 'ML', 'MASCULINO', 10, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Amadeirados';

INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, fkTipoProduto, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Lavanda & Ylang', 'Essências do Vale', 45, 99.90, '2026-02-10', c.idCategoria, 2, 1, 150, 'ML', 'UNISSEX', 18, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Florais';

INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, fkTipoProduto, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Rosa & Baunilha', 'Jardim Suave', 50, 109.90, '2026-02-11', c.idCategoria, 2, 1, 150, 'ML', 'FEMININO', 16, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Florais';

INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, fkTipoProduto, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Flor de Laranjeira', 'Costa Essências', 35, 89.90, '2026-02-12', c.idCategoria, 2, 1, 150, 'ML', 'UNISSEX', 20, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Cítricos';

-- Produtos adicionais com nomes exclusivos para ampliar a massa de demonstração.
INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, fkTipoProduto, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Éclat de Cedro', 'Maison Aurora', 210, 379.90, '2026-09-01', c.idCategoria, 1, 1, 100, 'ML', 'UNISSEX', 14, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Amadeirados';

INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, fkTipoProduto, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Jardim de Íris', 'Ateliê Botânico', 170, 289.90, '2026-09-05', c.idCategoria, 1, 1, 75, 'ML', 'FEMININO', 11, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Florais';

INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, fkTipoProduto, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Maré Cítrica', 'Costa Essências', 180, 329.90, '2026-09-10', c.idCategoria, 1, 1, 100, 'ML', 'UNISSEX', 13, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Cítricos';

INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, fkTipoProduto, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Chá Branco', 'Nuvem Natural', 35, 89.90, '2026-09-12', c.idCategoria, 2, 1, 200, 'ML', 'UNISSEX', 22, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Cítricos';

INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, fkTipoProduto, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Algodão e Baunilha', 'Jardim Suave', 50, 109.90, '2026-09-18', c.idCategoria, 2, 1, 180, 'ML', 'FEMININO', 18, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Ambarados';

INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, fkTipoProduto, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Ombra de Mirra', 'Atelier Notturno', 520, 329.90, '2026-09-20', c.idCategoria, 1, 1, 100, 'ML', 'UNISSEX', 3, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Ambarados';

INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, fkTipoProduto, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Brisa de Alecrim', 'Verde Horizonte', 90, 279.90, '2026-09-21', c.idCategoria, 1, 1, 100, 'ML', 'UNISSEX', 16, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Cítricos';

INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, fkTipoProduto, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Creme de Cacau Branco', 'Doce Botica', 18, 79.90, '2026-09-22', c.idCategoria, 3, 1, 200, 'G', 'UNISSEX', 25, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Ambarados';

INSERT INTO DecantsPreco (Produto_idProduto, status, preco2ml, preco3ml, preco5ml, preco10ml)
SELECT p.idProduto, 1, 49.90, 69.90, 89.90, 119.90
FROM Produto p
JOIN TipoProduto t ON t.idTipoProduto = p.fkTipoProduto
WHERE p.nome = 'Sauvage' AND t.codigo = 'PERFUME';

INSERT INTO DecantsPreco (Produto_idProduto, status, preco2ml, preco3ml, preco5ml, preco10ml)
SELECT p.idProduto, 1, 59.90, 79.90, 109.90, 149.90
FROM Produto p
JOIN TipoProduto t ON t.idTipoProduto = p.fkTipoProduto
WHERE p.nome = 'Bleu de Chanel' AND t.codigo = 'PERFUME';

INSERT INTO DecantsPreco (Produto_idProduto, status, preco2ml, preco3ml, preco5ml, preco10ml)
SELECT p.idProduto, 1, 39.90, 59.90, 79.90, 99.90
FROM Produto p
JOIN TipoProduto t ON t.idTipoProduto = p.fkTipoProduto
WHERE p.nome = 'Le Male' AND t.codigo = 'PERFUME';

INSERT INTO BodySplashPreco (Produto_idProduto, status, preco10ml, preco15ml, preco20ml, preco25ml, preco30ml)
SELECT p.idProduto, 1, 69.90, 89.90, 119.90, 149.90, 179.90
FROM Produto p
JOIN TipoProduto t ON t.idTipoProduto = p.fkTipoProduto
WHERE p.nome = 'Lavanda & Ylang' AND t.codigo = 'BODY_SPLASH';

INSERT INTO BodySplashPreco (Produto_idProduto, status, preco10ml, preco15ml, preco20ml, preco25ml, preco30ml)
SELECT p.idProduto, 1, 79.90, 99.90, 129.90, 159.90, 189.90
FROM Produto p
JOIN TipoProduto t ON t.idTipoProduto = p.fkTipoProduto
WHERE p.nome = 'Rosa & Baunilha' AND t.codigo = 'BODY_SPLASH';

INSERT INTO BodySplashPreco (Produto_idProduto, status, preco10ml, preco15ml, preco20ml, preco25ml, preco30ml)
SELECT p.idProduto, 1, 49.90, 69.90, 89.90, 109.90, 139.90
FROM Produto p
JOIN TipoProduto t ON t.idTipoProduto = p.fkTipoProduto
WHERE p.nome = 'Flor de Laranjeira' AND t.codigo = 'BODY_SPLASH';

-- Apenas em dev: a variavel de sessao e definida em application-dev.properties.
-- Uma venda por dia nas ultimas seis semanas, incluindo o dia atual.
CREATE LOCAL TEMPORARY TABLE VendasDemo AS
SELECT c.idCliente, c.fkOrganizacao, p.idProduto, p.nome, p.precoVenda, p.precoPago,
       DATEADD('HOUR', 9 + MOD(d.x, 10), CAST(DATEADD('DAY', -d.x, CURRENT_DATE) AS TIMESTAMP)) AS dataHora,
       CASE WHEN MOD(d.x, 7) = 5 THEN 'PENDENTE'
            WHEN MOD(d.x, 7) = 6 THEN 'CANCELADA'
            ELSE 'FINALIZADA' END AS status,
       CASE WHEN MOD(d.x, 3) = 0 THEN 'PRESENCIAL' ELSE 'ONLINE' END AS tipoVenda,
       CASE MOD(d.x, 3) WHEN 1 THEN 'WHATSAPP' WHEN 2 THEN 'SITE' ELSE NULL END AS canal,
       CASE WHEN MOD(d.x, 5) = 0 THEN 10.0 ELSE 0.0 END AS desconto,
       CASE MOD(d.x, 3) WHEN 0 THEN 'PIX' WHEN 1 THEN 'DINHEIRO' ELSE 'CARTAO_CREDITO' END AS pagamento
FROM SYSTEM_RANGE(0, 41) d
JOIN (
    SELECT idCliente, fkOrganizacao, ROW_NUMBER() OVER (ORDER BY idCliente) AS rn
    FROM Cliente
    WHERE email IN ('maria@email.com', 'joao@email.com', 'ana@email.com')
) c ON c.rn = 1 + MOD(d.x, 3)
JOIN (
    SELECT p.idProduto, p.nome, p.precoVenda, p.precoPago,
           ROW_NUMBER() OVER (ORDER BY p.idProduto) AS rn
    FROM Produto p
    JOIN Organizacao o ON o.idOrganizacao = p.Organizacao_idOrganizacao
    WHERE p.nome IN ('Sauvage', 'Bleu de Chanel', 'Le Male',
                     'Lavanda & Ylang', 'Rosa & Baunilha', 'Flor de Laranjeira')
      AND o.nome = 'Perfumaria Central'
) p ON p.rn = 1 + MOD(d.x, 6)
WHERE @perfumaria_vendas_dev = TRUE;

INSERT INTO Venda (fkCliente, dataHoraVenda, valorTotal, subtotal, tipoVenda, canalVendaOnline,
                   desconto, tipoDesconto, tipo, valorFrete, status, estoqueReservado, fkOrganizacao)
SELECT idCliente, dataHora, precoVenda, precoVenda, tipoVenda, canal,
       desconto, 'PERCENTUAL', pagamento, CASE WHEN tipoVenda = 'ONLINE' THEN 15.0 ELSE 0.0 END,
       status, status <> 'CANCELADA', fkOrganizacao
FROM VendasDemo
ORDER BY dataHora;

INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal,
                       custoTotalSnapshot, tipoItem, volumeMl, valorUnitario, nomeItem)
SELECT d.idProduto, d.idCliente, v.idVenda, 1, d.precoVenda,
       d.precoPago, 'PRODUTO', NULL, d.precoVenda, d.nome
FROM VendasDemo d
JOIN Venda v ON v.fkCliente = d.idCliente
            AND v.fkOrganizacao = d.fkOrganizacao
            AND v.dataHoraVenda = d.dataHora;

UPDATE Produto p
SET estoqueAtual = estoqueAtual - (
    SELECT COUNT(*) FROM VendasDemo d
    WHERE d.idProduto = p.idProduto AND d.status <> 'CANCELADA'
)
WHERE p.idProduto IN (SELECT idProduto FROM VendasDemo);

DROP TABLE VendasDemo;
