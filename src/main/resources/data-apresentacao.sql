-- Carga complementar de demonstracao para apresentacao (MySQL 8).
-- Executar manualmente UMA unica vez, depois do data.sql, via Alt+X no DBeaver.
-- Nao e carregado pelo Spring (prod usa spring.sql.init.mode=never; dev/test usam datah2.sql).
-- Reexecucao falha nos UNIQUE de email/telefone/CNPJ; em caso de erro, executar ROLLBACK.
-- Senha de todos os funcionarios novos: admin123 (BCrypt).

START TRANSACTION;

SET SESSION cte_max_recursion_depth = 2000;

SET @org = (SELECT idOrganizacao FROM Organizacao WHERE nome = 'Perfumaria Central');
SET @tipoFuncionario = (SELECT idTipoUsuario FROM TipoUsuario WHERE funcao = 'Funcionario');
SET @catPerfume = (SELECT idCategoria FROM Categoria WHERE nome = 'Perfume');
SET @catBodySplash = (SELECT idCategoria FROM Categoria WHERE nome = 'Body Splash');
SET @catCreme = (SELECT idCategoria FROM Categoria WHERE nome = 'Creme');
SET @senha = '$2a$10$5BTghTYS9QyGhxWr8A3EMeiWnK0W.izDv0hHPPO8aOmfgX2BmG50O';

-- ============================================================
-- Funcionarios
-- ============================================================
INSERT INTO Usuario (idUsuario, nome, email, senha, fkTipoUsuario, status, fkOrganizacao) VALUES
    (UUID_TO_BIN(UUID()), 'Rafaela Mendes', 'rafaela@perfumaria.com', @senha, @tipoFuncionario, 1, @org),
    (UUID_TO_BIN(UUID()), 'Diego Martins', 'diego@perfumaria.com', @senha, @tipoFuncionario, 1, @org),
    (UUID_TO_BIN(UUID()), 'Paula Nogueira', 'paula@perfumaria.com', @senha, @tipoFuncionario, 1, @org);

-- ============================================================
-- Clientes (80 novos, combinando nomes e sobrenomes)
-- ============================================================
SET @cliBase = (SELECT COALESCE(MAX(idCliente), 0) FROM Cliente);

INSERT INTO Cliente (nome, dataCadastro, telefone, email, status, fkOrganizacao)
WITH nomes (i, nome) AS (
    SELECT 1, 'Fernanda' UNION ALL SELECT 2, 'Rafael' UNION ALL SELECT 3, 'Juliana' UNION ALL
    SELECT 4, 'Lucas' UNION ALL SELECT 5, 'Camila' UNION ALL SELECT 6, 'Gabriel' UNION ALL
    SELECT 7, 'Larissa' UNION ALL SELECT 8, 'Bruno' UNION ALL SELECT 9, 'Patricia' UNION ALL
    SELECT 10, 'Thiago' UNION ALL SELECT 11, 'Mariana' UNION ALL SELECT 12, 'Felipe' UNION ALL
    SELECT 13, 'Aline' UNION ALL SELECT 14, 'Rodrigo' UNION ALL SELECT 15, 'Vanessa' UNION ALL
    SELECT 16, 'Diego'
),
sobrenomes (j, sobrenome) AS (
    SELECT 1, 'Costa' UNION ALL SELECT 2, 'Pereira' UNION ALL SELECT 3, 'Almeida' UNION ALL
    SELECT 4, 'Ferreira' UNION ALL SELECT 5, 'Rodrigues' UNION ALL SELECT 6, 'Carvalho' UNION ALL
    SELECT 7, 'Gomes' UNION ALL SELECT 8, 'Ribeiro' UNION ALL SELECT 9, 'Martins' UNION ALL
    SELECT 10, 'Barbosa'
),
combinacoes AS (
    SELECT n.nome, s.sobrenome,
           ROW_NUMBER() OVER (ORDER BY MOD(n.i * 7 + s.j * 13, 17), n.i, s.j) AS rn
    FROM nomes n CROSS JOIN sobrenomes s
)
SELECT CONCAT(nome, ' ', sobrenome),
       DATE('2025-10-01') + INTERVAL MOD(rn * 11, 380) DAY,
       CONCAT('119', LPAD(70000000 + rn * 1371, 8, '0')),
       LOWER(CONCAT(nome, '.', sobrenome, rn, '@email.com')),
       CASE WHEN MOD(rn, 23) = 0 THEN 0 ELSE 1 END,
       @org
