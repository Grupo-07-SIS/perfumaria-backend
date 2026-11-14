package com.perfumaria.persistence;

import com.perfumaria.model.*;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Executa os mesmos INSERTs contra DDL manual e DDL gerado pelo Hibernate.
 * MySQL e opt-in e DEVE apontar somente para banco descartavel vazio.
 */
class PersistenceContractTest {
    private static final List<Class<?>> ENTITIES = List.of(
            TipoUsuario.class, Organizacao.class, Categoria.class, TipoProduto.class, Cliente.class, Usuario.class,
            CodigoRecuperacao.class, Fornecedor.class, Produto.class, DecantsPreco.class,
            BodySplashPreco.class, Venda.class, ItensVenda.class, Endereco.class,
            PerguntaSegurancaUsuario.class, RecuperacaoSenha.class, LimiteRecuperacaoSenha.class);

    @Test
    void h2SchemaManualESeed() throws Exception {
        verify("jdbc:h2:mem:contract_manual;DB_CLOSE_DELAY=-1", "sa", false, true);
    }

    @Test
    void h2SchemaHibernateESeed() throws Exception {
        verify("jdbc:h2:mem:contract_hibernate;DB_CLOSE_DELAY=-1", "sa", false, false);
    }

    @Test
    @EnabledIfSystemProperty(named = "persistence.mysql.url", matches = "jdbc:mysql:.*")
    void mysqlSchemaManualESeed() throws Exception {
        verify(System.getProperty("persistence.mysql.url"), "root", true, true);
    }

    @Test
    @EnabledIfSystemProperty(named = "persistence.mysql.url", matches = "jdbc:mysql:.*")
    void mysqlSchemaHibernateESeed() throws Exception {
        verify(System.getProperty("persistence.mysql.url"), "root", true, false);
    }

    private void verify(String url, String username, boolean mysql, boolean manual) throws Exception {
        if (mysql) {
            assertTrue(url.matches("jdbc:mysql://127\\.0\\.0\\.1:[0-9]+/perfumaria_contract"),
                    "MySQL de regressao deve ser local, descartavel e exclusivo: perfumaria_contract");
        }
        try (Connection connection = DriverManager.getConnection(url, username, "")) {
            // Nunca apagar tabelas desconhecidas: o banco de teste deve estar vazio.
            try (ResultSet tables = connection.getMetaData().getTables(
                    connection.getCatalog(), mysql ? null : "PUBLIC", "%", new String[]{"TABLE"})) {
                assertFalse(tables.next(), "Use somente um banco descartavel vazio");
            }
            if (manual) {
                ScriptUtils.executeSqlScript(connection, new ClassPathResource(mysql ? "schema.sql" : "schemah2.sql"));
            }
            Configuration configuration = new Configuration();
            ENTITIES.forEach(configuration::addAnnotatedClass);
            configuration.setProperty("hibernate.connection.url", url);
            configuration.setProperty("hibernate.connection.username", username);
            configuration.setProperty("hibernate.connection.password", "");
            configuration.setProperty("hibernate.hbm2ddl.auto", manual ? "validate" : "create-only");
            configuration.setProperty("hibernate.hbm2ddl.halt_on_error", "true");
            configuration.setProperty("hibernate.physical_naming_strategy",
                    "org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl");
            try (SessionFactory factory = configuration.buildSessionFactory()) {
                ScriptUtils.executeSqlScript(connection, new ClassPathResource(mysql ? "data.sql" : "datah2.sql"));
                verifyMetadata(connection);
                verifySeed(connection);
                verifyGeneratedIds(factory);
                verifyConstraints(connection);
            } finally {
                // Limpeza apenas das tabelas conhecidas neste banco descartavel.
                try (var statement = connection.createStatement()) {
                    statement.execute(mysql ? "SET FOREIGN_KEY_CHECKS=0" : "SET REFERENTIAL_INTEGRITY FALSE");
                    for (Class<?> entity : ENTITIES) {
                        statement.execute("DROP TABLE IF EXISTS " + entity.getSimpleName() + (mysql ? "" : " CASCADE"));
                    }
                    statement.execute(mysql ? "SET FOREIGN_KEY_CHECKS=1" : "SET REFERENTIAL_INTEGRITY TRUE");
                }
            }
        }
    }

