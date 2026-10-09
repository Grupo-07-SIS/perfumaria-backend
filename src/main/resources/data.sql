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

-- Funcionarios de teste (senha: admin123 -> BCrypt hash)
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
INSERT INTO Venda (fkCliente, dataVenda, dataEnvio, valorTotal, subtotal, tipoVenda, desconto, tipoDesconto, tipo, status)
SELECT c.idCliente, '2026-03-01', '2026-03-01T10:15:00', 599.90, 599.90, 'PRESENCIAL', 0, 'VALOR', 'Pix', 'FINALIZADA'
FROM Cliente c
WHERE c.telefone = '11999998888';

INSERT INTO Venda (fkCliente, dataVenda, dataEnvio, valorTotal, subtotal, tipoVenda, canalVendaOnline, desconto, tipoDesconto, tipo, status)
SELECT c.idCliente, '2026-03-15', '2026-03-15T18:45:00', 699.90, 699.90, 'ONLINE', 'WHATSAPP', 10, 'PERCENTUAL', 'Transferência bancária', 'PENDENTE'
FROM Cliente c
WHERE c.telefone = '11999998888';

INSERT INTO Venda (fkCliente, dataVenda, dataEnvio, valorTotal, subtotal, tipoVenda, canalVendaOnline, desconto, tipoDesconto, tipo, status)
SELECT c.idCliente, '2026-04-01', '2026-04-01T09:30:00', 1299.80, 1299.80, 'ONLINE', 'SITE', 50, 'VALOR', 'Cartão de crédito', 'FINALIZADA'
FROM Cliente c
WHERE c.telefone = '11999998888';

INSERT INTO Venda (fkCliente, dataVenda, dataEnvio, valorTotal, subtotal, tipoVenda, desconto, tipoDesconto, tipo, status)
SELECT c.idCliente, '2026-04-10', '2026-04-10T15:20:00', 599.90, 599.90, 'PRESENCIAL', 0, 'VALOR', 'Dinheiro', 'CANCELADA'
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

-- Historico adicional: produtos inteiros e apresentacoes fracionadas.
INSERT INTO Venda (fkCliente, dataVenda, dataEnvio, valorTotal, subtotal,
                   tipoVenda, canalVendaOnline, desconto, tipoDesconto, tipo,
                   valorFrete, status)
SELECT c.idCliente, CAST(h.dataVenda AS DATE), CAST(h.dataHora AS TIMESTAMP),
       h.subtotal, h.subtotal, h.tipoVenda, h.canal, h.desconto, h.tipoDesconto,
       h.pagamento, h.frete, h.status
FROM (VALUES
    ('joao@email.com',  '2026-05-05', '2026-05-05 10:30:00', 499.90, 'PRESENCIAL', NULL,       0,  'VALOR',      'Dinheiro',               0,     'FINALIZADA'),
    ('ana@email.com',   '2026-05-18', '2026-05-18 14:45:00', 179.80, 'ONLINE',     'WHATSAPP', 5,  'PERCENTUAL', 'Pix',                    12.50, 'FINALIZADA'),
    ('maria@email.com', '2026-06-03', '2026-06-03 09:15:00', 209.70, 'ONLINE',     'SITE',     10, 'VALOR',      'Cartão de crédito',      15,    'FINALIZADA'),
    ('joao@email.com',  '2026-06-21', '2026-06-21 16:20:00', 329.90, 'ONLINE',     'WHATSAPP', 0,  'VALOR',      'Transferência bancária', 10,    'PENDENTE'),
    ('ana@email.com',   '2026-07-07', '2026-07-07 11:10:00', 779.80, 'PRESENCIAL', NULL,       20, 'VALOR',      'Cartão de débito',       0,     'FINALIZADA'),
    ('maria@email.com', '2026-07-22', '2026-07-22 18:05:00', 149.90, 'ONLINE',     'SITE',     0,  'VALOR',      'Pix',                    15,    'CANCELADA'),
    ('joao@email.com',  '2026-08-04', '2026-08-04 13:35:00', 499.80, 'PRESENCIAL', NULL,       10, 'PERCENTUAL', 'Dinheiro',               0,     'FINALIZADA'),
    ('ana@email.com',   '2026-08-19', '2026-08-19 17:50:00', 259.80, 'ONLINE',     'WHATSAPP', 0,  'VALOR',      'Transferência bancária', 12,    'PENDENTE'),
    ('maria@email.com', '2026-09-02', '2026-09-02 10:40:00', 799.80, 'ONLINE',     'SITE',     5,  'PERCENTUAL', 'Cartão de crédito',      18,    'FINALIZADA'),
    ('joao@email.com',  '2026-09-15', '2026-09-15 15:25:00', 129.80, 'ONLINE',     'WHATSAPP', 0,  'VALOR',      'Pix',                    10,    'FINALIZADA'),
    ('ana@email.com',   '2026-09-28', '2026-09-28 12:00:00', 139.90, 'PRESENCIAL', NULL,       0,  'VALOR',      'Cartão de débito',       0,     'CANCELADA'),
    ('maria@email.com', '2026-10-05', '2026-10-05 14:10:00', 689.80, 'ONLINE',     'SITE',     15, 'VALOR',      'Cartão de crédito',      15,    'PENDENTE')
) h(email, dataVenda, dataHora, subtotal, tipoVenda, canal, desconto,
    tipoDesconto, pagamento, frete, status)
