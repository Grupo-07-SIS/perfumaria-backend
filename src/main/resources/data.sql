-- =============================================
-- Dados iniciais para testes
-- =============================================

-- Tipos de usuário
INSERT INTO TipoUsuario (funcao) VALUES ('Admin');
INSERT INTO TipoUsuario (funcao) VALUES ('Vendedor');
INSERT INTO TipoUsuario (funcao) VALUES ('Gerente');

-- Organizações
INSERT INTO Organizacao (nome, parametroIdeal) VALUES ('Perfumaria Central', 100);

-- Usuário admin para testes (senha: admin123 → BCrypt hash)
INSERT INTO Usuario (idUsuario, nome, email, senha, fkTipoUsuario, status, fkOrganizacao)
VALUES (RANDOM_UUID(), 'Administrador', 'admin@perfumaria.com',
        '$2a$10$5BTghTYS9QyGhxWr8A3EMeiWnK0W.izDv0hHPPO8aOmfgX2BmG50O',
        1, 1, 1);

-- Categorias
INSERT INTO Categoria (nome) VALUES ('Perfume');
INSERT INTO Categoria (nome) VALUES ('Decant');
INSERT INTO Categoria (nome) VALUES ('Creme');