FROM combinacoes
WHERE rn <= 80;

INSERT INTO Endereco (logradouro, cep, numero, complemento, bairro, fkCliente, cidade, uf)
WITH ruas (r, logradouro, bairro, cidade, uf, cep) AS (
    SELECT 0, 'Rua Haddock Lobo', 'Cerqueira Cesar', 'Sao Paulo', 'SP', '01414-001' UNION ALL
    SELECT 1, 'Av. Brigadeiro Faria Lima', 'Pinheiros', 'Sao Paulo', 'SP', '05426-200' UNION ALL
    SELECT 2, 'Rua Vergueiro', 'Vila Mariana', 'Sao Paulo', 'SP', '04101-000' UNION ALL
    SELECT 3, 'Rua Tuiuti', 'Tatuape', 'Sao Paulo', 'SP', '03307-005' UNION ALL
    SELECT 4, 'Av. Santo Amaro', 'Brooklin', 'Sao Paulo', 'SP', '04506-001' UNION ALL
    SELECT 5, 'Rua Voluntarios da Patria', 'Santana', 'Sao Paulo', 'SP', '02011-000' UNION ALL
    SELECT 6, 'Av. Kennedy', 'Jardim do Mar', 'Sao Bernardo do Campo', 'SP', '09726-263' UNION ALL
    SELECT 7, 'Rua das Laranjeiras', 'Laranjeiras', 'Rio de Janeiro', 'RJ', '22240-003' UNION ALL
    SELECT 8, 'Av. Afonso Pena', 'Centro', 'Belo Horizonte', 'MG', '30130-001' UNION ALL
    SELECT 9, 'Rua XV de Novembro', 'Centro', 'Curitiba', 'PR', '80020-310'
)
SELECT ru.logradouro, ru.cep,
       CAST(10 + MOD(c.idCliente * 37, 1900) AS CHAR),
       CASE WHEN MOD(c.idCliente, 3) = 0 THEN CONCAT('Apto ', 10 + MOD(c.idCliente * 7, 180)) END,
       ru.bairro, c.idCliente, ru.cidade, ru.uf
FROM Cliente c
JOIN ruas ru ON ru.r = MOD(c.idCliente, 10)
WHERE c.idCliente > @cliBase AND MOD(c.idCliente * 3, 10) <> 7;

-- ============================================================
-- Fornecedores
-- ============================================================
INSERT INTO Fornecedor (fkOrganizacao, nome, cnpj, numero, email) VALUES
    (@org, 'O Boticario Distribuidora', '77388007000157', '4130381000', 'comercial@boticario-dist.com.br'),
    (@org, 'Puig Brasil', '04712500000107', '1130457800', 'vendas@puigbrasil.com.br'),
    (@org, 'LVMH Fragrancias', '11222333000181', '1132109900', 'b2b@lvmhfragrancias.com.br'),
    (@org, 'Coty Brasil', '29978814000187', '1121587700', 'pedidos@cotybrasil.com.br'),
    (@org, 'Lattafa Importadora', '45123987000110', '1135558800', 'contato@lattafa-import.com.br'),
    (@org, 'Victoria Secret Atacado', '38765432000199', '2139871200', 'atacado@vs-brasil.com.br'),
    (@org, 'Embalagens Vidro Fino', '19876543000120', '1140028922', 'vendas@vidrofino.com.br'),
    (@org, 'Essencias do Vale', '52345678000133', '1932514400', 'contato@essenciasdovale.com.br');

