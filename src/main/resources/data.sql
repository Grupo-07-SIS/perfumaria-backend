-- =============================================
-- Dados iniciais para testes
-- =============================================

-- Tipos de usuario
INSERT INTO TipoUsuario (funcao) VALUES ('Admin');
INSERT INTO TipoUsuario (funcao) VALUES ('Funcionario');

-- Organizacoes
INSERT INTO Organizacao (nome, limite) VALUES ('Perfumaria Central', 100);

-- Usuario admin para testes (senha: admin123 -> BCrypt hash)
INSERT INTO Usuario (idUsuario, nome, email, senha, fkTipoUsuario, status, fkOrganizacao)
SELECT RANDOM_UUID(), 'Administrador', 'admin@perfumaria.com',
       '$2a$10$5BTghTYS9QyGhxWr8A3EMeiWnK0W.izDv0hHPPO8aOmfgX2BmG50O',
       tu.idTipoUsuario, 1, o.idOrganizacao
FROM TipoUsuario tu
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE tu.funcao = 'Admin';

-- Categorias
INSERT INTO Categoria (nome) VALUES ('Perfume');
INSERT INTO Categoria (nome) VALUES ('Decant');
INSERT INTO Categoria (nome) VALUES ('Creme');
INSERT INTO Categoria (nome) VALUES ('Body Splash');

-- Clientes
INSERT INTO Cliente (nome, dataCadastro, telefone, email, status) VALUES ('Maria Silva', '2026-01-15', '11999998888', 'maria@email.com', 1);
INSERT INTO Cliente (nome, dataCadastro, telefone, email, status) VALUES ('Joao Santos', '2026-02-20', '11988887777', 'joao@email.com', 1);
INSERT INTO Cliente (nome, dataCadastro, telefone, email, status) VALUES ('Ana Oliveira', '2026-03-10', '11977776666', 'ana@email.com', 1);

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

INSERT INTO DecantsPreco (Produto_idProduto, preco2ml, preco3ml, preco5ml, preco10ml)
SELECT p.idProduto, 49.90, 69.90, 89.90, 119.90
FROM Produto p
JOIN Categoria c ON c.idCategoria = p.fkCategoria
WHERE p.nome = 'Sauvage' AND c.nome = 'Perfume';

INSERT INTO DecantsPreco (Produto_idProduto, preco2ml, preco3ml, preco5ml, preco10ml)
SELECT p.idProduto, 59.90, 79.90, 109.90, 149.90
FROM Produto p
JOIN Categoria c ON c.idCategoria = p.fkCategoria
WHERE p.nome = 'Bleu de Chanel' AND c.nome = 'Perfume';

INSERT INTO DecantsPreco (Produto_idProduto, preco2ml, preco3ml, preco5ml, preco10ml)
SELECT p.idProduto, 39.90, 59.90, 79.90, 99.90
FROM Produto p
JOIN Categoria c ON c.idCategoria = p.fkCategoria
WHERE p.nome = 'Le Male' AND c.nome = 'Perfume';

INSERT INTO BodySplashPreco (Produto_idProduto, preco10ml, preco15ml, preco20ml, preco25ml, preco30ml)
SELECT p.idProduto, 69.90, 89.90, 119.90, 149.90, 179.90
FROM Produto p
JOIN Categoria c ON c.idCategoria = p.fkCategoria
WHERE p.nome = 'Sauvage' AND c.nome = 'Body Splash';

INSERT INTO BodySplashPreco (Produto_idProduto, preco10ml, preco15ml, preco20ml, preco25ml, preco30ml)
SELECT p.idProduto, 79.90, 99.90, 129.90, 159.90, 189.90
FROM Produto p
JOIN Categoria c ON c.idCategoria = p.fkCategoria
WHERE p.nome = 'Bleu de Chanel' AND c.nome = 'Body Splash';

