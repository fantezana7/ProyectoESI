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
import com.proyecto.esi.entity.Material;
import com.proyecto.esi.exception.BusinessRuleException;
import com.proyecto.esi.exception.ResourceNotFoundException;
import com.proyecto.esi.service.MaterialService;

@WebMvcTest(MaterialController.class)
@AutoConfigureMockMvc(addFilters = false)
class MaterialControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MaterialService materialService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    private Material crearMaterialEjemplo(Integer id, String titulo) {
        Categoria cat = new Categoria("Derechos", "Desc");
        cat.setId(1);
        Material material = new Material();
        material.setId(id);
        material.setTitulo(titulo);
        material.setDescripcion("Descripción del material");
        material.setFuente("Ministerio");
        material.setEnlace("https://ejemplo.com/material");
        material.setCategoria(cat);
        return material;
    }

    @Test
    void listar_sinFiltro_debeRetornar200() throws Exception {
        Material m = crearMaterialEjemplo(1, "Guía ESI");
        when(materialService.listarTodos(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(m)));

        mockMvc.perform(get("/api/materiales"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].titulo").value("Guía ESI"));
    }

    @Test
    void listar_porCategoria_debeRetornar200() throws Exception {
        Material m = crearMaterialEjemplo(2, "Taller");
        when(materialService.listarPorCategoria(eq(1), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(m)));

        mockMvc.perform(get("/api/materiales").param("categoriaId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(2))
                .andExpect(jsonPath("$.content[0].titulo").value("Taller"));
    }

    @Test
    void buscarPorId_inexistente_debeRetornar404() throws Exception {
        when(materialService.buscarPorIdConPropuestas(99))
                .thenThrow(new ResourceNotFoundException("Material no encontrado"));

        mockMvc.perform(get("/api/materiales/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void crear_conDatosInvalidos_debeRetornar400() throws Exception {
        mockMvc.perform(post("/api/materiales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"\",\"descripcion\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details.titulo").exists());
    }

    @Test
    void crear_valido_debeRetornar201() throws Exception {
        Material guardado = crearMaterialEjemplo(10, "Nuevo Material");
        when(materialService.crear(any(Material.class), eq(1))).thenReturn(guardado);

        String body = """
                {
                  "titulo": "Nuevo Material",
                  "categoriaId": 1,
                  "descripcion": "Descripción del material",
                  "fuente": "Ministerio",
                  "enlace": "https://ejemplo.com/material"
                }
                """;

        mockMvc.perform(post("/api/materiales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.titulo").value("Nuevo Material"));
    }

    @Test
    void asignarPropuesta_reglaInvalida_debeRetornar409() throws Exception {
        when(materialService.asignarPropuesta(1, 2))
                .thenThrow(new BusinessRuleException("La propuesta debe estar aceptada"));

        mockMvc.perform(post("/api/materiales/1/propuestas/2"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void eliminar_debeRetornar204() throws Exception {
        doNothing().when(materialService).eliminar(1);

        mockMvc.perform(delete("/api/materiales/1"))
                .andExpect(status().isNoContent());
    }
}
