package com.proyecto.esi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record JornadaRequest(
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 100, message = "El título no puede superar los 100 caracteres")
        String titulo,

        @NotBlank(message = "El referente institucional es obligatorio")
        @Size(max = 100, message = "El referente institucional no puede superar los 100 caracteres")
        String referenteInstitucional,

        @Size(max = 500, message = "El objetivo pedagógico no puede superar los 500 caracteres")
        String objetivoPedagogico,

        @NotNull(message = "El id de categoría es obligatorio")
        Integer categoriaId
) {
}