INSERT INTO Endereco (logradouro, cep, numero, complemento, bairro, fkFornecedor, cidade, uf)
SELECT e.logradouro, e.cep, e.numero, e.complemento, e.bairro, f.idFornecedor, e.cidade, e.uf
FROM Fornecedor f
JOIN (
    SELECT '77388007000157' AS cnpj, 'Av. Rui Barbosa' AS logradouro, '83055-010' AS cep, '4110' AS numero, NULL AS complemento, 'Afonso Pena' AS bairro, 'Sao Jose dos Pinhais' AS cidade, 'PR' AS uf UNION ALL
    SELECT '04712500000107', 'Av. das Nacoes Unidas', '04578-000', '12901', 'Torre Norte', 'Brooklin', 'Sao Paulo', 'SP' UNION ALL
    SELECT '11222333000181', 'Rua Funchal', '04551-060', '418', '12 andar', 'Vila Olimpia', 'Sao Paulo', 'SP' UNION ALL
    SELECT '29978814000187', 'Av. Engenheiro Luis Carlos Berrini', '04571-010', '105', NULL, 'Cidade Moncoes', 'Sao Paulo', 'SP' UNION ALL
    SELECT '45123987000110', 'Rua 25 de Marco', '01021-200', '800', 'Loja 3', 'Centro', 'Sao Paulo', 'SP' UNION ALL
    SELECT '38765432000199', 'Av. das Americas', '22640-100', '3500', 'Bloco 2', 'Barra da Tijuca', 'Rio de Janeiro', 'RJ' UNION ALL
    SELECT '19876543000120', 'Rodovia Anhanguera', '13280-000', 'Km 98', 'Galpao 7', 'Distrito Industrial', 'Vinhedo', 'SP' UNION ALL
    SELECT '52345678000133', 'Rua Barao de Jaguara', '13015-001', '1200', NULL, 'Centro', 'Campinas', 'SP'
) e ON e.cnpj = f.cnpj;

-- ============================================================
-- Produtos (estoques <= 10 aparecem como criticos; limite da organizacao = 10)
-- ============================================================
INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, status, volume, medida, genero, estoqueAtual, Organizacao_idOrganizacao) VALUES
    ('Good Girl', 'Carolina Herrera', 420, 729.90, '2025-10-02', @catPerfume, 1, 80, 'ML', 'FEMININO', 9, @org),
    ('La Vie Est Belle', 'Lancome', 410, 699.90, '2025-10-02', @catPerfume, 1, 100, 'ML', 'FEMININO', 14, @org),
    ('212 VIP Men', 'Carolina Herrera', 330, 559.90, '2025-10-03', @catPerfume, 1, 100, 'ML', 'MASCULINO', 18, @org),
    ('Acqua di Gio', 'Giorgio Armani', 380, 649.90, '2025-10-03', @catPerfume, 1, 100, 'ML', 'MASCULINO', 11, @org),
    ('Invictus', 'Paco Rabanne', 300, 519.90, '2025-10-04', @catPerfume, 1, 100, 'ML', 'MASCULINO', 22, @org),
    ('1 Million', 'Paco Rabanne', 320, 549.90, '2025-10-04', @catPerfume, 1, 100, 'ML', 'MASCULINO', 2, @org),
    ('Olympea', 'Paco Rabanne', 330, 569.90, '2025-10-05', @catPerfume, 1, 80, 'ML', 'FEMININO', 7, @org),
    ('Libre', 'Yves Saint Laurent', 450, 789.90, '2025-10-05', @catPerfume, 1, 90, 'ML', 'FEMININO', 13, @org),
    ('Y Eau de Parfum', 'Yves Saint Laurent', 430, 749.90, '2025-10-06', @catPerfume, 1, 100, 'ML', 'MASCULINO', 0, @org),
    ('Coco Mademoiselle', 'Chanel', 560, 949.90, '2025-10-06', @catPerfume, 1, 100, 'ML', 'FEMININO', 6, @org),
    ('Light Blue', 'Dolce & Gabbana', 290, 489.90, '2025-10-07', @catPerfume, 1, 100, 'ML', 'FEMININO', 17, @org),
    ('Club de Nuit Intense', 'Armaf', 180, 349.90, '2025-10-07', @catPerfume, 1, 105, 'ML', 'MASCULINO', 15, @org),
    ('Khamrah', 'Lattafa', 160, 299.90, '2025-10-08', @catPerfume, 1, 100, 'ML', 'UNISSEX', 19, @org),
    ('Malbec', 'O Boticario', 110, 199.90, '2025-10-08', @catPerfume, 1, 100, 'ML', 'MASCULINO', 30, @org),
    ('Lily', 'O Boticario', 140, 239.90, '2025-10-09', @catPerfume, 1, 75, 'ML', 'FEMININO', 24, @org),
    ('Kaiak', 'Natura', 95, 189.90, '2025-10-09', @catPerfume, 1, 100, 'ML', 'MASCULINO', 28, @org),
    ('Essencial', 'Natura', 120, 219.90, '2025-10-10', @catPerfume, 1, 100, 'ML', 'FEMININO', 5, @org),
    ('CK One', 'Calvin Klein', 200, 349.90, '2025-10-10', @catPerfume, 0, 200, 'ML', 'UNISSEX', 0, @org),
    ('Bare Vanilla', 'Victoria''s Secret', 60, 149.90, '2025-10-11', @catBodySplash, 1, 250, 'ML', 'FEMININO', 26, @org),
    ('Love Spell', 'Victoria''s Secret', 60, 149.90, '2025-10-11', @catBodySplash, 1, 250, 'ML', 'FEMININO', 21, @org),
    ('Pure Seduction', 'Victoria''s Secret', 60, 149.90, '2025-10-12', @catBodySplash, 1, 250, 'ML', 'FEMININO', 4, @org),
    ('Thousand Wishes', 'Bath & Body Works', 55, 139.90, '2025-10-12', @catBodySplash, 1, 236, 'ML', 'FEMININO', 15, @org),
    ('Floratta Rose', 'O Boticario', 35, 89.90, '2025-10-13', @catBodySplash, 1, 200, 'ML', 'FEMININO', 23, @org),
    ('Hidratante Lily', 'O Boticario', 45, 119.90, '2025-10-13', @catCreme, 1, 250, 'G', 'FEMININO', 20, @org),
    ('Creme Ekos Castanha', 'Natura', 30, 79.90, '2025-10-14', @catCreme, 1, 400, 'G', 'UNISSEX', 18, @org),
    ('Hidratante Bare Vanilla', 'Victoria''s Secret', 50, 129.90, '2025-10-14', @catCreme, 1, 236, 'ML', 'FEMININO', 1, @org);