    private void verifyMetadata(Connection connection) throws Exception {
        for (Class<?> entity : ENTITIES) {
            for (Field field : entity.getDeclaredFields()) {
                Column column = field.getAnnotation(Column.class);
                JoinColumn join = field.getAnnotation(JoinColumn.class);
                if (column == null && join == null && !field.isAnnotationPresent(Id.class)) {
                    continue;
                }
                String name = join != null ? join.name()
                        : column != null && !column.name().isEmpty() ? column.name() : field.getName();
                try (var statement = connection.createStatement();
                     var result = statement.executeQuery("SELECT " + name + " FROM " + entity.getSimpleName() + " WHERE 1=0")) {
                    var metadata = result.getMetaData();
                    if (column != null) {
                        if (!column.nullable()) {
                            assertEquals(java.sql.ResultSetMetaData.columnNoNulls, metadata.isNullable(1), name);
                        }
                        if (field.getType() == String.class) {
                            assertEquals(column.length(), metadata.getPrecision(1), name);
                        }
                        if (field.getType() == BigDecimal.class) {
                            assertEquals(column.precision(), metadata.getPrecision(1), name);
                            assertEquals(column.scale(), metadata.getScale(1), name);
                        }
                    }
                    if (join != null && !join.nullable()) {
                        assertEquals(java.sql.ResultSetMetaData.columnNoNulls, metadata.isNullable(1), name);
                    }
                    if ((column != null && column.unique()) || (join != null && join.unique())) {
                        boolean unique = false;
                        try (var indexes = connection.getMetaData().getIndexInfo(connection.getCatalog(),
                                metadata.getSchemaName(1), metadata.getTableName(1), true, false)) {
                            while (indexes.next()) {
                                if (name.equalsIgnoreCase(indexes.getString("COLUMN_NAME"))) {
                                    unique = true;
                                }
                            }
                        }
                        assertTrue(unique, entity.getSimpleName() + "." + name + " deve ser UNIQUE");
                    }
                    var defaultValue = field.getAnnotation(org.hibernate.annotations.ColumnDefault.class);
                    if (defaultValue != null || field.getType() == UUID.class && field.isAnnotationPresent(Id.class)) {
                        try (var defaults = connection.prepareStatement(
                                "SELECT COLUMN_DEFAULT FROM information_schema.COLUMNS " +
                                        "WHERE UPPER(TABLE_NAME)=UPPER(?) AND UPPER(COLUMN_NAME)=UPPER(?) " +
                                        "AND TABLE_SCHEMA=?")) {
                            defaults.setString(1, entity.getSimpleName());
                            defaults.setString(2, name);
                            defaults.setString(3, connection.getMetaData().getDatabaseProductName().equals("H2")
                                    ? "PUBLIC" : connection.getCatalog());
                            try (var values = defaults.executeQuery()) {
                                assertTrue(values.next(), name);
                                if (defaultValue == null) {
                                    assertNull(values.getString(1), "UUID e gerado no Hibernate, nao no banco");
                                } else {
                                    assertEquals(normalizeDefault(defaultValue.value()),
                                            normalizeDefault(values.getString(1)), entity.getSimpleName() + "." + name);
                                }
                            }
                        }
                    }
                    if (field.isAnnotationPresent(Id.class)) {
                        if (entity == LimiteRecuperacaoSenha.class) {
                            assertFalse(metadata.isAutoIncrement(1), "Chave HMAC/escopo e atribuida pela aplicacao");
                            continue;
                        }
                        assertNotNull(field.getAnnotation(GeneratedValue.class), entity.getSimpleName());
                        assertEquals(field.getType() == Long.class, metadata.isAutoIncrement(1), name);
                        if (field.getType() == Long.class) {
                            assertEquals(java.sql.Types.BIGINT, metadata.getColumnType(1), name);
                        }
                    }
                }
            }
        }
    }