JOIN Cliente c ON c.email = h.email;

-- Cada item preserva nome, tipo, volume e valor unitario do momento da venda.
INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal,
                       tipoItem, volumeMl, valorUnitario, nomeItem)
SELECT p.idProduto, v.fkCliente, v.idVenda, h.quantidade,
       h.quantidade * h.valorUnitario, h.tipoItem, h.volumeMl,
       h.valorUnitario, h.nomeItem
FROM (VALUES
    ('2026-05-05 10:30:00', 'Le Male',        'Perfume',     1, 499.90, 'PRODUTO',               NULL, 'Le Male'),
    ('2026-05-18 14:45:00', 'Sauvage',        'Perfume',     2, 89.90,  'DECANT',                5,    'Decant Sauvage 5ml'),
    ('2026-06-03 09:15:00', 'Sauvage',        'Body Splash', 3, 69.90,  'BODY_SPLASH_FRACIONADO', 10,   'Body Splash Sauvage 10ml'),
    ('2026-06-21 16:20:00', 'Bleu de Chanel', 'Body Splash', 1, 329.90, 'PRODUTO',               NULL, 'Bleu de Chanel'),
    ('2026-07-07 11:10:00', 'Bleu de Chanel', 'Perfume',     1, 699.90, 'PRODUTO',               NULL, 'Bleu de Chanel'),
    ('2026-07-07 11:10:00', 'Le Male',        'Perfume',     1, 79.90,  'DECANT',                5,    'Decant Le Male 5ml'),
    ('2026-07-22 18:05:00', 'Bleu de Chanel', 'Perfume',     1, 149.90, 'DECANT',                10,   'Decant Bleu de Chanel 10ml'),
    ('2026-08-04 13:35:00', 'Le Male',        'Body Splash', 2, 249.90, 'PRODUTO',               NULL, 'Le Male'),
    ('2026-08-19 17:50:00', 'Bleu de Chanel', 'Body Splash', 2, 129.90, 'BODY_SPLASH_FRACIONADO', 20,   'Body Splash Bleu de Chanel 20ml'),
    ('2026-09-02 10:40:00', 'Le Male',        'Perfume',     1, 499.90, 'PRODUTO',               NULL, 'Le Male'),
    ('2026-09-02 10:40:00', 'Sauvage',        'Body Splash', 1, 299.90, 'PRODUTO',               NULL, 'Sauvage'),
    ('2026-09-15 15:25:00', 'Sauvage',        'Perfume',     1, 49.90,  'DECANT',                2,    'Decant Sauvage 2ml'),
    ('2026-09-15 15:25:00', 'Bleu de Chanel', 'Perfume',     1, 79.90,  'DECANT',                3,    'Decant Bleu de Chanel 3ml'),
    ('2026-09-28 12:00:00', 'Le Male',        'Body Splash', 1, 139.90, 'BODY_SPLASH_FRACIONADO', 30,   'Body Splash Le Male 30ml'),
    ('2026-10-05 14:10:00', 'Sauvage',        'Perfume',     1, 599.90, 'PRODUTO',               NULL, 'Sauvage'),
    ('2026-10-05 14:10:00', 'Sauvage',        'Perfume',     1, 89.90,  'DECANT',                5,    'Decant Sauvage 5ml')
) h(dataHora, produto, categoria, quantidade, valorUnitario, tipoItem, volumeMl, nomeItem)
JOIN Venda v ON v.dataEnvio = CAST(h.dataHora AS TIMESTAMP)
JOIN Categoria cat ON cat.nome = h.categoria
JOIN Produto p ON p.nome = h.produto AND p.fkCategoria = cat.idCategoria;

