package com.proyecto.esi.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.proyecto.esi.entity.Categoria;
import com.proyecto.esi.config.JwtAuthenticationFilter;
import com.proyecto.esi.entity.EstadoPropuesta;
import com.proyecto.esi.entity.Propuesta;
import com.proyecto.esi.exception.BusinessRuleException;
import com.proyecto.esi.service.PropuestaService;

@WebMvcTest(PropuestaController.class)
@AutoConfigureMockMvc(addFilters = false)
class PropuestaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PropuestaService propuestaService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void cambiarEstado_aRechazadaSinMotivo_debeRetornar409() throws Exception {
        when(propuestaService.cambiarEstado(eq(1), eq(EstadoPropuesta.RECHAZADA), eq(null)))
                .thenThrow(new BusinessRuleException("Debe indicar un motivo de rechazo"));

        mockMvc.perform(patch("/api/propuestas/1/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"RECHAZADA\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void cambiarEstado_aAceptada_debeRetornar200() throws Exception {
        Categoria cat = new Categoria("Derechos", "Desc");
        cat.setId(1);

        Propuesta p = new Propuesta();
        p.setId(1);
        p.setTitulo("Taller");
        p.setOrigen("Docente");
        p.setCategoria(cat);
        p.setFecha(LocalDate.of(2026, 12, 1));
        p.setDescripcion("Desc");
        p.setMotivacion("Mot");
        p.setEstado(EstadoPropuesta.ACEPTADA);

        when(propuestaService.cambiarEstado(1, EstadoPropuesta.ACEPTADA, null)).thenReturn(p);

        mockMvc.perform(patch("/api/propuestas/1/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"ACEPTADA\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ACEPTADA"));
    }
}
