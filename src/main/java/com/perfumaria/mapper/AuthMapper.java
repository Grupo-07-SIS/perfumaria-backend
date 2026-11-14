package com.perfumaria.mapper;

import com.perfumaria.dto.auth.AuthTokenResponseDTO;
import com.perfumaria.dto.auth.UsuarioResumoDTO;
import com.perfumaria.model.Usuario;

public class AuthMapper {

    public static UsuarioResumoDTO toUsuarioResumoDTO(Usuario usuario) {
        UsuarioResumoDTO dto = new UsuarioResumoDTO();
        dto.setId(usuario.getIdUsuario());
        dto.setNome(usuario.getNome());
        dto.setEmail(usuario.getEmail());
        dto.setSenha(usuario.getSenha());
        dto.setStatus(usuario.getStatus());
        dto.setVersaoAutenticacao(usuario.getVersaoAutenticacao());
        dto.setEnabled(Integer.valueOf(1).equals(usuario.getStatus()));
        dto.setTipoUsuario(usuario.getTipoUsuario() != null
                ? usuario.getTipoUsuario().getFuncao()
                : null);
        dto.setIdOrganizacao(usuario.getOrganizacao() != null
            ? usuario.getOrganizacao().getIdOrganizacao()
            : null);
        dto.setDonoOrganizacao(usuario.getOrganizacao() != null && usuario.getOrganizacao().getDono() != null
            && usuario.getIdUsuario().equals(usuario.getOrganizacao().getDono().getIdUsuario()));
        return dto;
    }

    public static AuthTokenResponseDTO toAuthTokenResponseDTO(UsuarioResumoDTO usuarioResumo, String accessToken, Long expiresIn) {
        AuthTokenResponseDTO dto = new AuthTokenResponseDTO();
        dto.setAccessToken(accessToken);
        dto.setTokenType("Bearer");
        dto.setExpiresIn(expiresIn);
        dto.setUsuario(usuarioResumo);
        return dto;
    }
}
