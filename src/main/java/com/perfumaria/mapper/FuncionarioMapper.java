package com.perfumaria.mapper;

import com.perfumaria.dto.funcionario.FuncionarioRequestDTO;
import com.perfumaria.dto.funcionario.FuncionarioResponseDTO;
import com.perfumaria.model.Organizacao;
import com.perfumaria.model.TipoUsuario;
import com.perfumaria.model.Usuario;

public class FuncionarioMapper {

    public static Usuario toEntity(FuncionarioRequestDTO request, TipoUsuario tipoUsuario, Organizacao organizacao, String senhaCriptografada) {
        Usuario usuario = new Usuario();
        usuario.setNome(request.getNome());
        usuario.setEmail(request.getEmail());
        usuario.setSenha(senhaCriptografada);
        usuario.setTipoUsuario(tipoUsuario);
        usuario.setOrganizacao(organizacao);
        usuario.setStatus(1);
        return usuario;
    }

    public static FuncionarioResponseDTO toResponseDTO(Usuario usuario) {
        FuncionarioResponseDTO dto = new FuncionarioResponseDTO();
        dto.setId(usuario.getIdUsuario());
        dto.setNome(usuario.getNome());
        dto.setEmail(usuario.getEmail());
        Organizacao organizacao = usuario.getOrganizacao();
        dto.setDonoOrganizacao(organizacao != null && organizacao.getDono() != null
            && usuario.getIdUsuario().equals(organizacao.getDono().getIdUsuario()));
        dto.setFkTipoUsuario(usuario.getTipoUsuario() != null
                ? usuario.getTipoUsuario().getIdTipoUsuario()
                : null);
        dto.setTipoUsuarioNome(usuario.getTipoUsuario() != null
                ? usuario.getTipoUsuario().getFuncao()
                : null);
        return dto;
    }

    public static void updateEntity(Usuario usuario, FuncionarioRequestDTO request, TipoUsuario tipoUsuario, Organizacao organizacao, String senhaCriptografada) {
        usuario.setNome(request.getNome());
        usuario.setEmail(request.getEmail());
        usuario.setTipoUsuario(tipoUsuario);
        usuario.setOrganizacao(organizacao);
        if (senhaCriptografada != null) {
            usuario.setSenha(senhaCriptografada);
        }
    }
}
