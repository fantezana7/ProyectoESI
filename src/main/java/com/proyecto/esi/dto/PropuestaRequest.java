package com.proyecto.esi.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PropuestaRequest(
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 150, message = "El título no puede superar los 150 caracteres")
        String titulo,

        @NotBlank(message = "El origen es obligatorio")
        @Size(max = 100, message = "El origen no puede superar los 100 caracteres")
        String origen,

        @NotNull(message = "El id de categoría es obligatorio")
        Integer categoriaId,

        @Size(max = 100, message = "El autor no puede superar los 100 caracteres")
        String autor,

        @NotNull(message = "La fecha es obligatoria")
        LocalDate fecha,

        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
        String descripcion,

        @NotBlank(message = "La motivación es obligatoria")
        @Size(max = 255, message = "La motivación no puede superar los 255 caracteres")
        String motivacion
) {
}