-- Mapeamentos explícitos exclusivos dos dados de desenvolvimento/teste.
UPDATE Cliente SET fkOrganizacao = (SELECT idOrganizacao FROM Organizacao WHERE nome = 'Perfumaria Central')
WHERE email IN ('maria@email.com', 'joao@email.com', 'ana@email.com');
UPDATE Venda SET fkOrganizacao = (SELECT idOrganizacao FROM Organizacao WHERE nome = 'Perfumaria Central')
WHERE fkCliente IN (SELECT idCliente FROM Cliente WHERE email IN ('maria@email.com', 'joao@email.com', 'ana@email.com'));
UPDATE ItensVenda SET custoTotalSnapshot =
    (SELECT p.precoPago * ItensVenda.quantidade
        * CASE WHEN ItensVenda.tipoItem IN ('DECANT', 'BODY_SPLASH_FRACIONADO')
               THEN ItensVenda.volumeMl / CASE WHEN p.medida = 'L' THEN p.volume * 1000 ELSE p.volume END
               ELSE 1 END
     FROM Produto p WHERE p.idProduto = ItensVenda.fkProduto)
WHERE custoTotalSnapshot IS NULL;

ALTER TABLE Cliente ALTER COLUMN fkOrganizacao SET NOT NULL;
ALTER TABLE Venda ALTER COLUMN fkOrganizacao SET NOT NULL;
ALTER TABLE ItensVenda ALTER COLUMN custoTotalSnapshot SET NOT NULL;

-- Vendas recentes de demonstração com horário real e custos snapshot preenchidos.
INSERT INTO Venda (fkCliente, fkOrganizacao, dataVenda, dataHoraVenda, valorTotal, subtotal,
                   tipoVenda, desconto, tipoDesconto, tipo, status)
SELECT c.idCliente, o.idOrganizacao, '2026-10-06', '2026-10-06T10:30:00', 379.90, 379.90,
       'PRESENCIAL', 10, 'VALOR', 'Pix', 'FINALIZADA'
FROM Cliente c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.email = 'maria@email.com';

INSERT INTO Venda (fkCliente, fkOrganizacao, dataVenda, dataHoraVenda, valorTotal, subtotal,
                   tipoVenda, canalVendaOnline, desconto, tipoDesconto, tipo, status)
SELECT c.idCliente, o.idOrganizacao, '2026-10-07', '2026-10-07T14:45:00', 379.80, 379.80,
       'ONLINE', 'WHATSAPP', 10, 'PERCENTUAL', 'Cartão de crédito', 'FINALIZADA'
FROM Cliente c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.email = 'joao@email.com';

INSERT INTO Venda (fkCliente, fkOrganizacao, dataVenda, dataHoraVenda, valorTotal, subtotal,
                   tipoVenda, desconto, tipoDesconto, tipo, valorFrete, status)
SELECT c.idCliente, o.idOrganizacao, '2026-10-08', '2026-10-08T11:15:00', 329.90, 329.90,
       'PRESENCIAL', 0, 'VALOR', 'Dinheiro', 0, 'PENDENTE'
FROM Cliente c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.email = 'ana@email.com';

INSERT INTO Venda (fkCliente, fkOrganizacao, dataVenda, dataHoraVenda, valorTotal, subtotal,
                   tipoVenda, canalVendaOnline, desconto, tipoDesconto, tipo, valorFrete, status)
SELECT c.idCliente, o.idOrganizacao, '2026-10-09', '2026-10-09T16:20:00', 109.90, 109.90,
       'ONLINE', 'SITE', 0, 'VALOR', 'Pix', 12.50, 'FINALIZADA'