    private void verifySeed(Connection connection) throws SQLException {
        assertEquals(2, scalar(connection, "SELECT COUNT(*) FROM TipoUsuario"));
        assertEquals(1, scalar(connection, "SELECT COUNT(*) FROM TipoUsuario WHERE idTipoUsuario=1 AND funcao='Admin'"));
        assertEquals(1, scalar(connection, "SELECT COUNT(*) FROM TipoUsuario WHERE idTipoUsuario=2 AND funcao='Funcionario'"));
        assertEquals(4, scalar(connection, "SELECT COUNT(*) FROM Usuario WHERE status=1"));
        assertEquals(4, scalar(connection, "SELECT COUNT(*) FROM Categoria"));
        assertEquals(4, scalar(connection, "SELECT COUNT(*) FROM Categoria WHERE nome IN ('Amadeirados','Ambarados','Cítricos','Florais')"));
        assertEquals(3, scalar(connection, "SELECT COUNT(*) FROM TipoProduto"));
        assertEquals(3, scalar(connection, "SELECT COUNT(*) FROM TipoProduto WHERE codigo IN ('PERFUME','BODY_SPLASH','OUTRO')"));
        assertEquals(1, scalar(connection, "SELECT COUNT(*) FROM Fornecedor"));
        assertEquals(4, scalar(connection, "SELECT COUNT(*) FROM Endereco"));
        assertEquals(0, scalar(connection, "SELECT COUNT(*) FROM CodigoRecuperacao"));
        assertEquals(1, scalar(connection, "SELECT COUNT(*) FROM Organizacao o JOIN Usuario u ON o.fkDono=u.idUsuario AND u.fkOrganizacao=o.idOrganizacao"));
        assertEquals(3, scalar(connection, "SELECT COUNT(*) FROM Cliente WHERE fkOrganizacao IS NOT NULL"));
        assertEquals(14, scalar(connection, "SELECT COUNT(*) FROM Produto WHERE status=1"));
        assertEquals(8, scalar(connection, "SELECT COUNT(*) FROM Produto p JOIN TipoProduto t ON t.idTipoProduto=p.fkTipoProduto WHERE t.codigo='PERFUME'"));
        assertEquals(5, scalar(connection, "SELECT COUNT(*) FROM Produto p JOIN TipoProduto t ON t.idTipoProduto=p.fkTipoProduto WHERE t.codigo='BODY_SPLASH'"));
        assertEquals(3, scalar(connection, "SELECT COUNT(*) FROM DecantsPreco WHERE status=1"));
        assertEquals(3, scalar(connection, "SELECT COUNT(*) FROM BodySplashPreco WHERE status=1"));
        assertEquals(0, scalar(connection, "SELECT COUNT(*) FROM DecantsPreco d JOIN Produto p ON p.idProduto=d.Produto_idProduto JOIN TipoProduto t ON t.idTipoProduto=p.fkTipoProduto WHERE t.codigo <> 'PERFUME'"));
        assertEquals(0, scalar(connection, "SELECT COUNT(*) FROM BodySplashPreco b JOIN Produto p ON p.idProduto=b.Produto_idProduto JOIN TipoProduto t ON t.idTipoProduto=p.fkTipoProduto WHERE t.codigo <> 'BODY_SPLASH'"));
        assertEquals(0, scalar(connection, "SELECT COUNT(*) FROM Venda"));
    }

    private String normalizeDefault(String value) {
        if (value == null) return null;
        return value.toLowerCase(java.util.Locale.ROOT).replace("b'0'", "0")
                .replace("'", "").replace("false", "0");
    }

