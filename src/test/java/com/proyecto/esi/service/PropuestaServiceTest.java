package com.proyecto.esi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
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
import com.proyecto.esi.entity.Propuesta;
import com.proyecto.esi.exception.BusinessRuleException;
import com.proyecto.esi.repository.PropuestaRepository;

@ExtendWith(MockitoExtension.class)
class PropuestaServiceTest {

    @Mock
    private PropuestaRepository propuestaRepository;

    @Mock
    private CategoriaService categoriaService;

    @InjectMocks
    private PropuestaService propuestaService;

    @Test
    void crear_debeGuardarConEstadoPendiente() {
        Categoria categoria = new Categoria("Derechos", "Desc");
        categoria.setId(1);

        Propuesta propuesta = new Propuesta();
        propuesta.setTitulo("Taller ESI");

        when(propuestaRepository.existsByTitulo("Taller ESI")).thenReturn(false);
        when(categoriaService.buscarPorId(1)).thenReturn(categoria);
        when(propuestaRepository.save(any(Propuesta.class))).thenAnswer(inv -> inv.getArgument(0));

        Propuesta guardada = propuestaService.crear(propuesta, 1);

        assertEquals(EstadoPropuesta.PENDIENTE, guardada.getEstado());
        assertEquals(categoria, guardada.getCategoria());
        assertNull(guardada.getMotivoRechazo());
    }

    @Test
    void crear_conTituloDuplicado_debeLanzarExcepcion() {
        Propuesta propuesta = new Propuesta();
        propuesta.setTitulo("Duplicado");

        when(propuestaRepository.existsByTitulo("Duplicado")).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> propuestaService.crear(propuesta, 1));
    }

    @Test
    void cambiarEstado_aRechazadaSinMotivo_debeLanzarExcepcion() {
        Propuesta propuesta = new Propuesta();
        propuesta.setId(1);
        when(propuestaRepository.findById(1)).thenReturn(Optional.of(propuesta));

        assertThrows(BusinessRuleException.class,
                () -> propuestaService.cambiarEstado(1, EstadoPropuesta.RECHAZADA, "   "));
    }

    @Test
    void cambiarEstado_aAceptada_debeLimpiarMotivoRechazo() {
        Propuesta propuesta = new Propuesta();
        propuesta.setId(1);
        propuesta.setMotivoRechazo("Motivo previo");

        when(propuestaRepository.findById(1)).thenReturn(Optional.of(propuesta));
        when(propuestaRepository.save(any(Propuesta.class))).thenAnswer(inv -> inv.getArgument(0));

        Propuesta actualizada = propuestaService.cambiarEstado(1, EstadoPropuesta.ACEPTADA, null);

        assertEquals(EstadoPropuesta.ACEPTADA, actualizada.getEstado());
        assertNull(actualizada.getMotivoRechazo());
    }
}
