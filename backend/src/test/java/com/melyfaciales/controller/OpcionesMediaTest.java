package com.melyfaciales.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.melyfaciales.controller.advice.ApiExceptionHandler;
import com.melyfaciales.domain.Servicio;
import com.melyfaciales.repository.ServicioRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class OpcionesMediaTest {

    private static final byte[] MP4 = new byte[] {0, 0, 0, 12, 0x66, 0x74, 0x79, 0x70, 0x69, 0x73, 0x6F, 0x6D};

    static Path tempDir;

    @DynamicPropertySource
    static void propiedades(DynamicPropertyRegistry registry) throws Exception {
        tempDir = Files.createTempDirectory("mely-opciones-media-test");
        registry.add("mely.media.dir", () -> tempDir.toString());
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private Environment environment;

    @BeforeEach
    void limpiar() {
        servicioRepository.deleteAll();
    }

    @Test
    void opcionConTresFotosSeGuardaYSinMediaGeneral() throws Exception {
        String datos = """
                {"nombre":"Facial con opciones","descripcion":"Desc",
                 "opciones":[{"nombre":"Manual","orden":0,"activo":true},
                             {"nombre":"Alta frecuencia","orden":1,"activo":true}]}
                """;

        var peticion = multipart("/api/servicios")
                .file(datosJson(datos))
                .file(foto("opcion-0-fotos", "uno.png"))
                .file(foto("opcion-0-fotos", "dos.png"))
                .file(foto("opcion-0-fotos", "tres.png"))
                .file(foto("opcion-1-fotos", "alta.png"))
                .with(csrf())
                .with(user("mely").roles("ADMIN"));

        MvcResult creado = mockMvc.perform(peticion)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.imagenUrl").doesNotExist())
                .andExpect(jsonPath("$.videoUrl").doesNotExist())
                .andExpect(jsonPath("$.fotoUrls.length()").value(0))
                .andExpect(jsonPath("$.opciones.length()").value(2))
                .andExpect(jsonPath("$.opciones[0].fotoUrls.length()").value(3))
                .andExpect(jsonPath("$.opciones[0].videoUrl").doesNotExist())
                .andExpect(jsonPath("$.opciones[1].fotoUrls.length()").value(1))
                .andReturn();
        String id = JsonPath.read(creado.getResponse().getContentAsString(), "$.id");
        List<String> urls = JsonPath.read(creado.getResponse().getContentAsString(), "$.opciones[0].fotoUrls");

        mockMvc.perform(get("/api/servicios/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imagenUrl").doesNotExist())
                .andExpect(jsonPath("$.opciones[0].fotoUrls.length()").value(3))
                .andExpect(jsonPath("$.opciones[0].fotoUrls[0]").value(urls.get(0)));

        urls.forEach(url -> assertThat(Files.exists(tempDir.resolve(url.replaceFirst("^/media/", "")))).isTrue());
    }

    @Test
    void opcionConCuatroFotosDevuelve400() throws Exception {
        String datos = """
                {"nombre":"Facial","opciones":[{"nombre":"Manual","activo":true}]}
                """;
        var peticion = multipart("/api/servicios").file(datosJson(datos))
                .with(csrf()).with(user("mely").roles("ADMIN"));
        for (int i = 1; i <= 4; i++) {
            peticion.file(foto("opcion-0-fotos", i + ".png"));
        }

        mockMvc.perform(peticion)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Máximo 3 fotos por opción"));
        assertThat(servicioRepository.count()).isZero();
    }

    @Test
    void opcionConVideoYFotosDevuelve400() throws Exception {
        String datos = """
                {"nombre":"Facial","opciones":[{"nombre":"Manual","activo":true}]}
                """;

        mockMvc.perform(multipart("/api/servicios")
                        .file(datosJson(datos))
                        .file(foto("opcion-0-fotos", "uno.png"))
                        .file(parte("opcion-0-video", "clip.mp4", "video/mp4", MP4))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("La opción puede tener video o fotos, no ambos"));
        assertThat(servicioRepository.count()).isZero();
    }

    @Test
    void opcionConVideoDeVeinteMBSeAceptaYMayorSeRechaza() throws Exception {
        String datos = """
                {"nombre":"Facial","opciones":[{"nombre":"Manual","activo":true}]}
                """;
        byte[] veinteMB = Arrays.copyOf(MP4, 20 * 1024 * 1024);

        MvcResult creado = mockMvc.perform(multipart("/api/servicios")
                        .file(datosJson(datos))
                        .file(parte("opcion-0-video", "veinte.mp4", "video/mp4", veinteMB))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.opciones[0].videoUrl").isNotEmpty())
                .andReturn();
        String videoUrl = JsonPath.read(creado.getResponse().getContentAsString(), "$.opciones[0].videoUrl");
        assertThat(Files.size(tempDir.resolve(videoUrl.replaceFirst("^/media/", "")))).isEqualTo(20 * 1024 * 1024);

        mockMvc.perform(multipart("/api/servicios")
                        .file(datosJson(datos))
                        .file(parte("opcion-0-video", "exceso.mp4", "video/mp4",
                                Arrays.copyOf(MP4, 20 * 1024 * 1024 + 1)))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El video supera el tamaño máximo de 20 MB"));

        assertThat(environment.getProperty("spring.servlet.multipart.max-file-size")).isEqualTo("20MB");
        assertThat(environment.getProperty("spring.servlet.multipart.max-request-size")).isEqualTo("100MB");
        assertThat(new ApiExceptionHandler()
                .archivoDemasiadoGrande(new MaxUploadSizeExceededException(20 * 1024 * 1024))
                .getStatusCode().value()).isEqualTo(413);
        assertThat(Files.readString(Path.of("src/main/resources/application.properties")))
                .contains("spring.servlet.multipart.max-file-size=20MB")
                .contains("spring.servlet.multipart.max-request-size=100MB");
    }

    @Test
    void servicioComunConservaMediaGeneralEIncluye() throws Exception {
        String datos = """
                {"nombre":"Facial común","incluye":"Limpieza\\nHidratación","precio":20}
                """;

        mockMvc.perform(multipart("/api/servicios")
                        .file(datosJson(datos))
                        .file(foto("fotos", "uno.png"))
                        .file(foto("fotos", "dos.png"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.incluye").value("Limpieza\nHidratación"))
                .andExpect(jsonPath("$.fotoUrls.length()").value(2))
                .andExpect(jsonPath("$.imagenUrl").isNotEmpty())
                .andExpect(jsonPath("$.videoUrl").doesNotExist());
    }

    @Test
    void reemplazarMediaDeOpcionYEliminarServicioLimpiaArchivosTrasCommit() throws Exception {
        String datos = """
                {"nombre":"Facial","opciones":[{"nombre":"Manual","activo":true},
                                               {"nombre":"Alta frecuencia","activo":true}]}
                """;

        MvcResult creado = mockMvc.perform(multipart("/api/servicios")
                        .file(datosJson(datos))
                        .file(foto("opcion-0-fotos", "antes.png"))
                        .file(parte("opcion-1-video", "antes.mp4", "video/mp4", MP4))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isCreated())
                .andReturn();
        String id = JsonPath.read(creado.getResponse().getContentAsString(), "$.id");
        String opcionId = JsonPath.read(creado.getResponse().getContentAsString(), "$.opciones[0].id");
        String fotoAntes = JsonPath.read(creado.getResponse().getContentAsString(), "$.opciones[0].fotoUrls[0]");
        String videoAntes = JsonPath.read(creado.getResponse().getContentAsString(), "$.opciones[1].videoUrl");

        String actualizar = """
                {"nombre":"Facial","opciones":[{"id":"%s","nombre":"Manual","activo":true},
                                               {"nombre":"Alta frecuencia","activo":true}]}
                """.formatted(opcionId);
        MvcResult reemplazado = mockMvc.perform(multipartPut("/api/servicios/{id}", id)
                        .file(datosJson(actualizar))
                        .param("opcion-0-reemplazar", "true")
                        .file(foto("opcion-0-fotos", "despues.png"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andReturn();
        String fotoDespues = JsonPath.read(reemplazado.getResponse().getContentAsString(),
                "$.opciones[0].fotoUrls[0]");

        assertThat(Files.notExists(tempDir.resolve(fotoAntes.replaceFirst("^/media/", "")))).isTrue();
        assertThat(Files.exists(tempDir.resolve(fotoDespues.replaceFirst("^/media/", "")))).isTrue();
        assertThat(Files.exists(tempDir.resolve(videoAntes.replaceFirst("^/media/", "")))).isTrue();

        mockMvc.perform(delete("/api/servicios/{id}", id)
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isNoContent());

        assertThat(Files.notExists(tempDir.resolve(fotoDespues.replaceFirst("^/media/", "")))).isTrue();
        assertThat(Files.notExists(tempDir.resolve(videoAntes.replaceFirst("^/media/", "")))).isTrue();
    }

    @Test
    void pasarDeComunConMediaAConOpcionesBorraMediaGeneral() throws Exception {
        Servicio comun = servicioRepository.save(new Servicio("Facial", "d", "Limpieza",
                "fotos/general.png", null, null, 0, true));
        Files.createDirectories(tempDir.resolve("fotos"));
        Files.write(tempDir.resolve("fotos/general.png"), new byte[]{1});
        String datos = """
                {"nombre":"Facial","incluye":null,
                 "opciones":[{"nombre":"Manual","activo":true}]}
                """;

        mockMvc.perform(multipartPut("/api/servicios/{id}", comun.getId())
                        .file(datosJson(datos))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imagenUrl").doesNotExist())
                .andExpect(jsonPath("$.videoUrl").doesNotExist())
                .andExpect(jsonPath("$.fotoUrls.length()").value(0));

        assertThat(Files.notExists(tempDir.resolve("fotos/general.png"))).isTrue();
    }

    @Test
    void servicioComunConReemplazarSinFotosNuevasBorraFotosYArchivos() throws Exception {
        Set<String> archivosAntes = archivosEn(tempDir);
        String datos = """
                {"nombre":"Facial común","precio":20}
                """;
        MvcResult creado = mockMvc.perform(multipart("/api/servicios")
                        .file(datosJson(datos))
                        .file(foto("fotos", "uno.png"))
                        .file(foto("fotos", "dos.png"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isCreated())
                .andReturn();
        String id = JsonPath.read(creado.getResponse().getContentAsString(), "$.id");
        List<String> fotos = JsonPath.read(creado.getResponse().getContentAsString(), "$.fotoUrls");
        assertThat(fotos).hasSize(2);

        mockMvc.perform(multipartPut("/api/servicios/{id}", id)
                        .file(datosJson(datos))
                        .param("reemplazar", "true")
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fotoUrls.length()").value(0))
                .andExpect(jsonPath("$.imagenUrl").doesNotExist());

        fotos.forEach(url ->
                assertThat(Files.notExists(tempDir.resolve(url.replaceFirst("^/media/", "")))).isTrue());
        assertThat(archivosEn(tempDir)).isEqualTo(archivosAntes);
    }

    @Test
    void servicioComunSinReemplazarYSinFotosNuevasConservaFotos() throws Exception {
        String datos = """
                {"nombre":"Facial común","precio":20}
                """;
        MvcResult creado = mockMvc.perform(multipart("/api/servicios")
                        .file(datosJson(datos))
                        .file(foto("fotos", "uno.png"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isCreated())
                .andReturn();
        String id = JsonPath.read(creado.getResponse().getContentAsString(), "$.id");
        String foto = JsonPath.read(creado.getResponse().getContentAsString(), "$.fotoUrls[0]");

        mockMvc.perform(multipartPut("/api/servicios/{id}", id)
                        .file(datosJson(datos))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fotoUrls.length()").value(1))
                .andExpect(jsonPath("$.fotoUrls[0]").value(foto))
                .andExpect(jsonPath("$.imagenUrl").value(foto));

        assertThat(Files.exists(tempDir.resolve(foto.replaceFirst("^/media/", "")))).isTrue();
    }

    @Test
    void servicioComunConReemplazarYFotoNuevaDejaSoloLaNueva() throws Exception {
        Set<String> archivosAntes = archivosEn(tempDir);
        String datos = """
                {"nombre":"Facial común","precio":20}
                """;
        MvcResult creado = mockMvc.perform(multipart("/api/servicios")
                        .file(datosJson(datos))
                        .file(foto("fotos", "antes.png"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isCreated())
                .andReturn();
        String id = JsonPath.read(creado.getResponse().getContentAsString(), "$.id");
        String fotoAntes = JsonPath.read(creado.getResponse().getContentAsString(), "$.fotoUrls[0]");

        MvcResult reemplazado = mockMvc.perform(multipartPut("/api/servicios/{id}", id)
                        .file(datosJson(datos))
                        .param("reemplazar", "true")
                        .file(foto("fotos", "despues.png"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fotoUrls.length()").value(1))
                .andReturn();
        String fotoDespues = JsonPath.read(reemplazado.getResponse().getContentAsString(), "$.fotoUrls[0]");

        assertThat(fotoDespues).isNotEqualTo(fotoAntes);
        assertThat(Files.notExists(tempDir.resolve(fotoAntes.replaceFirst("^/media/", "")))).isTrue();
        assertThat(Files.exists(tempDir.resolve(fotoDespues.replaceFirst("^/media/", "")))).isTrue();
        Set<String> esperados = new HashSet<>(archivosAntes);
        esperados.add(fotoDespues.replaceFirst("^/media/", "").replace('\\', '/'));
        assertThat(archivosEn(tempDir)).isEqualTo(esperados);
    }

    private Set<String> archivosEn(Path directorio) throws IOException {
        if (!Files.exists(directorio)) {
            return new HashSet<>();
        }
        try (Stream<Path> rutas = Files.walk(directorio)) {
            return rutas.filter(Files::isRegularFile)
                    .map(directorio::relativize)
                    .map(path -> path.toString().replace('\\', '/'))
                    .collect(java.util.stream.Collectors.toSet());
        }
    }

    private MockMultipartFile datosJson(String json) {
        return new MockMultipartFile("datos", "", MediaType.APPLICATION_JSON_VALUE, json.getBytes());
    }

    private MockMultipartFile foto(String parte, String nombre) throws Exception {
        return parte(parte, nombre, "image/png",
                Files.readAllBytes(Path.of("src/test/resources/fixtures/foto-prueba.png")));
    }

    private MockMultipartFile parte(String parte, String nombre, String tipo, byte[] contenido) {
        return new MockMultipartFile(parte, nombre, tipo, contenido);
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
