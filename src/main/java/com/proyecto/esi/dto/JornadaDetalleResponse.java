package com.proyecto.esi.dto;

import java.util.List;

import com.proyecto.esi.entity.Jornada;

public record JornadaDetalleResponse(
        Integer id,
        String titulo,
        String referenteInstitucional,
        String objetivoPedagogico,
        Integer categoriaId,
        String categoriaNombre,
        List<MaterialResponse> materiales
) {
    public static JornadaDetalleResponse fromEntity(Jornada j) {
        List<MaterialResponse> materiales = j.getMateriales().stream()
                .map(MaterialResponse::fromEntity)
                .toList();
        return new JornadaDetalleResponse(
                j.getId(),
                j.getTitulo(),
                j.getReferenteInstitucional(),
                j.getObjetivoPedagogico(),
                j.getCategoria().getId(),
                j.getCategoria().getNombre(),
                materiales
        );
    }
}
