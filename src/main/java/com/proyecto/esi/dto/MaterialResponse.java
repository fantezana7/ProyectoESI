package com.proyecto.esi.dto;

import com.proyecto.esi.entity.Material;

public record MaterialResponse(
        Integer id,
        String titulo,
        Integer categoriaId,
        String categoriaNombre,
        String descripcion,
        String fuente,
        String enlace,
        String tratamiento,
        String procedencia
) {
    public static MaterialResponse fromEntity(Material m) {
        return new MaterialResponse(
                m.getId(),
                m.getTitulo(),
                m.getCategoria().getId(),
                m.getCategoria().getNombre(),
                m.getDescripcion(),
                m.getFuente(),
                m.getEnlace(),
                m.getTratamiento(),
                m.getProcedencia()
        );
    }
}
