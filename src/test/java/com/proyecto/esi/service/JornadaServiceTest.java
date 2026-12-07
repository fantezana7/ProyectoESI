package com.proyecto.esi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.proyecto.esi.entity.Categoria;
import com.proyecto.esi.entity.Jornada;
import com.proyecto.esi.entity.Material;
import com.proyecto.esi.exception.BusinessRuleException;
import com.proyecto.esi.repository.JornadaRepository;

@ExtendWith(MockitoExtension.class)
class JornadaServiceTest {

    @Mock
    private JornadaRepository jornadaRepository;

    @Mock
    private CategoriaService categoriaService;

    @Mock
    private MaterialService materialService;

    @InjectMocks
    private JornadaService jornadaService;

    @Test
    void asignarMaterial_distintaCategoria_debeLanzarExcepcion() {
        Categoria cat1 = new Categoria("Derechos", "Desc");
        cat1.setId(1);
        Categoria cat2 = new Categoria("Salud", "Desc");
        cat2.setId(2);

        Jornada jornada = new Jornada();
        jornada.setId(1);
        jornada.setCategoria(cat1);

        Material material = new Material();
        material.setId(2);
        material.setCategoria(cat2);

        when(jornadaRepository.findByIdWithMateriales(1)).thenReturn(Optional.of(jornada));
        when(materialService.buscarPorId(2)).thenReturn(material);

        assertThrows(BusinessRuleException.class, () -> jornadaService.asignarMaterial(1, 2));
    }

    @Test
    void asignarMaterial_mismaCategoria_debeAgregarMaterial() {
        Categoria cat = new Categoria("Derechos", "Desc");
        cat.setId(1);

        Jornada jornada = new Jornada();
        jornada.setId(1);
        jornada.setCategoria(cat);

        Material material = new Material();
        material.setId(2);
        material.setCategoria(cat);

        when(jornadaRepository.findByIdWithMateriales(1)).thenReturn(Optional.of(jornada));
        when(materialService.buscarPorId(2)).thenReturn(material);
        when(jornadaRepository.save(any(Jornada.class))).thenAnswer(inv -> inv.getArgument(0));

        Jornada resultado = jornadaService.asignarMaterial(1, 2);

        assertEquals(1, resultado.getMateriales().size());
    }
}
