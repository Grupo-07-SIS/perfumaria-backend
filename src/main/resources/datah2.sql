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
INSERT INTO Categoria (nome) VALUES ('Perfume');
INSERT INTO Categoria (nome) VALUES ('Decant');
INSERT INTO Categoria (nome) VALUES ('Creme');
INSERT INTO Categoria (nome) VALUES ('Body Splash');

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
INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Sauvage', 'Dior', 350, 599.90, '2026-01-01', c.idCategoria, 1, 100, 'ML', 'MASCULINO', 12, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Perfume';

INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Bleu de Chanel', 'Chanel', 400, 699.90, '2026-01-02', c.idCategoria, 1, 100, 'ML', 'MASCULINO', 8, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Perfume';

INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Le Male', 'Jean Paul Gaultier', 300, 499.90, '2026-01-03', c.idCategoria, 1, 100, 'ML', 'MASCULINO', 10, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Perfume';

INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Sauvage', 'Dior', 180, 299.90, '2026-02-10', c.idCategoria, 1, 150, 'ML', 'MASCULINO', 18, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Body Splash';

INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Bleu de Chanel', 'Chanel', 200, 329.90, '2026-02-11', c.idCategoria, 1, 150, 'ML', 'MASCULINO', 16, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Body Splash';

INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Le Male', 'Jean Paul Gaultier', 150, 249.90, '2026-02-12', c.idCategoria, 1, 150, 'ML', 'MASCULINO', 20, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Body Splash';

-- Produtos adicionais com nomes exclusivos para ampliar a massa de demonstração.
INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Éclat de Cedro', 'Maison Aurora', 210, 379.90, '2026-09-01', c.idCategoria, 1, 100, 'ML', 'UNISSEX', 14, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Perfume';

INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Jardim de Íris', 'Ateliê Botânico', 170, 289.90, '2026-09-05', c.idCategoria, 1, 75, 'ML', 'FEMININO', 11, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Perfume';

INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Maré Cítrica', 'Costa Essências', 180, 329.90, '2026-09-10', c.idCategoria, 1, 100, 'ML', 'UNISSEX', 13, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Perfume';

INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Chá Branco', 'Nuvem Natural', 35, 89.90, '2026-09-12', c.idCategoria, 1, 200, 'ML', 'UNISSEX', 22, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Body Splash';

INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Algodão e Baunilha', 'Jardim Suave', 50, 109.90, '2026-09-18', c.idCategoria, 1, 180, 'ML', 'FEMININO', 18, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Body Splash';

INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Ombra de Mirra', 'Atelier Notturno', 520, 329.90, '2026-09-20', c.idCategoria, 1, 100, 'ML', 'UNISSEX', 3, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Perfume';

INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Brisa de Alecrim', 'Verde Horizonte', 90, 279.90, '2026-09-21', c.idCategoria, 1, 100, 'ML', 'UNISSEX', 16, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Perfume';

INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao)
SELECT 'Creme de Cacau Branco', 'Doce Botica', 18, 79.90, '2026-09-22', c.idCategoria, 1, 200, 'G', 'UNISSEX', 25, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Creme';

INSERT INTO DecantsPreco (Produto_idProduto, status, preco2ml, preco3ml, preco5ml, preco10ml)
SELECT p.idProduto, 1, 49.90, 69.90, 89.90, 119.90
FROM Produto p
JOIN Categoria c ON c.idCategoria = p.fkCategoria
WHERE p.nome = 'Sauvage' AND c.nome = 'Perfume';

INSERT INTO DecantsPreco (Produto_idProduto, status, preco2ml, preco3ml, preco5ml, preco10ml)
SELECT p.idProduto, 1, 59.90, 79.90, 109.90, 149.90
FROM Produto p
JOIN Categoria c ON c.idCategoria = p.fkCategoria
WHERE p.nome = 'Bleu de Chanel' AND c.nome = 'Perfume';

INSERT INTO DecantsPreco (Produto_idProduto, status, preco2ml, preco3ml, preco5ml, preco10ml)
SELECT p.idProduto, 1, 39.90, 59.90, 79.90, 99.90
FROM Produto p
JOIN Categoria c ON c.idCategoria = p.fkCategoria
WHERE p.nome = 'Le Male' AND c.nome = 'Perfume';

INSERT INTO BodySplashPreco (Produto_idProduto, status, preco10ml, preco15ml, preco20ml, preco25ml, preco30ml)
SELECT p.idProduto, 1, 69.90, 89.90, 119.90, 149.90, 179.90
FROM Produto p
JOIN Categoria c ON c.idCategoria = p.fkCategoria
WHERE p.nome = 'Sauvage' AND c.nome = 'Body Splash';

INSERT INTO BodySplashPreco (Produto_idProduto, status, preco10ml, preco15ml, preco20ml, preco25ml, preco30ml)
SELECT p.idProduto, 1, 79.90, 99.90, 129.90, 159.90, 189.90
FROM Produto p
JOIN Categoria c ON c.idCategoria = p.fkCategoria
WHERE p.nome = 'Bleu de Chanel' AND c.nome = 'Body Splash';

INSERT INTO BodySplashPreco (Produto_idProduto, status, preco10ml, preco15ml, preco20ml, preco25ml, preco30ml)
SELECT p.idProduto, 1, 49.90, 69.90, 89.90, 109.90, 139.90
FROM Produto p
JOIN Categoria c ON c.idCategoria = p.fkCategoria
WHERE p.nome = 'Le Male' AND c.nome = 'Body Splash';