-- Tabelas de fracionados para perfumes e body splashes ativos que ainda nao tem preco.
INSERT INTO DecantsPreco (Produto_idProduto, status, preco2ml, preco3ml, preco5ml, preco10ml)
SELECT p.idProduto, 1,
       ROUND(p.precoVenda * 0.08) - 0.10,
       ROUND(p.precoVenda * 0.11) - 0.10,
       ROUND(p.precoVenda * 0.15) - 0.10,
       ROUND(p.precoVenda * 0.22) - 0.10
FROM Produto p
WHERE p.Organizacao_idOrganizacao = @org AND p.fkCategoria = @catPerfume AND p.status = 1
  AND NOT EXISTS (SELECT 1 FROM DecantsPreco d WHERE d.Produto_idProduto = p.idProduto);

INSERT INTO BodySplashPreco (Produto_idProduto, status, preco10ml, preco15ml, preco20ml, preco25ml, preco30ml)
SELECT p.idProduto, 1,
       ROUND(p.precoVenda * 0.23) - 0.10,
       ROUND(p.precoVenda * 0.30) - 0.10,
       ROUND(p.precoVenda * 0.40) - 0.10,
       ROUND(p.precoVenda * 0.50) - 0.10,
       ROUND(p.precoVenda * 0.60) - 0.10
FROM Produto p
WHERE p.Organizacao_idOrganizacao = @org AND p.fkCategoria = @catBodySplash AND p.status = 1
  AND NOT EXISTS (SELECT 1 FROM BodySplashPreco b WHERE b.Produto_idProduto = p.idProduto);

-- ============================================================
-- Vendas: 900 vendas de 29/10/2025 a 24/10/2026, com volume crescente ao longo do ano.
-- Online recentes ficam PENDENTES; ~3% canceladas; rastreio so em WhatsApp finalizado.
-- ============================================================
SET @vendaBase = (SELECT COALESCE(MAX(idVenda), 0) FROM Venda);

INSERT INTO Venda (fkCliente, dataHoraVenda, valorTotal, subtotal, tipoVenda, canalVendaOnline, desconto,
                   tipoDesconto, tipo, dataEnvio, valorFrete, codigoRastreio, status, estoqueReservado, fkOrganizacao)
