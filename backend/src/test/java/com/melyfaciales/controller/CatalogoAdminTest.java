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
import com.melyfaciales.domain.MicroServicio;
import com.melyfaciales.domain.Servicio;
import com.melyfaciales.repository.MicroServicioRepository;
import com.melyfaciales.repository.ServicioRepository;
import com.melyfaciales.repository.SobreMiRepository;
import java.math.BigDecimal;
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
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class CatalogoAdminTest {

    static Path tempDir;

    @DynamicPropertySource
    static void propiedades(DynamicPropertyRegistry registry) throws Exception {
        tempDir = Files.createTempDirectory("mely-media-test");
        registry.add("mely.media.dir", () -> tempDir.toString());
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private MicroServicioRepository microServicioRepository;

    @Autowired
    private SobreMiRepository sobreMiRepository;

    @BeforeEach
    void limpiar() {
        servicioRepository.deleteAll();
        microServicioRepository.deleteAll();
        sobreMiRepository.deleteAll();
    }

    @Test
    void crearServicioComoAdminDevuelve201() throws Exception {
        UUID microId = microServicioRepository.save(new MicroServicio("Limpieza", "desc", "videos/v.mp4", 1, true)).getId();
        String datos = """
                {"nombre":"Facial premium","descripcion":"Desc","precio":25.50,"activo":true,"microservicioIds":["%s"]}
                """.formatted(microId);

        String body = mockMvc.perform(multipart("/api/servicios")
                        .file(datosJson(datos))
                        .file(imagen("foto.png"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Facial premium"))
                .andExpect(jsonPath("$.precio").value(25.50))
                .andExpect(jsonPath("$.tratamientos[0].id").value(microId.toString()))
                .andReturn().getResponse().getContentAsString();

        String id = JsonPath.read(body, "$.id");
        assertThat(servicioRepository.findById(UUID.fromString(id))).isPresent();
    }

    @Test
    void crearServicioSinSesionDevuelve401Json() throws Exception {
        mockMvc.perform(multipart("/api/servicios")
                        .file(datosJson("{\"nombre\":\"Facial\",\"precio\":10}"))
                        .with(csrf()))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("No autenticado"));
    }

    @Test
    void crearServicioConUsuarioNoAdminDevuelve403Json() throws Exception {
        mockMvc.perform(multipart("/api/servicios")
                        .file(datosJson("{\"nombre\":\"Facial\",\"precio\":10}"))
                        .with(csrf())
                        .with(user("ana").roles("USER")))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("Acceso denegado"));
    }

    @Test
    void crearServicioInvalidoDevuelve400() throws Exception {
        mockMvc.perform(multipart("/api/servicios")
                        .file(datosJson("{\"nombre\":\"\",\"precio\":10}"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void crearServicioSinPrecioDevuelve400Json() throws Exception {
        mockMvc.perform(multipart("/api/servicios")
                        .file(datosJson("{\"nombre\":\"Facial\"}"))
                        .file(imagen("foto.png"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("Datos inválidos"));
    }

    @Test
    void uuidInvalidoDevuelve400Json() throws Exception {
        mockMvc.perform(get("/api/admin/servicios/{id}", "no-es-uuid")
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("Parámetro inválido: id"));
    }

    @Test
    void jsonMalformadoEnDatosDevuelve400Json() throws Exception {
        mockMvc.perform(multipart("/api/servicios")
                        .file(datosJson("{\"nombre\":"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("Cuerpo de solicitud JSON inválido"));
    }

    @Test
    void actualizarYDesactivarServicioAfectaCatalogoPublico() throws Exception {
        Servicio servicio = servicioRepository.save(new Servicio("Facial", "desc", "imagenes/antes.png", new BigDecimal("10.00"), true));
        String datos = "{\"nombre\":\"Facial actualizado\",\"descripcion\":\"Nueva\",\"precio\":30.00,\"activo\":true}";

        mockMvc.perform(multipartPut("/api/servicios/{id}", servicio.getId())
                        .file(datosJson(datos))
                        .file(imagen("nueva.png"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Facial actualizado"))
                .andExpect(jsonPath("$.precio").value(30.00))
                .andExpect(jsonPath("$.activo").value(true));

        mockMvc.perform(delete("/api/servicios/{id}", servicio.getId())
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/servicios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.servicios[?(@.nombre=='Facial actualizado')]").isEmpty());

        mockMvc.perform(get("/api/admin/servicios").with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Facial actualizado"))
                .andExpect(jsonPath("$[0].activo").value(false));
    }

    @Test
    void detallePublicoNoExponeServicioDesactivado() throws Exception {
        Servicio inactivo = servicioRepository.save(new Servicio("Oculto", "desc", null, null, false));

        mockMvc.perform(get("/api/servicios/{id}", inactivo.getId()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Servicio no encontrado"));
    }

    @Test
    void detalleAdminPermiteVerServicioInactivoYSinPermisoDevuelve401o403() throws Exception {
        Servicio inactivo = servicioRepository.save(new Servicio("Oculto", "desc", null, null, false));

        mockMvc.perform(get("/api/admin/servicios/{id}", inactivo.getId())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Oculto"))
                .andExpect(jsonPath("$.activo").value(false));

        mockMvc.perform(get("/api/admin/servicios/{id}", inactivo.getId()))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("No autenticado"));

        mockMvc.perform(get("/api/admin/servicios/{id}", inactivo.getId())
                        .with(user("ana").roles("USER")))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("Acceso denegado"));
    }

    @Test
    void actualizarYEliminarServicioInexistenteDevuelve404Json() throws Exception {
        UUID id = UUID.randomUUID();
        String datos = "{\"nombre\":\"Facial\",\"descripcion\":\"nueva\",\"precio\":25.00,\"activo\":true}";

        mockMvc.perform(multipartPut("/api/servicios/{id}", id)
                        .file(datosJson(datos))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("Servicio no encontrado"));

        mockMvc.perform(delete("/api/servicios/{id}", id)
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("Servicio no encontrado"));
    }

    @Test
    void actualizarServicioOmitiendoActivoConservaEstadoPrevio() throws Exception {
        Servicio existente = servicioRepository.save(new Servicio("Facial", "desc", null, new BigDecimal("10.00"), false));
        String datos = "{\"nombre\":\"Facial renovado\",\"descripcion\":\"nueva\",\"precio\":25.00}";

        mockMvc.perform(multipartPut("/api/servicios/{id}", existente.getId())
                        .file(datosJson(datos))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Facial renovado"))
                .andExpect(jsonPath("$.activo").value(false));
    }

    @Test
    void listarServiciosAdminSinSesionDevuelve401Json() throws Exception {
        mockMvc.perform(get("/api/admin/servicios"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("No autenticado"));
    }

    @Test
    void crearMicroservicioComoAdminDevuelve201() throws Exception {
        String datos = "{\"nombre\":\"Limpieza\",\"descripcion\":\"Suave\",\"orden\":1,\"activo\":true}";
        MvcResult result = mockMvc.perform(multipart("/api/microservicios")
                        .file(datosJson(datos))
                        .file(video("demo.mp4"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Limpieza"))
                .andExpect(jsonPath("$.activo").value(true))
                .andReturn();
        assertThat(result.getResponse().getHeader("Location")).startsWith("/api/admin/microservicios/");
        assertThat(microServicioRepository.count()).isEqualTo(1);
    }

    @Test
    void crearMicroservicioSinVideoDevuelve400() throws Exception {
        String datos = "{\"nombre\":\"Limpieza\",\"descripcion\":\"Suave\",\"orden\":1,\"activo\":true}";
        mockMvc.perform(multipart("/api/microservicios")
                        .file(datosJson(datos))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void obtenerMicroservicioPorIdDevuelveDetalleYErroresJson() throws Exception {
        MicroServicio micro = microServicioRepository.save(new MicroServicio("Limpieza", "desc", "videos/v.mp4", 1, true));

        mockMvc.perform(get("/api/admin/microservicios/{id}", micro.getId())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(micro.getId().toString()))
                .andExpect(jsonPath("$.nombre").value("Limpieza"))
                .andExpect(jsonPath("$.activo").value(true));

        mockMvc.perform(get("/api/admin/microservicios/{id}", UUID.randomUUID())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("Microservicio no encontrado"));

        mockMvc.perform(get("/api/admin/microservicios/{id}", micro.getId()))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("No autenticado"));

        mockMvc.perform(get("/api/admin/microservicios/{id}", micro.getId())
                        .with(user("ana").roles("USER")))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("Acceso denegado"));
    }

    @Test
    void actualizarYDesactivarMicroservicioComoAdmin() throws Exception {
        MicroServicio micro = microServicioRepository.save(new MicroServicio("Limpieza", "desc", "videos/antes.mp4", 1, true));
        String datos = "{\"nombre\":\"Limpieza profunda\",\"descripcion\":\"Nueva\",\"orden\":2,\"activo\":true}";

        mockMvc.perform(multipartPut("/api/microservicios/{id}", micro.getId())
                        .file(datosJson(datos))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Limpieza profunda"))
                .andExpect(jsonPath("$.orden").value(2));

        mockMvc.perform(delete("/api/microservicios/{id}", micro.getId())
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isNoContent());

        MicroServicio guardado = microServicioRepository.findById(micro.getId()).orElseThrow();
        assertThat(guardado.isActivo()).isFalse();
    }

    @Test
    void actualizarYEliminarMicroservicioInexistenteDevuelve404Json() throws Exception {
        UUID id = UUID.randomUUID();
        String datos = "{\"nombre\":\"Micro\",\"descripcion\":\"desc\",\"orden\":1,\"activo\":true}";

        mockMvc.perform(multipartPut("/api/microservicios/{id}", id)
                        .file(datosJson(datos))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("Microservicio no encontrado"));

        mockMvc.perform(delete("/api/microservicios/{id}", id)
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("Microservicio no encontrado"));
    }

    @Test
    void microservicioSinAuthDevuelve401Json() throws Exception {
        mockMvc.perform(multipart("/api/microservicios")
                        .file(datosJson("{\"nombre\":\"Limpieza\",\"descripcion\":\"Suave\",\"orden\":1}"))
                        .file(video("demo.mp4"))
                        .with(csrf()))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("No autenticado"));
    }

    @Test
    void guardarSobreMiHaceUpsertYAdminPuedeLeer() throws Exception {
        String datos = "{\"direccion\":\"Calle 1\",\"frase\":\"Belleza real\"}";

        mockMvc.perform(multipartPut("/api/sobre-mi")
                        .file(datosJson(datos))
                        .file(fotoSobreMi("sobre.png"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.direccion").value("Calle 1"))
                .andExpect(jsonPath("$.frase").value("Belleza real"));

        String datos2 = "{\"direccion\":\"Calle 2\",\"frase\":\"Nueva frase\"}";
        mockMvc.perform(multipartPut("/api/sobre-mi")
                        .file(datosJson(datos2))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.direccion").value("Calle 2"))
                .andExpect(jsonPath("$.fotoUrl").isNotEmpty());

        mockMvc.perform(get("/api/admin/sobre-mi").with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.direccion").value("Calle 2"));

        assertThat(sobreMiRepository.count()).isEqualTo(1);
    }

    @Test
    void sobreMiSinPermisoDevuelve401O403() throws Exception {
        mockMvc.perform(get("/api/admin/sobre-mi"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("No autenticado"));

        mockMvc.perform(get("/api/admin/sobre-mi").with(user("ana").roles("USER")))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("Acceso denegado"));
    }

    private MockMultipartFile datosJson(String json) {
        return new MockMultipartFile("datos", "", MediaType.APPLICATION_JSON_VALUE, json.getBytes());
    }

    private MockMultipartFile imagen(String nombre) throws Exception {
        return new MockMultipartFile("imagen", nombre, "image/png", fotoPng());
    }

    private MockMultipartFile fotoSobreMi(String nombre) throws Exception {
        return new MockMultipartFile("foto", nombre, "image/png", fotoPng());
    }

    private MockMultipartFile video(String nombre) {
        // Caja MP4 mínima válida: tamaño (8 bytes) + tipo 'ftyp' + marca 'isom'
        byte[] mp4 = new byte[] {0, 0, 0, 12, 0x66, 0x74, 0x79, 0x70, 0x69, 0x73, 0x6F, 0x6D};
        return new MockMultipartFile("video", nombre, "video/mp4", mp4);
    }

    private byte[] fotoPng() throws Exception {
        return Files.readAllBytes(Path.of("src/test/resources/fixtures/foto-prueba.png"));
    }

    private MockMultipartHttpServletRequestBuilder multipartPut(String urlTemplate, Object... uriVars) {
        MockMultipartHttpServletRequestBuilder builder = multipart(urlTemplate, uriVars);
        builder.with(request -> {
            request.setMethod("PUT");
            return request;
        });
        return builder;
    }
}
