package com.perfumaria.service;

import com.perfumaria.config.GerenciadorTokenJwt;
import com.perfumaria.dto.auth.AuthTokenResponseDTO;
import com.perfumaria.dto.auth.UsuarioResumoDTO;
import com.perfumaria.model.Usuario;
import com.perfumaria.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService {

  @Autowired
  private PasswordEncoder passwordEncoder;

  @Autowired
  private UsuarioRepository usuarioRepository;

  @Autowired
  private GerenciadorTokenJwt gerenciadorTokenJwt;

  @Autowired
  private AuthenticationManager authenticationManager;

  @Value("${jwt.validity}")
  private long jwtValidity;

  public void criar(Usuario novoUsuario) {
    String senhaCriptografada = passwordEncoder.encode(novoUsuario.getSenha());
    novoUsuario.setSenha(senhaCriptografada);
    this.usuarioRepository.save(novoUsuario);
  }

  public AuthTokenResponseDTO autenticar(String email, String senha) {

    final UsernamePasswordAuthenticationToken credentials =
            new UsernamePasswordAuthenticationToken(email, senha);

    final Authentication authentication = this.authenticationManager.authenticate(credentials);

    Usuario usuarioAutenticado =
            usuarioRepository.findByEmail(email)
                    .orElseThrow(
                            () -> new ResponseStatusException(404, "Email do usuário não cadastrado", null)
                    );

    SecurityContextHolder.getContext().setAuthentication(authentication);

    final String token = gerenciadorTokenJwt.generateToken(authentication);

    UsuarioResumoDTO resumo = new UsuarioResumoDTO();
    resumo.setId(usuarioAutenticado.getIdUsuario());
    resumo.setNome(usuarioAutenticado.getNome());
    resumo.setEmail(usuarioAutenticado.getEmail());
    if (usuarioAutenticado.getTipoUsuario() != null) {
      resumo.setTipoUsuario(usuarioAutenticado.getTipoUsuario().getFuncao());
    }

    AuthTokenResponseDTO response = new AuthTokenResponseDTO();
    response.setAccessToken(token);
    response.setTokenType("Bearer");
    response.setExpiresIn(jwtValidity);
    response.setUsuario(resumo);

    return response;
  }
}