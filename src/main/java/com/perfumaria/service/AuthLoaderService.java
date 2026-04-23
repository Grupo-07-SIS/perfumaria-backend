package com.perfumaria.service;

import com.perfumaria.mapper.AuthMapper;
import com.perfumaria.model.Usuario;
import com.perfumaria.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthLoaderService implements UserDetailsService {

    @Autowired
    private UsuarioRepository authRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<Usuario> usuario = authRepository.findByEmail(username);

        if (usuario.isEmpty()) {
            throw new UsernameNotFoundException(
                    String.format("Usuário com email %s não encontrado", username));
        }

        return AuthMapper.toUsuarioResumoDTO(usuario.get());
    }
}
