package com.proyecto.esi.dto;

import com.proyecto.esi.entity.EstadoPropuesta;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CambioEstadoRequest(
        @NotNull(message = "El nuevo estado es obligatorio")
        EstadoPropuesta estado,

        @Size(max = 200, message = "El motivo de rechazo no puede superar los 200 caracteres")
        String motivoRechazo
) {
}
