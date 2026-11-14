package com.perfumaria.controller;

import com.perfumaria.dto.auth.AlterarSenhaRequestDTO;
import com.perfumaria.dto.funcionario.FuncionarioRequestDTO;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SenhaForteValidationTest {
    @ParameterizedTest
    @ValueSource(strings = {"12345", "abc", ""})
    void rejeitaSenhasCurtasNosDoisFluxos(String senha) {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            AlterarSenhaRequestDTO request = new AlterarSenhaRequestDTO();
            request.setNovaSenha(senha);
            assertFalse(factory.getValidator().validateProperty(request, "novaSenha").isEmpty());
            FuncionarioRequestDTO funcionario = new FuncionarioRequestDTO();
            funcionario.setSenha(senha);
            assertFalse(factory.getValidator().validateProperty(funcionario, "senha").isEmpty());
        }
    }

    @Test
    void aceitaSeisCaracteresERejeitaMaisDe72Bytes() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            AlterarSenhaRequestDTO request = new AlterarSenhaRequestDTO();
            request.setNovaSenha("123456");
            assertTrue(factory.getValidator().validateProperty(request, "novaSenha").isEmpty());
            request.setNovaSenha("Aa1!" + "é".repeat(35));
            assertFalse(factory.getValidator().validateProperty(request, "novaSenha").isEmpty());
            request.setNovaSenha("Aa1!".repeat(19));
            assertFalse(factory.getValidator().validateProperty(request, "novaSenha").isEmpty());
            FuncionarioRequestDTO funcionario = new FuncionarioRequestDTO();
            funcionario.setSenha("abcdef");
            assertTrue(factory.getValidator().validateProperty(funcionario, "senha").isEmpty());
            funcionario.setSenha(null);
            assertTrue(factory.getValidator().validateProperty(funcionario, "senha").isEmpty());
            assertFalse(factory.getValidator().validateProperty(funcionario, "senha", FuncionarioRequestDTO.Criacao.class).isEmpty());
        }
    }
}