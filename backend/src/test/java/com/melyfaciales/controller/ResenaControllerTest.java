package com.melyfaciales.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.melyfaciales.dto.response.ResenaResponse;
import com.melyfaciales.service.GestionResenas;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ResenaController.class)
@AutoConfigureMockMvc(addFilters = false)
class ResenaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GestionResenas resenas;

    @Test
    void listaResenas() throws Exception {
        when(resenas.listarPublicadas()).thenReturn(List.of(
                new ResenaResponse(UUID.randomUUID(), "Ana", "Ruiz", List.of("/media/fotos/1.png"), 5,
                        "Bien", Instant.parse("2026-12-01T10:00:00Z"), "Facial",
                        List.of("Facial", "Masajes"), List.of("Manual"))));

        mockMvc.perform(get("/api/resenas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombreClienta").value("Ana"))
                .andExpect(jsonPath("$[0].apellidoCliente").value("Ruiz"))
                .andExpect(jsonPath("$[0].fotoUrls[0]").value("/media/fotos/1.png"))
                .andExpect(jsonPath("$[0].nombreServicio").value("Facial"))
                .andExpect(jsonPath("$[0].servicios[0]").value("Facial"))
                .andExpect(jsonPath("$[0].servicios[1]").value("Masajes"))
                .andExpect(jsonPath("$[0].opciones[0]").value("Manual"));
    }

    @Test
    void listaVacia() throws Exception {
        when(resenas.listarPublicadas()).thenReturn(List.of());

        mockMvc.perform(get("/api/resenas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
