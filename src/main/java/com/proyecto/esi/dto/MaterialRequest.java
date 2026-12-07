package com.proyecto.esi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MaterialRequest(
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 150, message = "El título no puede superar los 150 caracteres")
        String titulo,

        @NotNull(message = "El id de categoría es obligatorio")
        Integer categoriaId,

        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
        String descripcion,

        @NotBlank(message = "La fuente es obligatoria")
        @Size(max = 100, message = "La fuente no puede superar los 100 caracteres")
        String fuente,

        @NotBlank(message = "El enlace es obligatorio")
        @Size(max = 500, message = "El enlace no puede superar los 500 caracteres")
        String enlace,

        @Size(max = 45, message = "El tratamiento no puede superar los 45 caracteres")
        String tratamiento,

        @Size(max = 45, message = "La procedencia no puede superar los 45 caracteres")
        String procedencia
) {
}
