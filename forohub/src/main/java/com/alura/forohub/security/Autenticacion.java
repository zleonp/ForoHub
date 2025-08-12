package com.alura.forohub.security;

import com.alura.forohub.modelo.Usuario;
import com.alura.forohub.modelo.UsuarioRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class Autenticacion implements UserDetailsService {

    private final UsuarioRepository repository;

    public Autenticacion(UsuarioRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return repository.findByLogin(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }
}


