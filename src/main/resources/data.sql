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
SELECT 'Bleu de Chanel', 'Chanel', 400, 699.90, '2026-01-01', c.idCategoria, 1, 100, 'ML', 'MASCULINO', 8, o.idOrganizacao
FROM Categoria c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.nome = 'Perfume';

-- Vendas (para testar totalPedidos)
INSERT INTO Venda (fkCliente, dataVenda, valorTotal, subtotal, tipoVenda, desconto, tipoDesconto, status)
SELECT c.idCliente, '2026-03-01', 599.90, 599.90, 'PRESENCIAL', 0, 'VALOR', 'FINALIZADA'
FROM Cliente c
WHERE c.telefone = '11999998888';

INSERT INTO Venda (fkCliente, dataVenda, valorTotal, subtotal, tipoVenda, canalVendaOnline, desconto, tipoDesconto, status)
SELECT c.idCliente, '2026-03-15', 699.90, 699.90, 'ONLINE', 'WHATSAPP', 10, 'PERCENTUAL', 'PENDENTE'
FROM Cliente c
WHERE c.telefone = '11999998888';

INSERT INTO Venda (fkCliente, dataVenda, valorTotal, subtotal, tipoVenda, canalVendaOnline, desconto, tipoDesconto, status)
SELECT c.idCliente, '2026-04-01', 1299.80, 1299.80, 'ONLINE', 'SITE', 50, 'VALOR', 'FINALIZADA'
FROM Cliente c
WHERE c.telefone = '11999998888';

INSERT INTO Venda (fkCliente, dataVenda, valorTotal, subtotal, tipoVenda, desconto, tipoDesconto, status)
SELECT c.idCliente, '2026-04-10', 599.90, 599.90, 'PRESENCIAL', 0, 'VALOR', 'CANCELADA'
FROM Cliente c
WHERE c.telefone = '11988887777';

-- ItensVenda
INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal)
SELECT p.idProduto, c.idCliente, v.idVenda, 1, 599.90
FROM Produto p
JOIN Cliente c ON c.telefone = '11999998888'
JOIN Venda v ON v.fkCliente = c.idCliente AND v.dataVenda = '2026-03-01' AND v.valorTotal = 599.90
WHERE p.nome = 'Sauvage';

INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal)
SELECT p.idProduto, c.idCliente, v.idVenda, 1, 699.90
FROM Produto p
JOIN Cliente c ON c.telefone = '11999998888'
JOIN Venda v ON v.fkCliente = c.idCliente AND v.dataVenda = '2026-03-15' AND v.valorTotal = 699.90
WHERE p.nome = 'Bleu de Chanel';

INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal)
SELECT p.idProduto, c.idCliente, v.idVenda, 1, 599.90
FROM Produto p
JOIN Cliente c ON c.telefone = '11999998888'
JOIN Venda v ON v.fkCliente = c.idCliente AND v.dataVenda = '2026-04-01' AND v.valorTotal = 1299.80
WHERE p.nome = 'Sauvage';

INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal)
SELECT p.idProduto, c.idCliente, v.idVenda, 1, 699.90
FROM Produto p
JOIN Cliente c ON c.telefone = '11999998888'
JOIN Venda v ON v.fkCliente = c.idCliente AND v.dataVenda = '2026-04-01' AND v.valorTotal = 1299.80
WHERE p.nome = 'Bleu de Chanel';