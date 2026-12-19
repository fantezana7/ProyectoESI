package com.proyecto.esi.service;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.esi.dto.AuthResponse;
import com.proyecto.esi.dto.LoginRequest;
import com.proyecto.esi.dto.RegisterRequest;
import com.proyecto.esi.entity.Rol;
import com.proyecto.esi.entity.Usuario;
import com.proyecto.esi.exception.BusinessRuleException;
import com.proyecto.esi.repository.UsuarioRepository;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse registrar(RegisterRequest request) {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new BusinessRuleException("Ya existe un usuario registrado con el email: " + request.email());
        }

        Usuario usuario = new Usuario(
                request.nombre(),
                request.email(),
                passwordEncoder.encode(request.password()),
                Rol.USER
        );

        Usuario guardado = usuarioRepository.save(usuario);
        String token = jwtService.generarToken(guardado);
        return new AuthResponse(token, guardado.getEmail(), guardado.getRol().name());
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(request.email())
                .orElseThrow(() -> new BadCredentialsException("Email o contraseña inválidos"));

        if (!passwordEncoder.matches(request.password(), usuario.getPassword())) {
            throw new BadCredentialsException("Email o contraseña inválidos");
        }

        String token = jwtService.generarToken(usuario);
        return new AuthResponse(token, usuario.getEmail(), usuario.getRol().name());
    }
}
