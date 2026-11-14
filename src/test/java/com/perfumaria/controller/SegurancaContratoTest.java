package com.perfumaria.controller;

import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class SegurancaContratoTest {
    @Test
    void openApiValidoComReferencesResolvidasETodosOsPathsExatos() throws Exception {
        Map<String, Object> doc;
        try (var input = Files.newInputStream(Path.of("openapi/perfumaria-api.yaml"))) { doc = new Yaml().load(input); }
        validarRefs(doc, doc);
        Map<?, ?> paths = (Map<?, ?>) doc.get("paths");
        assertTrue(paths.containsKey("/usuarios/me/perguntas-seguranca/status"));
        assertTrue(paths.containsKey("/usuarios/me/perguntas-seguranca"));
        assertTrue(((Map<?, ?>) paths.get("/usuarios/me/perguntas-seguranca")).containsKey("put"));
        assertTrue(paths.containsKey("/auth/csrf"));
        for (String etapa : List.of("iniciar", "verificar", "redefinir"))
            assertTrue(((Map<?, ?>) paths.get("/auth/recuperacao-senha/" + etapa)).containsKey("post"));
        String migration = Files.readString(Path.of("docs/migracao-perguntas-seguranca.sql"));
        // Sem comandos destrutivos (comentários não contam).
        String commands = migration.replaceAll("(?m)--.*$", "");
        assertFalse(commands.toUpperCase(Locale.ROOT).contains("DROP "));
        assertTrue(commands.contains("fkUsuario BINARY(16)"));
        assertTrue(commands.contains("REFERENCES Usuario(idUsuario) ON DELETE CASCADE"));
    }
    private void validarRefs(Object node, Map<String, Object> doc) {
        if (node instanceof Map<?, ?> map) {
            Object ref = map.get("$ref");
            if (ref instanceof String path && path.startsWith("#/")) {
                Object target = doc;
                for (String segment : path.substring(2).split("/")) {
                    assertInstanceOf(Map.class, target, path); target = ((Map<?, ?>) target).get(segment);
                    assertNotNull(target, "Referência OpenAPI não resolvida: " + path);
                }
            }
            map.values().forEach(value -> validarRefs(value, doc));
        } else if (node instanceof List<?> list) list.forEach(value -> validarRefs(value, doc));
    }
}