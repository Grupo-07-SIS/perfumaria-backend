-- =============================================
-- Dados iniciais para testes
-- =============================================

-- Tipos de usuário
INSERT INTO TipoUsuario (funcao) VALUES ('Admin');
INSERT INTO TipoUsuario (funcao) VALUES ('Vendedor');
INSERT INTO TipoUsuario (funcao) VALUES ('Gerente');

-- Organizações
INSERT INTO Organizacao (nome, limite) VALUES ('Perfumaria Central', 100);

-- Usuário admin para testes (senha: admin123 → BCrypt hash)
INSERT INTO Usuario (idUsuario, nome, email, senha, fkTipoUsuario, status, fkOrganizacao)
VALUES (RANDOM_UUID(), 'Administrador', 'admin@perfumaria.com',
        '$2a$10$5BTghTYS9QyGhxWr8A3EMeiWnK0W.izDv0hHPPO8aOmfgX2BmG50O',
        1, 1, 1);

-- Categorias
INSERT INTO Categoria (nome) VALUES ('Perfume');
INSERT INTO Categoria (nome) VALUES ('Decant');
INSERT INTO Categoria (nome) VALUES ('Creme');

-- Clientes
INSERT INTO Cliente (nome, dataCadastro, telefone, status) VALUES ('Maria Silva', '2026-01-15', '11999998888', 1);
INSERT INTO Cliente (nome, dataCadastro, telefone, status) VALUES ('João Santos', '2026-02-20', '11988887777', 1);
INSERT INTO Cliente (nome, dataCadastro, telefone, status) VALUES ('Ana Oliveira', '2026-03-10', '11977776666', 1);

-- Endereços dos clientes
INSERT INTO Endereco (logradouro, cep, numero, complemento, bairro, fkCliente, cidade, uf) VALUES ('Rua das Flores', '01234-567', '123', 'Apto 42', 'Centro', 1, 'São Paulo', 'SP');
INSERT INTO Endereco (logradouro, cep, numero, complemento, bairro, fkCliente, cidade, uf) VALUES ('Av. Paulista', '01310-100', '1000', 'Sala 5', 'Bela Vista', 1, 'São Paulo', 'SP');
INSERT INTO Endereco (logradouro, cep, numero, complemento, bairro, fkCliente, cidade, uf) VALUES ('Rua Augusta', '01305-000', '500', NULL, 'Consolação', 2, 'São Paulo', 'SP');
INSERT INTO Endereco (logradouro, cep, numero, complemento, bairro, fkCliente, cidade, uf) VALUES ('Rua Oscar Freire', '01426-001', '200', 'Casa', 'Jardins', 3, 'São Paulo', 'SP');

-- Produtos para vendas
INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, status, volume, medida, Organizacao_idOrganizacao) VALUES ('Sauvage', 'Dior', 350, 599.90, '2026-01-01', 1, 1, 100, 'ml', 1);
INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, status, volume, medida, Organizacao_idOrganizacao) VALUES ('Bleu de Chanel', 'Chanel', 400, 699.90, '2026-01-01', 1, 1, 100, 'ml', 1);

-- Vendas (para testar totalPedidos)
INSERT INTO Venda (fkCliente, dataVenda, valorTotal, status) VALUES (1, '2026-03-01', 599.90, 1);
INSERT INTO Venda (fkCliente, dataVenda, valorTotal, status) VALUES (1, '2026-03-15', 699.90, 1);
INSERT INTO Venda (fkCliente, dataVenda, valorTotal, status) VALUES (1, '2026-04-01', 1299.80, 1);
INSERT INTO Venda (fkCliente, dataVenda, valorTotal, status) VALUES (2, '2026-04-10', 599.90, 1);

-- ItensVenda
INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal) VALUES (1, 1, 1, 1, 599.90);
INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal) VALUES (2, 1, 2, 1, 699.90);
INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal) VALUES (1, 1, 3, 1, 599.90);
INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal) VALUES (2, 1, 3, 1, 699.90);
INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal) VALUES (1, 2, 4, 1, 599.90);