    private void verifyGeneratedIds(SessionFactory factory) {
        try (var session = factory.openSession()) {
            var transaction = session.beginTransaction();
            TipoUsuario tipo = new TipoUsuario();
            tipo.setFuncao("Perfil regressao");
            session.persist(tipo);
            session.flush();
            assertTrue(tipo.getIdTipoUsuario() > 2, "A identidade deve avancar apos os IDs explicitos do seed");
            Usuario usuario = session.createQuery("from Usuario where email = :email", Usuario.class)
                    .setParameter("email", "admin@perfumaria.com").getSingleResult();
            Organizacao org = new Organizacao();
            org.setNome("Organizacao regressao");
            Categoria categoria = new Categoria();
            categoria.setNome("Categoria regressao");
            TipoProduto tipoProduto = session.find(TipoProduto.class, 1L);
            Usuario novoUsuario = new Usuario();
            novoUsuario.setNome("Usuario regressao");
            novoUsuario.setEmail("regressao@local.test");
            novoUsuario.setSenha(usuario.getSenha());
            novoUsuario.setStatus(1);
            novoUsuario.setTipoUsuario(tipo);
            novoUsuario.setOrganizacao(org);
            Cliente cliente = new Cliente();
            cliente.setNome("Cliente regressao");
            cliente.setEmail("cliente-regressao@local.test");
            cliente.setDataCadastro(java.time.LocalDate.of(2026, 1, 1));
            cliente.setStatus(1);
            cliente.setOrganizacao(org);
            Fornecedor fornecedor = new Fornecedor();
            fornecedor.setNome("Fornecedor regressao");
            fornecedor.setCnpj("00000000000001");
            fornecedor.setOrganizacao(org);
            Produto produto = new Produto();
            produto.setNome("Produto regressao");
            produto.setPrecoVenda(10.0);
            produto.setDataCadastro(java.time.LocalDate.of(2026, 1, 1));
            produto.setStatus(1);
            produto.setEstoqueAtual(1);
            produto.setCategoria(categoria);
            produto.setTipoProduto(tipoProduto);
            produto.setOrganizacao(org);
            DecantsPreco decant = new DecantsPreco();
            decant.setPerfume(produto);
            decant.setPreco2ml(new BigDecimal("99999999.99"));
            BodySplashPreco body = new BodySplashPreco();
            body.setProduto(produto);
            body.setPreco10ml(new BigDecimal("0.01"));
            Venda venda = new Venda();
            venda.setCliente(cliente);
            venda.setOrganizacao(org);
            venda.setDataHoraVenda(java.time.LocalDateTime.of(2026, 1, 1, 10, 0));
            venda.setValorTotal(10.0);
            venda.setTipoVenda(TipoVenda.PRESENCIAL);
            venda.setStatus(StatusVenda.FINALIZADA);
            ItensVenda item = new ItensVenda();
            item.setVenda(venda);
            item.setCliente(cliente);
            item.setProduto(produto);
            item.setQuantidade(1);
            item.setPrecoTotal(10.0);
            item.setCustoTotalSnapshot(5.0);
            Endereco endereco = new Endereco();
            endereco.setCliente(cliente);
            endereco.setUf("SP");
            CodigoRecuperacao codigo = new CodigoRecuperacao();
            codigo.setCodigo(123456);
            codigo.setUsuario(novoUsuario);
            List<Object> inserted = List.of(org, categoria, novoUsuario, cliente, fornecedor, produto,
                    decant, body, venda, item, endereco, codigo);
            inserted.forEach(session::persist);
            org.setDono(novoUsuario);
            session.flush();
            session.clear();
            // Todos os 13 IDs sao gerados e recarregaveis, inclusive UUID BINARY(16).
            for (Object entity : inserted) {
                Field id = java.util.Arrays.stream(entity.getClass().getDeclaredFields())
                        .filter(field -> field.isAnnotationPresent(Id.class)).findFirst().orElseThrow();
                id.setAccessible(true);
                Object value;
                try {
                    value = id.get(entity);
                } catch (IllegalAccessException exception) {
                    throw new AssertionError(exception);
                }
                assertNotNull(value, entity.getClass().getSimpleName());
                if (value instanceof Long number) {
                    assertTrue(number > 0, entity.getClass().getSimpleName());
                }
                assertNotNull(session.find(entity.getClass(), value), entity.getClass().getSimpleName());
            }
            assertNotNull(session.find(TipoUsuario.class, tipo.getIdTipoUsuario()));
            assertEquals(novoUsuario.getIdUsuario(), session.find(Organizacao.class, org.getIdOrganizacao()).getDono().getIdUsuario());
            assertEquals(1, session.find(CodigoRecuperacao.class, codigo.getIdCodigoRecuperacao()).getStatus());
            assertEquals(new BigDecimal("99999999.99"), session.find(DecantsPreco.class, decant.getId()).getPreco2ml());
            assertEquals(new BigDecimal("0.01"), session.find(BodySplashPreco.class, body.getId()).getPreco10ml());
            transaction.rollback();
        }
    }

