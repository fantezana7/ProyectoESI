package com.proyecto.esi.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import com.proyecto.esi.controller.PropuestaController;
import com.proyecto.esi.repository.UsuarioRepository;
import com.proyecto.esi.service.JwtService;
import com.proyecto.esi.service.PropuestaService;

@WebMvcTest(PropuestaController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
@TestPropertySource(properties = "CORS_ALLOWED_ORIGINS=https://front.example, https://admin.example")
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CorsConfigurationSource corsConfigurationSource;

    @MockitoBean
    private PropuestaService propuestaService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @Test
    void corsAllowedOrigins_debeRecortarEspacios() {
        CorsConfiguration cors = corsConfigurationSource.getCorsConfiguration(
                new MockHttpServletRequest("GET", "/api/propuestas"));

        assertThat(cors).isNotNull();
        assertThat(cors.getAllowedOrigins())
                .containsExactly("https://front.example", "https://admin.example");
    }

    @Test
    void anonimo_alCrearPropuesta_debeRetornar401Json() throws Exception {
        mockMvc.perform(post("/api/propuestas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void usuario_alEliminarPropuesta_debeRetornar403() throws Exception {
        mockMvc.perform(delete("/api/propuestas/1")
                        .with(user("usuario").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void admin_alEliminarPropuesta_debeRetornar204() throws Exception {
        mockMvc.perform(delete("/api/propuestas/1")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isNoContent());
    }
}
