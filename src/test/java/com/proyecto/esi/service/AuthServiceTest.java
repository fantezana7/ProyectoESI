package com.proyecto.esi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.proyecto.esi.dto.AuthResponse;
import com.proyecto.esi.dto.LoginRequest;
import com.proyecto.esi.dto.RegisterRequest;
import com.proyecto.esi.entity.Rol;
import com.proyecto.esi.entity.Usuario;
import com.proyecto.esi.exception.BusinessRuleException;
import com.proyecto.esi.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void registrar_usuarioNuevo_debeRetornarTokenYRolUser() {
        RegisterRequest request = new RegisterRequest("Facundo", "facu@esi.com", "123456");

        when(usuarioRepository.existsByEmail("facu@esi.com")).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("hash_seguro");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(1);
            return u;
        });
        when(jwtService.generarToken(any(Usuario.class))).thenReturn("token_jwt_prueba");

        AuthResponse response = authService.registrar(request);

        assertEquals("token_jwt_prueba", response.token());
        assertEquals("facu@esi.com", response.email());
        assertEquals("USER", response.rol());
    }

    @Test
    void registrar_emailDuplicado_debeLanzarExcepcion() {
        RegisterRequest request = new RegisterRequest("Facundo", "facu@esi.com", "123456");
        when(usuarioRepository.existsByEmail("facu@esi.com")).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> authService.registrar(request));
    }

    @Test
    void login_credencialesValidas_debeRetornarToken() {
        Usuario usuario = new Usuario("Facundo", "facu@esi.com", "hash_seguro", Rol.USER);
        LoginRequest request = new LoginRequest("facu@esi.com", "123456");

        when(usuarioRepository.findByEmail("facu@esi.com")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("123456", "hash_seguro")).thenReturn(true);
        when(jwtService.generarToken(usuario)).thenReturn("token_jwt_prueba");

        AuthResponse response = authService.login(request);

        assertEquals("token_jwt_prueba", response.token());
        assertEquals("facu@esi.com", response.email());
        assertEquals("USER", response.rol());
    }

    @Test
    void login_passwordIncorrecta_debeLanzarExcepcion() {
        Usuario usuario = new Usuario("Facundo", "facu@esi.com", "hash_seguro", Rol.USER);
        LoginRequest request = new LoginRequest("facu@esi.com", "otra_clave");

        when(usuarioRepository.findByEmail("facu@esi.com")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("otra_clave", "hash_seguro")).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> authService.login(request));
    }
}