INSERT INTO BodySplashPreco (Produto_idProduto, preco10ml, preco15ml, preco20ml, preco25ml, preco30ml)
SELECT p.idProduto, 49.90, 69.90, 89.90, 109.90, 139.90
FROM Produto p
JOIN Categoria c ON c.idCategoria = p.fkCategoria
WHERE p.nome = 'Le Male' AND c.nome = 'Body Splash';

-- Vendas (para testar totalPedidos)
INSERT INTO Venda (fkCliente, dataVenda, dataEnvio, valorTotal, subtotal, tipoVenda, desconto, tipoDesconto, status)
SELECT c.idCliente, '2026-03-01', '2026-03-01T10:15:00', 599.90, 599.90, 'PRESENCIAL', 0, 'VALOR', 'FINALIZADA'
FROM Cliente c
WHERE c.telefone = '11999998888';

INSERT INTO Venda (fkCliente, dataVenda, dataEnvio, valorTotal, subtotal, tipoVenda, canalVendaOnline, desconto, tipoDesconto, status)
SELECT c.idCliente, '2026-03-15', '2026-03-15T18:45:00', 699.90, 699.90, 'ONLINE', 'WHATSAPP', 10, 'PERCENTUAL', 'PENDENTE'
FROM Cliente c
WHERE c.telefone = '11999998888';

INSERT INTO Venda (fkCliente, dataVenda, dataEnvio, valorTotal, subtotal, tipoVenda, canalVendaOnline, desconto, tipoDesconto, status)
SELECT c.idCliente, '2026-04-01', '2026-04-01T09:30:00', 1299.80, 1299.80, 'ONLINE', 'SITE', 50, 'VALOR', 'FINALIZADA'
FROM Cliente c
WHERE c.telefone = '11999998888';

INSERT INTO Venda (fkCliente, dataVenda, dataEnvio, valorTotal, subtotal, tipoVenda, desconto, tipoDesconto, status)
SELECT c.idCliente, '2026-04-10', '2026-04-10T15:20:00', 599.90, 599.90, 'PRESENCIAL', 0, 'VALOR', 'CANCELADA'
FROM Cliente c
WHERE c.telefone = '11988887777';

-- ItensVenda
INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal)
SELECT p.idProduto, c.idCliente, v.idVenda, 1, 599.90
FROM Produto p
JOIN Categoria cat ON cat.idCategoria = p.fkCategoria
JOIN Cliente c ON c.telefone = '11999998888'
JOIN Venda v ON v.fkCliente = c.idCliente AND v.dataVenda = '2026-03-01' AND v.valorTotal = 599.90
WHERE p.nome = 'Sauvage' AND cat.nome = 'Perfume';

INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal)
SELECT p.idProduto, c.idCliente, v.idVenda, 1, 699.90
FROM Produto p
JOIN Categoria cat ON cat.idCategoria = p.fkCategoria
JOIN Cliente c ON c.telefone = '11999998888'
JOIN Venda v ON v.fkCliente = c.idCliente AND v.dataVenda = '2026-03-15' AND v.valorTotal = 699.90
WHERE p.nome = 'Bleu de Chanel' AND cat.nome = 'Perfume';

INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal)
SELECT p.idProduto, c.idCliente, v.idVenda, 1, 599.90
FROM Produto p
JOIN Categoria cat ON cat.idCategoria = p.fkCategoria
JOIN Cliente c ON c.telefone = '11999998888'
JOIN Venda v ON v.fkCliente = c.idCliente AND v.dataVenda = '2026-04-01' AND v.valorTotal = 1299.80
WHERE p.nome = 'Sauvage' AND cat.nome = 'Perfume';

INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal)
SELECT p.idProduto, c.idCliente, v.idVenda, 1, 699.90
FROM Produto p
JOIN Categoria cat ON cat.idCategoria = p.fkCategoria
JOIN Cliente c ON c.telefone = '11999998888'
JOIN Venda v ON v.fkCliente = c.idCliente AND v.dataVenda = '2026-04-01' AND v.valorTotal = 1299.80
WHERE p.nome = 'Bleu de Chanel' AND cat.nome = 'Perfume';