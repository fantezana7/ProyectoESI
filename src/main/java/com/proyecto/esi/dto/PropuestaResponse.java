package com.proyecto.esi.dto;

import java.time.LocalDate;

import com.proyecto.esi.entity.EstadoPropuesta;
import com.proyecto.esi.entity.Propuesta;

public record PropuestaResponse(
        Integer id,
        String titulo,
        String origen,
        Integer categoriaId,
        String categoriaNombre,
        String autor,
        LocalDate fecha,
        String descripcion,
        String motivacion,
        EstadoPropuesta estado,
        String motivoRechazo
) {
    public static PropuestaResponse fromEntity(Propuesta p) {
        return new PropuestaResponse(
                p.getId(),
                p.getTitulo(),
                p.getOrigen(),
                p.getCategoria().getId(),
                p.getCategoria().getNombre(),
                p.getAutor(),
                p.getFecha(),
                p.getDescripcion(),
                p.getMotivacion(),
                p.getEstado(),
                p.getMotivoRechazo()
        );
    }
}
