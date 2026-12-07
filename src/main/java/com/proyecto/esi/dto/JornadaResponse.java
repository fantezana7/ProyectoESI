package com.proyecto.esi.dto;

import com.proyecto.esi.entity.Jornada;

public record JornadaResponse(
        Integer id,
        String titulo,
        String referenteInstitucional,
        String objetivoPedagogico,
        Integer categoriaId,
        String categoriaNombre
) {
    public static JornadaResponse fromEntity(Jornada j) {
        return new JornadaResponse(
                j.getId(),
                j.getTitulo(),
                j.getReferenteInstitucional(),
                j.getObjetivoPedagogico(),
                j.getCategoria().getId(),
                j.getCategoria().getNombre()
        );
    }
}
