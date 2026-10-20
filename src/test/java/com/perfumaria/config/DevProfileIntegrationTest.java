package com.perfumaria.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:dev-profile-tests;DB_CLOSE_DELAY=-1")
@ActiveProfiles("dev")
class DevProfileIntegrationTest {

    @Autowired
    private Environment environment;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void devePrepararH2ComDadosSemVariaveisDoRailway() {
        assertEquals("org.h2.Driver", environment.getProperty("spring.datasource.driver-class-name"));
        assertEquals("none", environment.getProperty("spring.jpa.hibernate.ddl-auto"));
        assertEquals("always", environment.getProperty("spring.sql.init.mode"));
        assertEquals("false", environment.getProperty("cookie.secure"));
        assertEquals(14, jdbc.queryForObject("SELECT COUNT(*) FROM Produto", Integer.class));
        assertEquals(4, jdbc.queryForObject("SELECT COUNT(*) FROM Usuario", Integer.class));
    }
}
