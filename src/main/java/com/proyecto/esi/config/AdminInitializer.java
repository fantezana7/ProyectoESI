package com.proyecto.esi.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.proyecto.esi.entity.Rol;
import com.proyecto.esi.entity.Usuario;
import com.proyecto.esi.repository.UsuarioRepository;

@Component
public class AdminInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminNombre;
    private final String adminEmail;
    private final String adminPassword;

    public AdminInitializer(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${ADMIN_NOMBRE:Administrador}") String adminNombre,
            @Value("${ADMIN_EMAIL:}") String adminEmail,
            @Value("${ADMIN_PASS:}") String adminPassword) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminNombre = adminNombre;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (adminEmail.isBlank() || adminPassword.isBlank()) {
            return;
        }

        if (usuarioRepository.existsByEmail(adminEmail)) {
            log.info("El usuario admin ya existe: {}", adminEmail);
            return;
        }

        Usuario admin = new Usuario(
                adminNombre,
                adminEmail,
                passwordEncoder.encode(adminPassword),
                Rol.ADMIN
        );
        usuarioRepository.save(admin);
        log.info("Usuario admin inicial creado: {}", adminEmail);
    }
}
