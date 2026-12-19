package com.proyecto.esi.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.proyecto.esi.config.JwtAuthenticationFilter;
import com.proyecto.esi.entity.Categoria;
import com.proyecto.esi.entity.Jornada;
import com.proyecto.esi.exception.BusinessRuleException;
import com.proyecto.esi.exception.ResourceNotFoundException;
import com.proyecto.esi.service.JornadaService;

@WebMvcTest(JornadaController.class)
@AutoConfigureMockMvc(addFilters = false)
class JornadaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JornadaService jornadaService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    private Jornada crearJornadaEjemplo(Integer id, String titulo) {
        Categoria cat = new Categoria("Derechos", "Desc");
        cat.setId(1);
        Jornada jornada = new Jornada();
        jornada.setId(id);
        jornada.setTitulo(titulo);
        jornada.setReferenteInstitucional("Prof. Gómez");
        jornada.setObjetivoPedagogico("Concientización");
        jornada.setCategoria(cat);
        return jornada;
    }

    @Test
    void listar_sinFiltro_debeRetornar200() throws Exception {
        Jornada j = crearJornadaEjemplo(1, "Jornada ESI 2026");
        when(jornadaService.listarTodas(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(j)));

        mockMvc.perform(get("/api/jornadas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].titulo").value("Jornada ESI 2026"));
    }

    @Test
    void listar_porCategoria_debeRetornar200() throws Exception {
        Jornada j = crearJornadaEjemplo(2, "Jornada Salud");
        when(jornadaService.listarPorCategoria(eq(1), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(j)));

        mockMvc.perform(get("/api/jornadas").param("categoriaId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(2))
                .andExpect(jsonPath("$.content[0].titulo").value("Jornada Salud"));
    }

    @Test
    void buscarPorId_inexistente_debeRetornar404() throws Exception {
        when(jornadaService.buscarPorIdConMateriales(99))
                .thenThrow(new ResourceNotFoundException("Jornada no encontrada"));

        mockMvc.perform(get("/api/jornadas/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void crear_conDatosInvalidos_debeRetornar400() throws Exception {
        mockMvc.perform(post("/api/jornadas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"\",\"referenteInstitucional\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details.titulo").exists());
    }

    @Test
    void crear_valido_debeRetornar201() throws Exception {
        Jornada guardada = crearJornadaEjemplo(10, "Nueva Jornada");
        when(jornadaService.crear(any(Jornada.class), eq(1))).thenReturn(guardada);

        String body = """
                {
                  "titulo": "Nueva Jornada",
                  "referenteInstitucional": "Prof. Gómez",
                  "objetivoPedagogico": "Concientización",
                  "categoriaId": 1
                }
                """;

        mockMvc.perform(post("/api/jornadas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.titulo").value("Nueva Jornada"));
    }

    @Test
    void asignarMaterial_distintaCategoria_debeRetornar409() throws Exception {
        when(jornadaService.asignarMaterial(1, 2))
                .thenThrow(new BusinessRuleException("El material no pertenece a la misma categoría"));

        mockMvc.perform(post("/api/jornadas/1/materiales/2"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void eliminar_debeRetornar204() throws Exception {
        doNothing().when(jornadaService).eliminar(1);

        mockMvc.perform(delete("/api/jornadas/1"))
                .andExpect(status().isNoContent());
    }
}