    private void verifyConstraints(Connection connection) throws SQLException {
        connection.setAutoCommit(false);
        try (var statement = connection.createStatement()) {
            statement.executeUpdate("INSERT INTO TipoUsuario(funcao) VALUES ('SQL regressao')");
            assertThrows(SQLException.class, () -> statement.executeUpdate("INSERT INTO TipoUsuario(funcao) VALUES ('Admin')"));
            assertThrows(SQLException.class, () -> statement.executeUpdate(
                    "INSERT INTO Cliente(nome,dataCadastro,email) VALUES ('Invalido','2026-01-01','invalid@local.test')"));
            assertThrows(SQLException.class, () -> statement.executeUpdate(
                    "INSERT INTO DecantsPreco(Produto_idProduto) SELECT Produto_idProduto FROM DecantsPreco LIMIT 1"));
            assertThrows(SQLException.class, () -> statement.executeUpdate(
                    "INSERT INTO BodySplashPreco(Produto_idProduto) VALUES (999999)"));
            assertThrows(SQLException.class, () -> statement.executeUpdate("INSERT INTO Endereco(uf) VALUES ('XX')"));
            assertThrows(SQLException.class, () -> statement.executeUpdate(
                    "INSERT INTO CodigoRecuperacao(codigo,fkUsuario,status) SELECT 333333,idUsuario,NULL FROM Usuario LIMIT 1"));
            assertThrows(SQLException.class, () -> statement.executeUpdate(
                    "INSERT INTO Venda(fkCliente,dataHoraVenda,tipoVenda,fkOrganizacao) " +
                            "SELECT idCliente,CURRENT_TIMESTAMP,'ONLINE',fkOrganizacao FROM Cliente LIMIT 1"));
            statement.executeUpdate("INSERT INTO CodigoRecuperacao(codigo,fkUsuario) SELECT 654321,idUsuario FROM Usuario LIMIT 1");
            assertEquals(1, scalar(connection, "SELECT status FROM CodigoRecuperacao WHERE codigo=654321"));
            // Um produto novo permite testar os defaults sem colisao com a relacao 1:1 do seed.
                statement.executeUpdate("INSERT INTO Produto(nome,precoVenda,dataCadastro,fkCategoria,fkTipoProduto,Organizacao_idOrganizacao) " +
                    "SELECT 'Defaults regressao',1,'2026-01-01',c.idCategoria,1,o.idOrganizacao FROM Categoria c CROSS JOIN Organizacao o LIMIT 1");
            assertEquals(1, scalar(connection, "SELECT status FROM Produto WHERE nome='Defaults regressao'"));
            assertEquals(0, scalar(connection, "SELECT estoqueAtual FROM Produto WHERE nome='Defaults regressao'"));
            assertThrows(SQLException.class, () -> statement.executeUpdate(
                    "INSERT INTO DecantsPreco(Produto_idProduto,preco2ml) " +
                            "SELECT idProduto,100000000.00 FROM Produto WHERE nome='Defaults regressao'"));
            statement.executeUpdate("INSERT INTO BodySplashPreco(Produto_idProduto) SELECT idProduto FROM Produto WHERE nome='Defaults regressao'");
            statement.executeUpdate("INSERT INTO DecantsPreco(Produto_idProduto) SELECT idProduto FROM Produto WHERE nome='Defaults regressao'");
            assertEquals(4, scalar(connection, "SELECT COUNT(*) FROM DecantsPreco WHERE status=1"));
            assertEquals(4, scalar(connection, "SELECT COUNT(*) FROM BodySplashPreco WHERE status=1"));
            statement.executeUpdate("INSERT INTO Venda(fkCliente,dataHoraVenda,tipoVenda,fkOrganizacao) " +
                    "SELECT idCliente,CURRENT_TIMESTAMP,'PRESENCIAL',fkOrganizacao FROM Cliente LIMIT 1");
            assertEquals(0, scalar(connection, "SELECT valorTotal FROM Venda"));
            assertEquals(0, scalar(connection, "SELECT estoqueReservado FROM Venda"));
            assertEquals(1, scalar(connection, "SELECT COUNT(*) FROM Venda WHERE status='PENDENTE'"));
            assertThrows(SQLException.class, () -> statement.executeUpdate(
                    "INSERT INTO ItensVenda(fkProduto,fkCliente,fkVenda,precoTotal) " +
                            "SELECT p.idProduto,v.fkCliente,v.idVenda,1 FROM Produto p CROSS JOIN Venda v LIMIT 1"));
        } finally {
            connection.rollback();
            connection.setAutoCommit(true);
        }
    }

    private int scalar(Connection connection, String sql) throws SQLException {
        try (var statement = connection.createStatement(); var result = statement.executeQuery(sql)) {
            assertTrue(result.next(), sql);
            return result.getInt(1);
        }
    }
}
