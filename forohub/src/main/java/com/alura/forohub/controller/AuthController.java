package com.alura.forohub.controller;

import com.alura.forohub.dto.AuthRequest;
import com.alura.forohub.dto.AuthResponse;
import com.alura.forohub.modelo.Usuario;
import com.alura.forohub.security.JwtService;
import com.alura.forohub.security.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private TokenService tokenService;

    @PostMapping
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest authRequest) {
        try {
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(authRequest.getLogin(), authRequest.getPassword());

            authenticationManager.authenticate(authToken);

            Usuario usuario = (Usuario) userDetailsService.loadUserByUsername(authRequest.getLogin());
            String jwt = tokenService.generarToken(usuario);

            return ResponseEntity.ok(new AuthResponse(jwt));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(401).body(new AuthResponse("Error: " + e.getMessage()));
        }
    }


}

