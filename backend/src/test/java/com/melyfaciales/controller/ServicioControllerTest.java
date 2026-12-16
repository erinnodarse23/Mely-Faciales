package com.melyfaciales.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.melyfaciales.dto.response.MicroServicioResponse;
import com.melyfaciales.dto.response.PublicacionResponse;
import com.melyfaciales.dto.response.ServicioDetalleResponse;
import com.melyfaciales.dto.response.ServicioResumenResponse;
import com.melyfaciales.dto.response.SobreMiResponse;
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
    void listaCatalogo() throws Exception {
        when(servicios.listarSobreMi()).thenReturn(new SobreMiResponse("Dir", "Frase", "foto.jpg"));
        when(servicios.listarActivos()).thenReturn(List.of(new ServicioResumenResponse(UUID.randomUUID(), "Facial", "d", "img.jpg", new BigDecimal("10.00"), true)));
        when(servicios.listarTratamientosActivos()).thenReturn(List.of(new MicroServicioResponse(UUID.randomUUID(), "Limpieza", "d", "v.mp4", 1, true)));

        mockMvc.perform(get("/api/servicios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sobreMi.direccion").value("Dir"))
                .andExpect(jsonPath("$.servicios[0].nombre").value("Facial"))
                .andExpect(jsonPath("$.tratamientos[0].nombre").value("Limpieza"));
    }

    @Test
    void detalleNoEncontradoDevuelve404() throws Exception {
        UUID id = UUID.randomUUID();
        when(servicios.obtenerDetalle(id)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/api/servicios/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void detalleConDatos() throws Exception {
        UUID id = UUID.randomUUID();
        when(servicios.obtenerDetalle(id)).thenReturn(new ServicioDetalleResponse(
                id, "Facial", "d", "img.jpg", "video.mp4", new BigDecimal("10.00"), true,
                List.of(new MicroServicioResponse(UUID.randomUUID(), "Limpieza", "d", "v.mp4", 1, true)),
                List.of(new PublicacionResponse(UUID.randomUUID(), TipoPublicacion.VIDEO, "video.mp4", "v"))));

        mockMvc.perform(get("/api/servicios/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Facial"))
                .andExpect(jsonPath("$.videoUrl").value("video.mp4"))
                .andExpect(jsonPath("$.activo").value(true));
    }
}
