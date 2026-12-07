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
import com.proyecto.esi.entity.EstadoPropuesta;
import com.proyecto.esi.entity.Material;
import com.proyecto.esi.entity.Propuesta;
import com.proyecto.esi.exception.BusinessRuleException;
import com.proyecto.esi.repository.MaterialRepository;

@ExtendWith(MockitoExtension.class)
class MaterialServiceTest {

    @Mock
    private MaterialRepository materialRepository;

    @Mock
    private CategoriaService categoriaService;

    @Mock
    private PropuestaService propuestaService;

    @InjectMocks
    private MaterialService materialService;

    @Test
    void asignarPropuesta_noAceptada_debeLanzarExcepcion() {
        Categoria cat = new Categoria("Derechos", "Desc");
        cat.setId(1);

        Material material = new Material();
        material.setId(10);
        material.setCategoria(cat);

        Propuesta propuesta = new Propuesta();
        propuesta.setId(20);
        propuesta.setCategoria(cat);
        propuesta.setEstado(EstadoPropuesta.PENDIENTE);

        when(materialRepository.findByIdWithPropuestas(10)).thenReturn(Optional.of(material));
        when(propuestaService.buscarPorId(20)).thenReturn(propuesta);

        assertThrows(BusinessRuleException.class, () -> materialService.asignarPropuesta(10, 20));
    }

    @Test
    void asignarPropuesta_distintaCategoria_debeLanzarExcepcion() {
        Categoria cat1 = new Categoria("Derechos", "Desc");
        cat1.setId(1);
        Categoria cat2 = new Categoria("Salud", "Desc");
        cat2.setId(2);

        Material material = new Material();
        material.setId(10);
        material.setCategoria(cat1);

        Propuesta propuesta = new Propuesta();
        propuesta.setId(20);
        propuesta.setCategoria(cat2);
        propuesta.setEstado(EstadoPropuesta.ACEPTADA);

        when(materialRepository.findByIdWithPropuestas(10)).thenReturn(Optional.of(material));
        when(propuestaService.buscarPorId(20)).thenReturn(propuesta);

        assertThrows(BusinessRuleException.class, () -> materialService.asignarPropuesta(10, 20));
    }

    @Test
    void asignarPropuesta_superandoTres_debeMarcarComoPrioritario() {
        Categoria cat = new Categoria("Derechos", "Desc");
        cat.setId(1);

        Material material = new Material();
        material.setId(10);
        material.setCategoria(cat);

        for (int i = 1; i <= 3; i++) {
            Propuesta previa = new Propuesta();
            previa.setId(i);
            previa.setCategoria(cat);
            previa.setEstado(EstadoPropuesta.ACEPTADA);
            material.getPropuestas().add(previa);
        }

        Propuesta cuarta = new Propuesta();
        cuarta.setId(4);
        cuarta.setCategoria(cat);
        cuarta.setEstado(EstadoPropuesta.ACEPTADA);

        when(materialRepository.findByIdWithPropuestas(10)).thenReturn(Optional.of(material));
        when(propuestaService.buscarPorId(4)).thenReturn(cuarta);
        when(materialRepository.save(any(Material.class))).thenAnswer(inv -> inv.getArgument(0));

        Material resultado = materialService.asignarPropuesta(10, 4);

        assertEquals("Es Prioritario", resultado.getTratamiento());
        assertEquals(4, resultado.getPropuestas().size());
    }
}
