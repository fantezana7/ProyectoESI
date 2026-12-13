package com.proyecto.esi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.proyecto.esi.entity.Categoria;
import com.proyecto.esi.exception.BusinessRuleException;
import com.proyecto.esi.exception.ResourceNotFoundException;
import com.proyecto.esi.repository.CategoriaRepository;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaService categoriaService;

    @Test
    void listarTodas_debeRetornarListaDeCategorias() {
        Categoria cat1 = new Categoria("Derechos", "Desc 1");
        Categoria cat2 = new Categoria("Salud", "Desc 2");
        when(categoriaRepository.findAll()).thenReturn(List.of(cat1, cat2));

        List<Categoria> resultado = categoriaService.listarTodas();

        assertEquals(2, resultado.size());
        assertEquals("Derechos", resultado.get(0).getNombre());
        verify(categoriaRepository).findAll();
    }

    @Test
    void buscarPorId_existente_debeRetornarCategoria() {
        Categoria cat = new Categoria("Derechos", "Desc");
        cat.setId(1);
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(cat));

        Categoria resultado = categoriaService.buscarPorId(1);

        assertEquals(1, resultado.getId());
        assertEquals("Derechos", resultado.getNombre());
    }

    @Test
    void buscarPorId_noExistente_debeLanzarResourceNotFoundException() {
        when(categoriaRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> categoriaService.buscarPorId(99));
    }

    @Test
    void crear_nombreNuevo_debeGuardarYRetornarCategoria() {
        Categoria nueva = new Categoria("Vínculos", "Desc");
        when(categoriaRepository.existsByNombre("Vínculos")).thenReturn(false);
        when(categoriaRepository.save(nueva)).thenReturn(nueva);

        Categoria resultado = categoriaService.crear(nueva);

        assertEquals("Vínculos", resultado.getNombre());
        verify(categoriaRepository).save(nueva);
    }

    @Test
    void crear_nombreDuplicado_debeLanzarBusinessRuleException() {
        Categoria duplicada = new Categoria("Derechos", "Desc");
        when(categoriaRepository.existsByNombre("Derechos")).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> categoriaService.crear(duplicada));
        verify(categoriaRepository, never()).save(any());
    }
}
