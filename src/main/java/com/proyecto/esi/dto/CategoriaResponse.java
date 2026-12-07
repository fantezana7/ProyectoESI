package com.proyecto.esi.dto;

import com.proyecto.esi.entity.Categoria;

public record CategoriaResponse(
        Integer id,
        String nombre,
        String descripcion
) {
    public static CategoriaResponse fromEntity(Categoria categoria) {
        return new CategoriaResponse(
                categoria.getId(),
                categoria.getNombre(),
                categoria.getDescripcion()
        );
    }
}
