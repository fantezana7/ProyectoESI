package com.proyecto.esi.dto;

public record AuthResponse(
        String token,
        String email,
        String rol
) {
}
