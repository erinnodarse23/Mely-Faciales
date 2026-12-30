package com.melyfaciales.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.melyfaciales.dto.response.OpcionResponse;
import com.melyfaciales.dto.response.PublicacionResponse;
import com.melyfaciales.dto.response.ServicioDetalleResponse;
import com.melyfaciales.dto.response.ServicioResumenResponse;
import com.melyfaciales.domain.TipoPublicacion;
import com.melyfaciales.service.GestionServicios;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

@WebMvcTest(ServicioController.class)
@AutoConfigureMockMvc(addFilters = false)
class ServicioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GestionServicios servicios;

    @Test
    void listaServiciosActivosComoArreglo() throws Exception {
        when(servicios.listarActivos()).thenReturn(List.of(new ServicioResumenResponse(
                UUID.randomUUID(), "Facial", "d", "Incluye", new BigDecimal("10.00"),
                "img.jpg", "video.mp4", 0, true,
                List.of(new OpcionResponse(UUID.randomUUID(), "Limpieza", "d", "i", 0, true,
                        null, List.of())),
                List.of("/media/fotos/1.png"))));

        mockMvc.perform(get("/api/servicios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Facial"))
                .andExpect(jsonPath("$[0].incluye").value("Incluye"))
                .andExpect(jsonPath("$[0].fotoUrls[0]").value("/media/fotos/1.png"))
                .andExpect(jsonPath("$[0].opciones[0].nombre").value("Limpieza"))
                .andExpect(jsonPath("$[1]").doesNotExist())
                .andExpect(jsonPath("$[0].sobreMi").doesNotExist())
                .andExpect(jsonPath("$[0].tratamientos").doesNotExist());
    }

    @Test
    void detalleNoEncontradoDevuelve404() throws Exception {
        UUID id = UUID.randomUUID();
        when(servicios.obtenerDetalle(id)).thenThrow(
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado"));

        mockMvc.perform(get("/api/servicios/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Servicio no encontrado"));
    }

    @Test
    void detalleConDatos() throws Exception {
        UUID id = UUID.randomUUID();
        when(servicios.obtenerDetalle(id)).thenReturn(new ServicioDetalleResponse(
                id, "Facial", "d", "Incluye", new BigDecimal("10.00"), "img.jpg", "video.mp4",
                1, true,
                List.of(new OpcionResponse(UUID.randomUUID(), "Limpieza", "d", "i", 0, true,
                        null, List.of())),
                List.of(new PublicacionResponse(UUID.randomUUID(), TipoPublicacion.VIDEO, "videos/x.mp4", "d")),
                List.of()));

        mockMvc.perform(get("/api/servicios/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Facial"))
                .andExpect(jsonPath("$.videoUrl").value("video.mp4"))
                .andExpect(jsonPath("$.incluye").value("Incluye"))
                .andExpect(jsonPath("$.opciones[0].nombre").value("Limpieza"))
                .andExpect(jsonPath("$.activo").value(true));
    }
}
