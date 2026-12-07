package com.proyecto.esi.dto;

import java.util.List;

import com.proyecto.esi.entity.Material;

public record MaterialDetalleResponse(
        Integer id,
        String titulo,
        Integer categoriaId,
        String categoriaNombre,
        String descripcion,
        String fuente,
        String enlace,
        String tratamiento,
        String procedencia,
        List<PropuestaResponse> propuestas
) {
    public static MaterialDetalleResponse fromEntity(Material m) {
        List<PropuestaResponse> propuestas = m.getPropuestas().stream()
                .map(PropuestaResponse::fromEntity)
                .toList();
        return new MaterialDetalleResponse(
                m.getId(),
                m.getTitulo(),
                m.getCategoria().getId(),
                m.getCategoria().getNombre(),
                m.getDescripcion(),
                m.getFuente(),
                m.getEnlace(),
                m.getTratamiento(),
                m.getProcedencia(),
                propuestas
        );
    }
}