FROM Cliente c
JOIN Organizacao o ON o.nome = 'Perfumaria Central'
WHERE c.email = 'maria@email.com';

INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal, custoTotalSnapshot,
                        tipoItem, valorUnitario, nomeItem)
SELECT p.idProduto, v.fkCliente, v.idVenda, 1, 379.90, 210, 'PRODUTO', 379.90, p.nome
FROM Produto p
JOIN Venda v ON v.dataHoraVenda = '2026-10-06T10:30:00'
WHERE p.nome = 'Éclat de Cedro';

INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal, custoTotalSnapshot,
                        tipoItem, valorUnitario, nomeItem)
SELECT p.idProduto, v.fkCliente, v.idVenda, 1, 289.90, 170, 'PRODUTO', 289.90, p.nome
FROM Produto p
JOIN Venda v ON v.dataHoraVenda = '2026-10-07T14:45:00'
WHERE p.nome = 'Jardim de Íris';

INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal, custoTotalSnapshot,
                        tipoItem, valorUnitario, nomeItem)
SELECT p.idProduto, v.fkCliente, v.idVenda, 1, 89.90, 35, 'PRODUTO', 89.90, p.nome
FROM Produto p
JOIN Venda v ON v.dataHoraVenda = '2026-10-07T14:45:00'
WHERE p.nome = 'Chá Branco';

INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal, custoTotalSnapshot,
                        tipoItem, valorUnitario, nomeItem)
SELECT p.idProduto, v.fkCliente, v.idVenda, 1, 329.90, 180, 'PRODUTO', 329.90, p.nome
FROM Produto p
JOIN Venda v ON v.dataHoraVenda = '2026-10-08T11:15:00'
WHERE p.nome = 'Maré Cítrica';

INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal, custoTotalSnapshot,
                        tipoItem, valorUnitario, nomeItem)
SELECT p.idProduto, v.fkCliente, v.idVenda, 1, 109.90, 50, 'PRODUTO', 109.90, p.nome
FROM Produto p
JOIN Venda v ON v.dataHoraVenda = '2026-10-09T16:20:00'
WHERE p.nome = 'Algodão e Baunilha';

-- Cenario de dashboard: semana anterior movimentada, seguida por menos vendas.
-- No periodo 2026-09-26..2026-10-02 ha oito vendas nao canceladas.
-- No periodo seguinte 2026-10-03..2026-10-09 ha cinco: comparacao de -37,5%.
INSERT INTO Venda (fkCliente, fkOrganizacao, dataVenda, dataHoraVenda, valorTotal, subtotal,
                   tipoVenda, desconto, tipoDesconto, tipo, status)
SELECT c.idCliente, o.idOrganizacao, CAST(s.dataVenda AS DATE), CAST(s.dataHora AS TIMESTAMP),
       s.subtotal, s.subtotal, 'PRESENCIAL', s.desconto, s.tipoDesconto, s.pagamento, s.status
FROM (VALUES
    ('joao@email.com', '2026-09-26', '2026-09-26 08:45:00', 329.90, 29.90, 'VALOR',      'Pix',                 'FINALIZADA'),
    ('joao@email.com', '2026-09-27', '2026-09-27 11:00:00', 279.90, 10,    'PERCENTUAL', 'Cartão de crédito',   'FINALIZADA'),
    ('ana@email.com',  '2026-09-27', '2026-09-27 15:15:00', 79.90,  0,     'VALOR',      'Dinheiro',            'FINALIZADA'),
    ('ana@email.com',  '2026-09-28', '2026-09-28 13:00:00', 289.90, 0,     'VALOR',      'Pix',                 'PENDENTE'),
    ('joao@email.com', '2026-09-29', '2026-09-29 09:30:00', 329.90, 0,     'VALOR',      'Transferência bancária', 'FINALIZADA'),
    ('ana@email.com',  '2026-09-29', '2026-09-29 17:00:00', 559.80, 59.80, 'VALOR',      'Cartão de débito',    'FINALIZADA'),
    ('joao@email.com', '2026-09-30', '2026-09-30 10:30:00', 79.90,  0,     'VALOR',      'Dinheiro',            'FINALIZADA'),
    ('ana@email.com',  '2026-10-01', '2026-10-01 16:45:00', 329.90, 0,     'VALOR',      'Pix',                 'PENDENTE'),
    ('joao@email.com', '2026-10-02', '2026-10-02 18:10:00', 79.90,  0,     'VALOR',      'Dinheiro',            'CANCELADA')
) s(email, dataVenda, dataHora, subtotal, desconto, tipoDesconto, pagamento, status)
JOIN Cliente c ON c.email = s.email
JOIN Organizacao o ON o.nome = 'Perfumaria Central';

INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal, custoTotalSnapshot,
                        tipoItem, valorUnitario, nomeItem)
SELECT p.idProduto, v.fkCliente, v.idVenda, s.quantidade, s.valorUnitario * s.quantidade,
       s.custoUnitario * s.quantidade, 'PRODUTO', s.valorUnitario, p.nome
FROM (VALUES
    ('2026-09-26 08:45:00', 'Ombra de Mirra',       1, 329.90, 520),
    ('2026-09-27 11:00:00', 'Brisa de Alecrim',     1, 279.90, 90),
    ('2026-09-27 15:15:00', 'Creme de Cacau Branco',1, 79.90,  18),
    ('2026-09-28 13:00:00', 'Jardim de Íris',       1, 289.90, 170),
    ('2026-09-29 09:30:00', 'Ombra de Mirra',       1, 329.90, 520),
    ('2026-09-29 17:00:00', 'Brisa de Alecrim',     2, 279.90, 90),
    ('2026-09-30 10:30:00', 'Creme de Cacau Branco',1, 79.90,  18),
    ('2026-10-01 16:45:00', 'Ombra de Mirra',       1, 329.90, 520),
    ('2026-10-02 18:10:00', 'Creme de Cacau Branco',1, 79.90,  18)
) s(dataHora, produto, quantidade, valorUnitario, custoUnitario)
JOIN Venda v ON v.dataHoraVenda = CAST(s.dataHora AS TIMESTAMP)
JOIN Produto p ON p.nome = s.produto;

-- Periodo de menor movimento anterior a semana movimentada: tres vendas nao
-- canceladas de 19 a 25/09, seguidas por oito de 26/09 a 02/10 (+166,7%).
INSERT INTO Venda (fkCliente, fkOrganizacao, dataVenda, dataHoraVenda, valorTotal, subtotal,
                   tipoVenda, desconto, tipoDesconto, tipo, status)
SELECT c.idCliente, o.idOrganizacao, CAST(s.dataVenda AS DATE), CAST(s.dataHora AS TIMESTAMP),
       s.subtotal, s.subtotal, 'PRESENCIAL', 0, 'VALOR', s.pagamento, s.status
FROM (VALUES
    ('maria@email.com', '2026-09-19', '2026-09-19 10:15:00', 279.90, 'Pix',      'FINALIZADA'),
    ('joao@email.com',  '2026-09-20', '2026-09-20 14:20:00', 79.90,  'Dinheiro', 'FINALIZADA'),
    ('ana@email.com',   '2026-09-23', '2026-09-23 11:40:00', 289.90, 'Pix',      'PENDENTE'),
    ('joao@email.com',  '2026-09-24', '2026-09-24 16:50:00', 329.90, 'Dinheiro', 'CANCELADA')
) s(email, dataVenda, dataHora, subtotal, pagamento, status)
JOIN Cliente c ON c.email = s.email
JOIN Organizacao o ON o.nome = 'Perfumaria Central';

INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal, custoTotalSnapshot,
                        tipoItem, valorUnitario, nomeItem)
SELECT p.idProduto, v.fkCliente, v.idVenda, 1, s.valor, s.custo, 'PRODUTO', s.valor, p.nome
FROM (VALUES
    ('2026-09-19 10:15:00', 'Brisa de Alecrim',      279.90, 90),
    ('2026-09-20 14:20:00', 'Creme de Cacau Branco', 79.90,  18),
    ('2026-09-23 11:40:00', 'Jardim de Íris',        289.90, 170),
    ('2026-09-24 16:50:00', 'Ombra de Mirra',        329.90, 520)
) s(dataHora, produto, valor, custo)
JOIN Venda v ON v.dataHoraVenda = CAST(s.dataHora AS TIMESTAMP)
JOIN Produto p ON p.nome = s.produto;