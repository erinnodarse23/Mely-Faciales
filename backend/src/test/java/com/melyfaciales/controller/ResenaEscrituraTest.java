package com.melyfaciales.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.melyfaciales.domain.Administradora;
import com.melyfaciales.domain.Rol;
import com.melyfaciales.domain.Servicio;
import com.melyfaciales.repository.AdministradoraRepository;
import com.melyfaciales.repository.ResenaRepository;
import com.melyfaciales.repository.ServicioRepository;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ResenaEscrituraTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private ResenaRepository resenaRepository;

    @Autowired
    private AdministradoraRepository administradoraRepository;


    private UUID servicioId;

    @BeforeEach
    void setUp() {
        resenaRepository.deleteAll();
        servicioRepository.deleteAll();
        Servicio servicio = new Servicio("Facial prueba", "desc", "img.jpg", null, true);
        servicioId = servicioRepository.save(servicio).getId();
        if (administradoraRepository.findByUsuario("mely").isEmpty()) {
            administradoraRepository.save(new Administradora("mely", "Mely", Rol.ADMIN));
        }
    }

    @Test
    void postValidoCreaResena() throws Exception {
        MvcResult result = mockMvc.perform(multipart("/api/resenas")
                        .file(datos("Ana", servicioId, 5, "Excelente", ""))
                        .file(fotoValida())
                        .with(csrf()))
                .andExpect(status().isCreated())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        assertThat((String) JsonPath.read(content, "$.nombreClienta")).isEqualTo("Ana");
        assertThat((String) JsonPath.read(content, "$.nombreServicio")).isEqualTo("Facial prueba");
        assertThat((String) JsonPath.read(content, "$.fotoUrl")).isNotBlank();
        assertThat(result.getResponse().getHeader("Location")).isEqualTo("/api/resenas/" + JsonPath.read(content, "$.id"));
    }

    @Test
    void postSinFotoDevuelve400() throws Exception {
        mockMvc.perform(multipart("/api/resenas")
                        .file(datos("Ana", servicioId, 5, "Excelente", ""))
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void postFotoInvalidaDevuelve400() throws Exception {
        MockMultipartFile fotoMala = new MockMultipartFile("foto", "foto.png", "image/png", "no-es-imagen".getBytes());
        mockMvc.perform(multipart("/api/resenas")
                        .file(datos("Ana", servicioId, 5, "Excelente", ""))
                        .file(fotoMala)
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void postDatosInvalidosDevuelve400() throws Exception {
        mockMvc.perform(multipart("/api/resenas")
                        .file(datos("", servicioId, 6, "", ""))
                        .file(fotoValida())
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void postServicioInexistenteDevuelve404() throws Exception {
        mockMvc.perform(multipart("/api/resenas")
                        .file(datos("Ana", UUID.randomUUID(), 5, "Excelente", ""))
                        .file(fotoValida())
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void postServicioInactivoDevuelve404() throws Exception {
        Servicio inactivo = servicioRepository.save(new Servicio("Inactivo", "d", null, null, false));
        mockMvc.perform(multipart("/api/resenas")
                        .file(datos("Ana", inactivo.getId(), 5, "Excelente", ""))
                        .file(fotoValida())
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void postSinCsrfDevuelve403() throws Exception {
        mockMvc.perform(multipart("/api/resenas")
                        .file(datos("Ana", servicioId, 5, "Excelente", ""))
                        .file(fotoValida()))
                .andExpect(status().isForbidden());
    }

    @Test
    void postConHoneypotDevuelve400YNoPersiste() throws Exception {
        mockMvc.perform(multipart("/api/resenas")
                        .file(datos("Ana", servicioId, 5, "Excelente", "soy-bot"))
                        .file(fotoValida())
                        .with(csrf()))
                .andExpect(status().isBadRequest());
        assertThat(resenaRepository.count()).isZero();
    }

    @Test
    void deleteSinAutenticacionDevuelve401Json() throws Exception {
        UUID id = crearResena();
        mockMvc.perform(delete("/api/resenas/{id}", id).with(csrf()))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("No autenticado"));
        assertThat(resenaRepository.existsById(id)).isTrue();
    }

    @Test
    void deleteConUsuarioNoAdminDevuelve403Json() throws Exception {
        UUID id = crearResena();
        mockMvc.perform(delete("/api/resenas/{id}", id)
                        .with(csrf())
                        .with(user("ana").roles("USER")))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("Acceso denegado"));
        assertThat(resenaRepository.existsById(id)).isTrue();
    }

    @Test
    void deleteConAdminEliminaYDevuelve204() throws Exception {
        UUID id = crearResena();
        mockMvc.perform(delete("/api/resenas/{id}", id)
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isNoContent());
        assertThat(resenaRepository.existsById(id)).isFalse();
    }

    @Test
    void deleteInexistenteDevuelve404() throws Exception {
        mockMvc.perform(delete("/api/resenas/{id}", UUID.randomUUID())
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isNotFound());
    }

    @Test
    void getResenasSiguePublico() throws Exception {
        mockMvc.perform(get("/api/resenas")).andExpect(status().isOk());
    }

    @Test
    void getResenaPorIdPublicaDevuelveDetalleYInexistente404() throws Exception {
        UUID id = crearResena();

        mockMvc.perform(get("/api/resenas/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.nombreClienta").value("Ana"))
                .andExpect(jsonPath("$.nombreServicio").value("Facial prueba"));

        mockMvc.perform(get("/api/resenas/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("Reseña no encontrada"));
    }

    @Test
    void getCsrfEsPublicoYDevuelveToken() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/csrf"))
                .andExpect(status().isOk())
                .andReturn();
        String content = result.getResponse().getContentAsString();
        assertThat((String) JsonPath.read(content, "$.token")).isNotBlank();
    }

    private UUID crearResena() throws Exception {
        MvcResult result = mockMvc.perform(multipart("/api/resenas")
                        .file(datos("Ana", servicioId, 5, "Excelente", ""))
                        .file(fotoValida())
                        .with(csrf()))
                .andExpect(status().isCreated())
                .andReturn();
        return UUID.fromString(JsonPath.read(result.getResponse().getContentAsString(), "$.id"));
    }

    private MockMultipartFile datos(String nombre, UUID servicio, int valoracion, String comentario, String honeypot) throws Exception {
        String json = "{\"nombreClienta\":\"" + nombre + "\",\"servicioId\":\"" + servicio + "\",\"valoracion\":" + valoracion + ",\"comentario\":\"" + comentario + "\",\"honeypot\":\"" + honeypot + "\"}";
        return new MockMultipartFile("datos", "", MediaType.APPLICATION_JSON_VALUE, json.getBytes());
    }

    private MockMultipartFile fotoValida() throws Exception {
        byte[] png = Files.readAllBytes(Path.of("src/test/resources/fixtures/foto-prueba.png"));
        return new MockMultipartFile("foto", "foto.png", "image/png", png);
    }

    record Datos(String nombreClienta, UUID servicioId, int valoracion, String comentario, String honeypot) {}
}
