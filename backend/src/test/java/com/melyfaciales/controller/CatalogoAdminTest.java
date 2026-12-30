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
import com.melyfaciales.repository.ResenaHuellaBloqueadaRepository;
import com.melyfaciales.repository.ResenaRepository;
import com.melyfaciales.repository.ServicioRepository;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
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
    private ResenaRepository resenaRepository;

    @Autowired
    private ResenaHuellaBloqueadaRepository huellasBloqueadas;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void limpiar() {
        huellasBloqueadas.deleteAll();
        resenaRepository.deleteAll();
        servicioRepository.deleteAll();
    }

    @Test
    void crearServicioComoAdminDevuelve201ConVideoPorOpcion() throws Exception {
        String datos = """
                {"nombre":"Facial premium","descripcion":"Desc","incluye":null,
                 "precio":25.50,"orden":1,"activo":true,
                 "opciones":[{"nombre":"Limpieza","descripcion":"Suave","incluye":"Vapor","orden":0,"activo":true}]}
                """;

        MvcResult result = mockMvc.perform(multipart("/api/servicios")
                        .file(datosJson(datos))
                        .file(parteOpcion("opcion-0-video", video("demo.mp4")))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Facial premium"))
                .andExpect(jsonPath("$.precio").value(25.50))
                .andExpect(jsonPath("$.videoUrl").doesNotExist())
                .andExpect(jsonPath("$.imagenUrl").doesNotExist())
                .andExpect(jsonPath("$.fotoUrls.length()").value(0))
                .andExpect(jsonPath("$.opciones[0].nombre").value("Limpieza"))
                .andExpect(jsonPath("$.opciones[0].videoUrl").isNotEmpty())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        String id = JsonPath.read(body, "$.id");
        assertThat(result.getResponse().getHeader("Location")).startsWith("/api/servicios/");
        assertThat(servicioRepository.findById(UUID.fromString(id))).isPresent();
    }

    @Test
    void crearServicioConFotosDevuelveFotoUrls() throws Exception {
        String datos = "{\"nombre\":\"Facial con fotos\",\"precio\":20}";

        MvcResult result = mockMvc.perform(multipart("/api/servicios")
                        .file(datosJson(datos))
                        .file(foto("fotos", "uno.png"))
                        .file(foto("fotos", "dos.png"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fotoUrls.length()").value(2))
                .andExpect(jsonPath("$.imagenUrl").isNotEmpty())
                .andExpect(jsonPath("$.videoUrl").doesNotExist())
                .andReturn();

        String id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        assertThat(servicioRepository.findById(UUID.fromString(id))).isPresent();
    }

    @Test
    void crearServicioConDiezFotosDevuelve201() throws Exception {
        var peticion = multipart("/api/servicios")
                .file(datosJson("{\"nombre\":\"Facial\",\"precio\":10}"))
                .with(csrf())
                .with(user("mely").roles("ADMIN"));
        for (int i = 1; i <= 10; i++) {
            peticion.file(foto("fotos", "foto" + i + ".png"));
        }

        mockMvc.perform(peticion)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fotoUrls.length()").value(10))
                .andExpect(jsonPath("$.imagenUrl").isNotEmpty());
    }

    @Test
    void crearServicioConMasDeDiezFotosDevuelve400() throws Exception {
        var peticion = multipart("/api/servicios")
                .file(datosJson("{\"nombre\":\"Facial\",\"precio\":10}"))
                .with(csrf())
                .with(user("mely").roles("ADMIN"));
        for (int i = 1; i <= 11; i++) {
            peticion.file(foto("fotos", "foto" + i + ".png"));
        }

        mockMvc.perform(peticion)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Máximo 10 fotos por servicio"));
    }

    @Test
    void crearServicioConFotosYVideoDevuelve400() throws Exception {
        mockMvc.perform(multipart("/api/servicios")
                        .file(datosJson("{\"nombre\":\"Facial\",\"precio\":10}"))
                        .file(foto("fotos", "uno.png"))
                        .file(video("demo.mp4"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El servicio puede tener video o fotos, no ambos"));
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
    void actualizarYEliminarServicioAfectaCatalogoPublico() throws Exception {
        Servicio servicio = servicioRepository.save(new Servicio("Facial", "desc", null,
                "fotos/antes.png", "videos/antes.mp4", new BigDecimal("10.00"), 1, true));
        String datos = """
                {"nombre":"Facial actualizado","descripcion":"Nueva","incluye":null,
                 "precio":30.00,"orden":2,"activo":true,
                 "opciones":[{"nombre":"Opción","orden":0,"activo":true}]}
                """;

        MvcResult actualizado = mockMvc.perform(multipartPut("/api/servicios/{id}", servicio.getId())
                        .file(datosJson(datos))
                        .file(parteOpcion("opcion-0-video", video("nuevo.mp4")))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Facial actualizado"))
                .andExpect(jsonPath("$.precio").value(30.00))
                .andExpect(jsonPath("$.activo").value(true))
                .andExpect(jsonPath("$.videoUrl").doesNotExist())
                .andExpect(jsonPath("$.opciones[0].nombre").value("Opción"))
                .andReturn();
        String videoUrl = JsonPath.read(actualizado.getResponse().getContentAsString(),
                "$.opciones[0].videoUrl");

        mockMvc.perform(delete("/api/servicios/{id}", servicio.getId())
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/servicios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(get("/api/admin/servicios").with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        assertThat(servicioRepository.findById(servicio.getId())).isEmpty();
        Integer opciones = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM servicio_opciones WHERE servicio_id = ?", Integer.class, servicio.getId());
        assertThat(opciones).isZero();
        assertThat(Files.notExists(tempDir.resolve(videoUrl.replaceFirst("^/media/", "")))).isTrue();
    }

    @Test
    void eliminarServicioConResenaBorraLaResenaYBloqueaSuHuella() throws Exception {
        MvcResult creado = mockMvc.perform(multipart("/api/servicios")
                        .file(datosJson("{\"nombre\":\"Facial con reseña\"}"))
                        .file(foto("fotos", "servicio.png"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isCreated())
                .andReturn();
        String cuerpoServicio = creado.getResponse().getContentAsString();
        String servicioId = JsonPath.read(cuerpoServicio, "$.id");
        String imagenUrl = JsonPath.read(cuerpoServicio, "$.imagenUrl");

        MvcResult resena = mockMvc.perform(multipart("/api/resenas")
                        .file(datosJson("{\"nombreClienta\":\"Ana\",\"apellidoCliente\":\"Ruiz\","
                                + "\"servicioIds\":[\"" + servicioId + "\"],\"opcionIds\":[],"
                                + "\"valoracion\":5,\"comentario\":\"Excelente\",\"honeypot\":\"\"}"))
                        .file(foto("fotos", "resena.png"))
                        .with(csrf()))
                .andExpect(status().isCreated())
                .andReturn();
        String cuerpoResena = resena.getResponse().getContentAsString();
        String resenaId = JsonPath.read(cuerpoResena, "$.id");
        String fotoResenaUrl = ((List<String>) JsonPath.read(cuerpoResena, "$.fotoUrls")).get(0);
        String huella = jdbcTemplate.queryForObject(
                "SELECT huella_persona FROM resenas WHERE id = ?", String.class, UUID.fromString(resenaId));

        mockMvc.perform(delete("/api/servicios/{id}", servicioId)
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isNoContent());

        assertThat(servicioRepository.findById(UUID.fromString(servicioId))).isEmpty();
        assertThat(resenaRepository.count()).isZero();
        assertThat(huellasBloqueadas.existsById(huella)).isTrue();
        Integer relaciones = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM resena_servicios WHERE servicio_id = ?", Integer.class,
                UUID.fromString(servicioId));
        assertThat(relaciones).isZero();
        assertThat(Files.notExists(tempDir.resolve(imagenUrl.replaceFirst("^/media/", "")))).isTrue();
        assertThat(Files.notExists(tempDir.resolve(fotoResenaUrl.replaceFirst("^/media/", "")))).isTrue();

        mockMvc.perform(multipart("/api/resenas")
                        .file(datosJson("{\"nombreClienta\":\"Ana\",\"apellidoCliente\":\"Ruiz\","
                                + "\"servicioIds\":[\"" + servicioId + "\"],\"opcionIds\":[],"
                                + "\"valoracion\":5,\"comentario\":\"Otra\",\"honeypot\":\"\"}"))
                        .with(csrf())
                        .with(request -> { request.setRemoteAddr("10.0.0.3"); return request; }))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Solo se permite una reseña por persona."));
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
    void crearServicioConIncluyeYOpcionActivaDevuelve400() throws Exception {
        String datos = """
                {"nombre":"Facial","incluye":"Vapor",
                 "opciones":[{"nombre":"Manual","orden":0,"activo":true}]}
                """;

        mockMvc.perform(multipart("/api/servicios")
                        .file(datosJson(datos))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("Datos inválidos"))
                .andExpect(jsonPath("$.campos.tipoExclusivo")
                        .value("El servicio puede tener incluye o opciones, no ambos"));
        assertThat(servicioRepository.count()).isZero();
    }

    @Test
    void actualizarDeConOpcionesAComunConOpcionesInactivasEsValido() throws Exception {
        MvcResult creado = mockMvc.perform(multipart("/api/servicios")
                        .file(datosJson("""
                                {"nombre":"Facial","incluye":null,
                                 "opciones":[{"nombre":"Manual","orden":0,"activo":true}]}
                                """))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isCreated())
                .andReturn();
        String id = JsonPath.read(creado.getResponse().getContentAsString(), "$.id");
        String opcionId = JsonPath.read(creado.getResponse().getContentAsString(), "$.opciones[0].id");

        String actualizado = """
                {"nombre":"Facial","incluye":"Vapor",
                 "opciones":[{"id":"%s","nombre":"Manual","orden":0,"activo":false}]}
                """.formatted(opcionId);

        mockMvc.perform(multipartPut("/api/servicios/{id}", id)
                        .file(datosJson(actualizado))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.incluye").value("Vapor"))
                .andExpect(jsonPath("$.opciones[0].activo").value(false));

        mockMvc.perform(get("/api/servicios/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.incluye").value("Vapor"))
                .andExpect(jsonPath("$.opciones.length()").value(0));
    }

    private MockMultipartFile datosJson(String json) {
        return new MockMultipartFile("datos", "", MediaType.APPLICATION_JSON_VALUE, json.getBytes());
    }

    private MockMultipartFile imagen(String nombre) throws Exception {
        return foto("imagen", nombre);
    }

    private MockMultipartFile foto(String parte, String nombre) throws Exception {
        return new MockMultipartFile(parte, nombre, "image/png", fotoPng());
    }

    private MockMultipartFile parteOpcion(String parte, MockMultipartFile archivo) throws Exception {
        return new MockMultipartFile(parte, archivo.getOriginalFilename(), archivo.getContentType(),
                archivo.getBytes());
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
