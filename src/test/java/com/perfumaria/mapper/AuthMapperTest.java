package com.perfumaria.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;

import com.perfumaria.dto.auth.UsuarioResumoDTO;
import com.perfumaria.model.Organizacao;
import com.perfumaria.model.Usuario;

class AuthMapperTest {

    @Test
    void deveRetornarIdDaOrganizacaoVinculada() {
        Organizacao organizacao = new Organizacao();
        organizacao.setIdOrganizacao(7L);
        Usuario usuario = new Usuario();
        usuario.setOrganizacao(organizacao);

        UsuarioResumoDTO resumo = AuthMapper.toUsuarioResumoDTO(usuario);

        assertEquals(7L, resumo.getIdOrganizacao());
    }

    @Test
    void deveRetornarIdNuloQuandoUsuarioNaoTemOrganizacao() {
        UsuarioResumoDTO resumo = AuthMapper.toUsuarioResumoDTO(new Usuario());

        assertNull(resumo.getIdOrganizacao());
    }
}