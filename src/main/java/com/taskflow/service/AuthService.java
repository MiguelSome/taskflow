package com.taskflow.service;

import com.taskflow.dto.AuthResponse;
import com.taskflow.dto.LoginRequest;
import com.taskflow.entity.Usuario;
import com.taskflow.exception.UnauthorizedException;
import com.taskflow.repository.UsuarioRepository;
import com.taskflow.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request){
        Usuario usuario = usuarioRepository.findByEmail(request.email())
                .orElseThrow(() -> new UnauthorizedException("Credenciales inválidas"));
        if(!usuario.isActivo()) {
            throw new UnauthorizedException("Credenciales inválidas");
        }
        if (!passwordEncoder.matches(request.password(), usuario.getPasswordHash())) {
            throw new UnauthorizedException("Credenciales inválidas");
        }
        String token = jwtService.generateToken(usuario.getEmail(), usuario.getRol().getNombre());
        return new AuthResponse(token, "Bearer", usuario.getEmail(), usuario.getRol().getNombre());
    }
}
