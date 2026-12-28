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
import com.melyfaciales.domain.ResultadoCaso;
import com.melyfaciales.repository.ResultadoCasoRepository;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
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
class ResultadosTest {

    static Path tempDir;

    @DynamicPropertySource
    static void propiedades(DynamicPropertyRegistry registry) throws Exception {
        tempDir = Files.createTempDirectory("mely-resultados-test");
        registry.add("mely.media.dir", () -> tempDir.toString());
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ResultadoCasoRepository casos;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void limpiar() {
        casos.deleteAll();
    }

    @Test
    void listadoPublicoSoloIncluyeActivosConSesionesOrdenadas() throws Exception {
        String idActivo = crearCaso("Acné activo", 2, true);
        crearCaso("Inactivo", 1, false);

        mockMvc.perform(get("/api/resultados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(idActivo))
                .andExpect(jsonPath("$[0].titulo").value("Acné activo"))
                .andExpect(jsonPath("$[0].sesiones.length()").value(2))
                .andExpect(jsonPath("$[0].sesiones[0].orden").value(0))
                .andExpect(jsonPath("$[0].sesiones[1].orden").value(1))
                .andExpect(jsonPath("$[0].sesiones[1].descripcion").value("Sesión 2"));
    }

    @Test
    void crearCasoValidoConAntesYDosSesionesYLeerlo() throws Exception {
        String datos = """
                {"titulo":"  Acné activo  ","comentarioAntes":"Llegó con brotes inflamados","orden":0,"activo":true,
                 "sesiones":[{"id":null,"descripcion":"Limpieza profunda y calmante","nuevaFoto":true},
                             {"id":null,"descripcion":"Segunda sesión","nuevaFoto":true}]}
                """;
        MvcResult result = mockMvc.perform(multipart("/api/resultados")
                        .file(datosJson(datos))
                        .file(foto("fotoAntes", "antes.png"))
                        .file(foto("fotosSesiones", "sesion1.png"))
                        .file(foto("fotosSesiones", "sesion2.png"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Acné activo"))
                .andExpect(jsonPath("$.comentarioAntes").value("Llegó con brotes inflamados"))
                .andExpect(jsonPath("$.fotoAntesUrl").isNotEmpty())
                .andExpect(jsonPath("$.sesiones.length()").value(2))
                .andExpect(jsonPath("$.sesiones[0].descripcion").value("Limpieza profunda y calmante"))
                .andExpect(jsonPath("$.sesiones[0].fotoUrl").isNotEmpty())
                .andExpect(jsonPath("$.sesiones[1].descripcion").value("Segunda sesión"))
                .andReturn();

        String id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        assertThat(result.getResponse().getHeader("Location")).isEqualTo("/api/resultados/" + id);

        mockMvc.perform(get("/api/resultados/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Acné activo"))
                .andExpect(jsonPath("$.sesiones.length()").value(2));

        mockMvc.perform(get("/api/admin/resultados/{id}", id)
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
    }

    @Test
    void tituloVacioSeGuardaSinNombrePersonal() throws Exception {
        String datos = """
                {"titulo":"   ","comentarioAntes":"Llegó con piel sensibilizada","sesiones":[]}
                """;
        mockMvc.perform(multipart("/api/resultados")
                        .file(datosJson(datos))
                        .file(foto("fotoAntes", "antes.png"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").doesNotExist());
    }

    @Test
    void validacionSinFotoAntesDevuelve400() throws Exception {
        String datos = """
                {"comentarioAntes":"Llegó con brotes","sesiones":[]}
                """;
        mockMvc.perform(multipart("/api/resultados")
                        .file(datosJson(datos))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("La foto de antes es obligatoria"));
    }

    @Test
    void validacionSinFotoDeSesionNuevaDevuelve400() throws Exception {
        String datos = """
                {"comentarioAntes":"Llegó con brotes",
                 "sesiones":[{"id":null,"descripcion":"Limpieza","nuevaFoto":true}]}
                """;
        mockMvc.perform(multipart("/api/resultados")
                        .file(datosJson(datos))
                        .file(foto("fotoAntes", "antes.png"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Faltan fotos de sesión: se esperaban 1 y se recibieron 0."));
    }

    @Test
    void validacionSesionSinDescripcionDevuelve400() throws Exception {
        String datos = """
                {"comentarioAntes":"Llegó con brotes",
                 "sesiones":[{"id":null,"descripcion":"  ","nuevaFoto":true}]}
                """;
        mockMvc.perform(multipart("/api/resultados")
                        .file(datosJson(datos))
                        .file(foto("fotoAntes", "antes.png"))
                        .file(foto("fotosSesiones", "sesion1.png"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos['sesiones[0].descripcion']").exists());
    }

    @Test
    void validacionMasDeDiezSesionesDevuelve400() throws Exception {
        StringBuilder sesiones = new StringBuilder();
        for (int i = 0; i < 11; i++) {
            if (i > 0) {
                sesiones.append(',');
            }
            sesiones.append("{\"id\":null,\"descripcion\":\"Sesión ").append(i + 1)
                    .append("\",\"nuevaFoto\":true}");
        }
        String datos = "{\"comentarioAntes\":\"Llegó con brotes\",\"sesiones\":[" + sesiones + "]}";
        var peticion = multipart("/api/resultados")
                .file(datosJson(datos))
                .file(foto("fotoAntes", "antes.png"))
                .with(csrf())
                .with(user("mely").roles("ADMIN"));
        for (int i = 0; i < 11; i++) {
            peticion.file(foto("fotosSesiones", "sesion" + (i + 1) + ".png"));
        }
        mockMvc.perform(peticion)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.sesiones").value("Máximo 10 sesiones por caso"));
    }

    @Test
    void actualizarConservaYReemplazaFotosSegunNuevaFoto() throws Exception {
        String id = crearCaso("Acné activo", 2, true);
        String original = mockMvc.perform(get("/api/admin/resultados/{id}", id)
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String idS1 = JsonPath.read(original, "$.sesiones[0].id");
        String idS2 = JsonPath.read(original, "$.sesiones[1].id");
        String urlAntes = JsonPath.read(original, "$.fotoAntesUrl");
        String urlS1 = JsonPath.read(original, "$.sesiones[0].fotoUrl");
        String urlS2 = JsonPath.read(original, "$.sesiones[1].fotoUrl");

        // conservar antes, reordenar (sesión 2 primero conservando foto), reemplazar foto de sesión 1
        String datos = """
                {"titulo":"Evolución","comentarioAntes":"Llegó con brotes inflamados","activo":true,
                 "sesiones":[{"id":"%s","descripcion":"Sesión 2 conservada","nuevaFoto":false},
                             {"id":"%s","descripcion":"Sesión 1 actualizada","nuevaFoto":true}]}
                """.formatted(idS2, idS1);

        mockMvc.perform(multipartPut("/api/resultados/{id}", id)
                        .file(datosJson(datos))
                        .file(foto("fotosSesiones", "nueva-s1.png"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Evolución"))
                .andExpect(jsonPath("$.fotoAntesUrl").value(urlAntes))
                .andExpect(jsonPath("$.sesiones.length()").value(2))
                .andExpect(jsonPath("$.sesiones[0].id").value(idS2))
                .andExpect(jsonPath("$.sesiones[0].descripcion").value("Sesión 2 conservada"))
                .andExpect(jsonPath("$.sesiones[0].fotoUrl").value(urlS2))
                .andExpect(jsonPath("$.sesiones[1].id").value(idS1))
                .andExpect(jsonPath("$.sesiones[1].descripcion").value("Sesión 1 actualizada"));

        String actualizado = mockMvc.perform(get("/api/admin/resultados/{id}", id)
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String fotoAntesFinal = JsonPath.read(actualizado, "$.fotoAntesUrl");
        String fotoSesion1Final = JsonPath.read(actualizado, "$.sesiones[0].fotoUrl");
        String fotoSesion2Final = JsonPath.read(actualizado, "$.sesiones[1].fotoUrl");
        assertThat(fotoAntesFinal).isEqualTo(urlAntes);
        assertThat(fotoSesion1Final).isEqualTo(urlS2);
        assertThat(fotoSesion2Final).isNotEqualTo(urlAntes)
                .isNotEqualTo(urlS1).isNotEqualTo(urlS2);
    }

    @Test
    void actualizarPuedeReemplazarFotoAntes() throws Exception {
        String id = crearCaso("Acné activo", 0, true);
        ResultadoCaso caso = casos.findById(UUID.fromString(id)).orElseThrow();
        String urlAnterior = caso.getFotoAntesUrl();
        String datos = """
                {"titulo":"Acné activo","comentarioAntes":"Comentario actualizado","sesiones":[]}
                """;

        mockMvc.perform(multipartPut("/api/resultados/{id}", id)
                        .file(datosJson(datos))
                        .file(foto("fotoAntes", "antes-nueva.png"))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.comentarioAntes").value("Comentario actualizado"))
                .andExpect(jsonPath("$.fotoAntesUrl").isNotEmpty());

        ResultadoCaso actualizado = casos.findById(UUID.fromString(id)).orElseThrow();
        assertThat(actualizado.getFotoAntesUrl()).isNotEqualTo(urlAnterior);
    }

    @Test
    void eliminarBorraCasoSesionesYMedia() throws Exception {
        String id = crearCaso("Acné activo", 1, true);
        UUID uuid = UUID.fromString(id);
        List<String> rutas = new ArrayList<>();
        rutas.add(jdbcTemplate.queryForObject(
                "SELECT foto_antes_url FROM resultado_casos WHERE id = ?", String.class, uuid));
        rutas.addAll(jdbcTemplate.queryForList(
                "SELECT foto_url FROM resultado_sesiones WHERE caso_id = ?", String.class, uuid));

        mockMvc.perform(delete("/api/resultados/{id}", id)
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/resultados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(get("/api/resultados/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Caso de resultados no encontrado"));
        mockMvc.perform(get("/api/admin/resultados")
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        assertThat(casos.findById(uuid)).isEmpty();
        Integer sesiones = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM resultado_sesiones WHERE caso_id = ?", Integer.class, uuid);
        assertThat(sesiones).isZero();
        rutas.forEach(ruta -> assertThat(Files.notExists(
                tempDir.resolve(ruta.replaceFirst("^/media/", "")))).isTrue());
    }

    @Test
    void escriturasRequierenAdminYPlantillaPublicaEstaAbierta() throws Exception {
        // La ruta SPA /resultados no exige autenticación en el backend (404 al no haber recurso estático).
        mockMvc.perform(get("/resultados"))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/resultados"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/admin/resultados"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/admin/resultados")
                        .with(user("ana").roles("USER")))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/resultados/" + UUID.randomUUID())
                        .with(csrf()))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/api/resultados/" + UUID.randomUUID())
                        .with(csrf())
                        .with(user("ana").roles("USER")))
                .andExpect(status().isForbidden());
    }

    private String crearCaso(String titulo, int numeroSesiones, boolean activo) throws Exception {
        StringBuilder sesiones = new StringBuilder();
        MockMultipartHttpServletRequestBuilder builder = multipart("/api/resultados")
                .file(foto("fotoAntes", "antes.png"))
                .with(csrf())
                .with(user("mely").roles("ADMIN"));
        for (int i = 0; i < numeroSesiones; i++) {
            if (i > 0) {
                sesiones.append(',');
            }
            sesiones.append("{\"id\":null,\"descripcion\":\"Sesión ").append(i + 1)
                    .append("\",\"nuevaFoto\":true}");
            builder.file(foto("fotosSesiones", "sesion" + (i + 1) + ".png"));
        }
        String datos = "{\"titulo\":\"" + titulo + "\",\"comentarioAntes\":\"Llegó con brotes\","
                + "\"activo\":" + activo + ",\"sesiones\":[" + sesiones + "]}";
        builder.file(datosJson(datos));
        MvcResult result = mockMvc.perform(builder)
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.id");
    }

    private MockMultipartFile datosJson(String json) {
        return new MockMultipartFile("datos", "", MediaType.APPLICATION_JSON_VALUE, json.getBytes());
    }

    private MockMultipartFile foto(String parte, String nombre) throws Exception {
        return new MockMultipartFile(parte, nombre, "image/png", fotoPng());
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
