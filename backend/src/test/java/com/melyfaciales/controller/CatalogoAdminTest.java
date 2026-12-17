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
import com.melyfaciales.domain.Servicio;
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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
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
    private SobreMiRepository sobreMiRepository;

    @BeforeEach
    void limpiar() {
        servicioRepository.deleteAll();
        sobreMiRepository.deleteAll();
    }

    @Test
    void crearServicioComoAdminDevuelve201ConVideoYOpciones() throws Exception {
        String datos = """
                {"nombre":"Facial premium","descripcion":"Desc","incluye":"Limpieza y masaje",
                 "precio":25.50,"orden":1,"activo":true,
                 "opciones":[{"nombre":"Limpieza","descripcion":"Suave","incluye":"Vapor","orden":0,"activo":true}]}
                """;

        MvcResult result = mockMvc.perform(multipart("/api/servicios")
                        .file(datosJson(datos))
                        .file(imagen("foto.png"))
                        .file(video("demo.mp4"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Facial premium"))
                .andExpect(jsonPath("$.precio").value(25.50))
                .andExpect(jsonPath("$.incluye").value("Limpieza y masaje"))
                .andExpect(jsonPath("$.videoUrl").isNotEmpty())
                .andExpect(jsonPath("$.opciones[0].nombre").value("Limpieza"))
                .andReturn();

        String body = result.getResponse().getContentAsString();
        String id = JsonPath.read(body, "$.id");
        assertThat(result.getResponse().getHeader("Location")).startsWith("/api/servicios/");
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
                        .file(datosJson("{\"nombre\":\"\"}"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Datos inválidos"))
                .andExpect(jsonPath("$.campos.nombre").exists());
    }

    @Test
    void crearServicioSinPrecioEsValido() throws Exception {
        mockMvc.perform(multipart("/api/servicios")
                        .file(datosJson("{\"nombre\":\"Facial sin precio\"}"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.precio").doesNotExist())
                .andExpect(jsonPath("$.nombre").value("Facial sin precio"));
    }

    @Test
    void precioNegativoDevuelve400Json() throws Exception {
        mockMvc.perform(multipart("/api/servicios")
                        .file(datosJson("{\"nombre\":\"Facial\",\"precio\":-1}"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isBadRequest())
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
        Servicio servicio = servicioRepository.save(new Servicio("Facial", "desc", null,
                "fotos/antes.png", "videos/antes.mp4", new BigDecimal("10.00"), 1, true));
        String datos = """
                {"nombre":"Facial actualizado","descripcion":"Nueva","incluye":"Incluye nuevo",
                 "precio":30.00,"orden":2,"activo":true,
                 "opciones":[{"nombre":"Opción","orden":0,"activo":true}]}
                """;

        mockMvc.perform(multipartPut("/api/servicios/{id}", servicio.getId())
                        .file(datosJson(datos))
                        .file(imagen("nueva.png"))
                        .file(video("nuevo.mp4"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Facial actualizado"))
                .andExpect(jsonPath("$.precio").value(30.00))
                .andExpect(jsonPath("$.activo").value(true))
                .andExpect(jsonPath("$.opciones[0].nombre").value("Opción"));

        mockMvc.perform(delete("/api/servicios/{id}", servicio.getId())
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/servicios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.servicios[?(@.nombre=='Facial actualizado')]").isEmpty())
                .andExpect(jsonPath("$.tratamientos").doesNotExist());

        mockMvc.perform(get("/api/admin/servicios").with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Facial actualizado"))
                .andExpect(jsonPath("$[0].activo").value(false));
    }

    @Test
    void actualizarSinMediaConservaImagenYVideoPrevios() throws Exception {
        Servicio servicio = servicioRepository.save(new Servicio("Facial", "desc", "incluye",
                "fotos/antes.png", "videos/antes.mp4", new BigDecimal("10.00"), 0, true));

        mockMvc.perform(multipartPut("/api/servicios/{id}", servicio.getId())
                        .file(datosJson("{\"nombre\":\"Facial\",\"descripcion\":\"Nueva\",\"incluye\":\"incluye\"}"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imagenUrl").value("fotos/antes.png"))
                .andExpect(jsonPath("$.videoUrl").value("videos/antes.mp4"))
                .andExpect(jsonPath("$.incluye").value("incluye"))
                .andExpect(jsonPath("$.activo").value(true));
    }

    @Test
    void detallePublicoNoExponeServicioDesactivado() throws Exception {
        Servicio inactivo = servicioRepository.save(new Servicio("Oculto", "desc", null,
                null, null, null, 0, false));

        mockMvc.perform(get("/api/servicios/{id}", inactivo.getId()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Servicio no encontrado"));
    }

    @Test
    void detallePublicoSoloMuestraOpcionesActivas() throws Exception {
        Servicio servicio = new Servicio("Facial", "desc", "i", null, null, null, 0, true);
        servicio.agregarOpcion(new com.melyfaciales.domain.ServicioOpcion("Visible", "d", "i", 1, true));
        servicio.agregarOpcion(new com.melyfaciales.domain.ServicioOpcion("Oculta", "d", "i", 0, false));
        UUID id = servicioRepository.save(servicio).getId();

        mockMvc.perform(get("/api/servicios/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.opciones.length()").value(1))
                .andExpect(jsonPath("$.opciones[0].nombre").value("Visible"));

        mockMvc.perform(get("/api/admin/servicios/{id}", id).with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.opciones.length()").value(2));
    }

    @Test
    void detalleAdminPermiteVerServicioInactivoYSinPermisoDevuelve401o403() throws Exception {
        Servicio inactivo = servicioRepository.save(new Servicio("Oculto", "desc", null,
                null, null, null, 0, false));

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
        String datos = "{\"nombre\":\"Facial\",\"descripcion\":\"nueva\"}";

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
        Servicio existente = servicioRepository.save(new Servicio("Facial", "desc", null,
                null, null, new BigDecimal("10.00"), 0, false));

        mockMvc.perform(multipartPut("/api/servicios/{id}", existente.getId())
                        .file(datosJson("{\"nombre\":\"Facial renovado\",\"descripcion\":\"nueva\"}"))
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
    void guardarSobreMiHaceUpsertYAdminPuedeLeer() throws Exception {
        mockMvc.perform(multipartPut("/api/sobre-mi")
                        .file(datosJson("{\"direccion\":\"Calle 1\",\"frase\":\"Belleza real\"}"))
                        .file(fotoSobreMi("sobre.png"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.direccion").value("Calle 1"))
                .andExpect(jsonPath("$.frase").value("Belleza real"));

        mockMvc.perform(multipartPut("/api/sobre-mi")
                        .file(datosJson("{\"direccion\":\"Calle 2\",\"frase\":\"Nueva frase\"}"))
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