WITH RECURSIVE seq (n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 900
),
clientes AS (
    SELECT idCliente, ROW_NUMBER() OVER (ORDER BY idCliente) AS rn, COUNT(*) OVER () AS total
    FROM Cliente
    WHERE fkOrganizacao = @org AND status = 1
),
base AS (
    SELECT n,
           FLOOR(360 * SQRT(n / 900)) AS dia,
           CASE WHEN MOD(n, 10) < 6 THEN 'PRESENCIAL' ELSE 'ONLINE' END AS tipoVenda
    FROM seq
),
classificada AS (
    SELECT b.*,
           TIMESTAMP('2025-10-29') + INTERVAL b.dia DAY
               + INTERVAL (9 + MOD(b.n * 7, 12)) HOUR + INTERVAL MOD(b.n * 13, 60) MINUTE AS dataHora,
           CASE WHEN b.tipoVenda = 'ONLINE' THEN CASE WHEN MOD(b.n, 3) = 0 THEN 'SITE' ELSE 'WHATSAPP' END END AS canal,
           CASE
               WHEN MOD(b.n, 31) = 0 THEN 'CANCELADA'
               WHEN b.tipoVenda = 'ONLINE' AND b.dia >= 356 THEN 'PENDENTE'
               ELSE 'FINALIZADA'
           END AS status
    FROM base b
)
SELECT c.idCliente,
       v.dataHora,
       0, 0,
       v.tipoVenda,
       v.canal,
       CASE WHEN MOD(v.n, 9) = 0 OR MOD(v.n, 13) = 0 THEN 10 ELSE 0 END,
       CASE WHEN MOD(v.n, 9) = 0 THEN 'PERCENTUAL' WHEN MOD(v.n, 13) = 0 THEN 'VALOR' END,
       CASE MOD(v.n * 3, 5)
           WHEN 0 THEN 'Pix'
           WHEN 1 THEN 'Cartao de Credito'
           WHEN 2 THEN 'Pix'
           WHEN 3 THEN 'Cartao de Debito'
           ELSE CASE WHEN v.tipoVenda = 'PRESENCIAL' THEN 'Dinheiro' ELSE 'Cartao de Credito' END
       END,
       CASE WHEN v.tipoVenda = 'ONLINE' AND v.status = 'FINALIZADA' THEN v.dataHora + INTERVAL 1 DAY END,
       CASE WHEN v.tipoVenda = 'ONLINE'
            THEN CASE MOD(v.n, 4) WHEN 0 THEN 0 WHEN 1 THEN 15.90 WHEN 2 THEN 22.50 ELSE 12.90 END
            ELSE 0 END,
       CASE WHEN v.status = 'FINALIZADA' AND v.canal = 'WHATSAPP' AND MOD(v.n, 2) = 0
            THEN CONCAT('BR', LPAD(MOD(v.n * 7919, 1000000000), 9, '0'), 'BR') END,
       v.status,
       FALSE,
       @org
FROM classificada v
JOIN clientes c ON c.rn = 1 + MOD(FLOOR(POW(MOD(v.n * 37, 101) / 101, 1.6) * c.total), c.total);

-- Itens: 1 a 3 por venda, entre produtos inteiros, decants e body splash fracionado.
INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal, custoTotalSnapshot,
                        tipoItem, volumeMl, valorUnitario, nomeItem)
WITH volumesDecant (ml) AS (
    SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 5 UNION ALL SELECT 10
),
volumesBodySplash (ml) AS (
    SELECT 10 UNION ALL SELECT 15 UNION ALL SELECT 20 UNION ALL SELECT 25 UNION ALL SELECT 30
),
catalogoBase AS (
    SELECT p.idProduto, 'PRODUTO' AS tipoItem, CAST(NULL AS SIGNED) AS volumeMl,
           p.precoVenda AS valorUnitario, COALESCE(p.precoPago, 0) AS custoUnitario, p.nome AS nomeItem
    FROM Produto p
    WHERE p.Organizacao_idOrganizacao = @org AND p.status = 1 AND p.estoqueAtual > 0
    UNION ALL
    SELECT p.idProduto, 'DECANT', v.ml,
           CASE v.ml WHEN 2 THEN d.preco2ml WHEN 3 THEN d.preco3ml WHEN 5 THEN d.preco5ml ELSE d.preco10ml END,
           p.precoPago * v.ml / p.volume,
           CONCAT('Decant ', p.nome, ' ', v.ml, 'ml')
    FROM DecantsPreco d
    JOIN Produto p ON p.idProduto = d.Produto_idProduto
    CROSS JOIN volumesDecant v
    WHERE p.Organizacao_idOrganizacao = @org AND d.status = 1 AND p.status = 1
      AND p.medida = 'ML' AND p.volume >= v.ml AND p.precoPago IS NOT NULL
    UNION ALL
    SELECT p.idProduto, 'BODY_SPLASH_FRACIONADO', v.ml,
           CASE v.ml WHEN 10 THEN b.preco10ml WHEN 15 THEN b.preco15ml WHEN 20 THEN b.preco20ml
                     WHEN 25 THEN b.preco25ml ELSE b.preco30ml END,
           p.precoPago * v.ml / p.volume,
           CONCAT('Body Splash ', p.nome, ' ', v.ml, 'ml')
    FROM BodySplashPreco b
    JOIN Produto p ON p.idProduto = b.Produto_idProduto
    CROSS JOIN volumesBodySplash v
    WHERE p.Organizacao_idOrganizacao = @org AND b.status = 1 AND p.status = 1
      AND p.medida = 'ML' AND p.volume >= v.ml AND p.precoPago IS NOT NULL
),
catalogo AS (
    SELECT cb.*,
           ROW_NUMBER() OVER (ORDER BY MOD(cb.idProduto * 7 + COALESCE(cb.volumeMl, 0) * 3, 29),
                                       cb.idProduto, cb.volumeMl) AS rn,
           COUNT(*) OVER () AS total
    FROM catalogoBase cb
    WHERE cb.valorUnitario IS NOT NULL
),
posicoes (k) AS (
    SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3
),
linhas AS (
    SELECT v.idVenda, v.fkCliente, p.k,
           CASE WHEN MOD(v.idVenda + p.k, 6) = 0 THEN 2 ELSE 1 END AS quantidade
    FROM Venda v
    JOIN posicoes p ON p.k <= CASE WHEN MOD(v.idVenda * 7, 10) < 6 THEN 1
                                   WHEN MOD(v.idVenda * 7, 10) < 9 THEN 2
                                   ELSE 3 END
    WHERE v.idVenda > @vendaBase
)
SELECT c.idProduto, l.fkCliente, l.idVenda, l.quantidade,
       ROUND(c.valorUnitario * l.quantidade, 2),
       ROUND(c.custoUnitario * l.quantidade, 2),
       c.tipoItem, c.volumeMl, c.valorUnitario, c.nomeItem
FROM linhas l
JOIN catalogo c
  ON c.rn = 1 + MOD(FLOOR(POW(MOD(l.idVenda * 31 + l.k * 17, 101) / 101, 1.8) * c.total), c.total);

-- Totais seguem a regra da aplicacao: valorTotal = subtotal; desconto e frete ficam em colunas proprias.
UPDATE Venda v
JOIN (
    SELECT fkVenda, ROUND(SUM(precoTotal), 2) AS subtotal, MAX(tipoItem = 'PRODUTO') AS temProduto
    FROM ItensVenda
    WHERE fkVenda > @vendaBase
    GROUP BY fkVenda
) t ON t.fkVenda = v.idVenda
SET v.subtotal = t.subtotal,
    v.valorTotal = t.subtotal,
    v.estoqueReservado = (v.status <> 'CANCELADA' AND t.temProduto = 1);

-- Evita cliente/produto com cadastro posterior a primeira venda.
UPDATE Cliente c
JOIN (
    SELECT fkCliente, DATE(MIN(dataHoraVenda)) AS primeiraCompra
    FROM Venda
    WHERE idVenda > @vendaBase
    GROUP BY fkCliente
) t ON t.fkCliente = c.idCliente
SET c.dataCadastro = LEAST(c.dataCadastro, t.primeiraCompra);

UPDATE Produto p
JOIN (
    SELECT i.fkProduto, DATE(MIN(v.dataHoraVenda)) AS primeiraVenda
    FROM ItensVenda i
    JOIN Venda v ON v.idVenda = i.fkVenda
    WHERE v.idVenda > @vendaBase
    GROUP BY i.fkProduto
) t ON t.fkProduto = p.idProduto
SET p.dataCadastro = LEAST(p.dataCadastro, t.primeiraVenda);

COMMIT;

-- Conferencia rapida (opcional):
-- SELECT status, tipoVenda, canalVendaOnline, COUNT(*), ROUND(SUM(subtotal), 2) FROM Venda GROUP BY 1, 2, 3;
-- SELECT DATE_FORMAT(dataHoraVenda, '%Y-%m') mes, COUNT(*) FROM Venda GROUP BY mes ORDER BY mes;
