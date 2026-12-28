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
import com.melyfaciales.domain.ServicioOpcion;
import com.melyfaciales.repository.AdministradoraRepository;
import com.melyfaciales.repository.ResenaHuellaBloqueadaRepository;
import com.melyfaciales.repository.ResenaRepository;
import com.melyfaciales.repository.ServicioRepository;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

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
    private ResenaHuellaBloqueadaRepository huellasBloqueadas;

    @Autowired
    private AdministradoraRepository administradoraRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private UUID servicioId;
    private UUID servicioConOpcionesId;
    private UUID opcionId;

    @BeforeEach
    void setUp() {
        huellasBloqueadas.deleteAll();
        resenaRepository.deleteAll();
        servicioRepository.deleteAll();
        Servicio servicio = new Servicio("Facial prueba", "desc", "img.jpg", null, true);
        servicioId = servicioRepository.save(servicio).getId();
        Servicio conOpciones = new Servicio("Tratamientos Extra", "desc", null, null, true);
        conOpciones.agregarOpcion(new ServicioOpcion("Piel grasa", "desc", null, 0, true));
        servicioRepository.saveAndFlush(conOpciones);
        servicioConOpcionesId = conOpciones.getId();
        opcionId = conOpciones.getOpciones().get(0).getId();
        if (administradoraRepository.findByUsuario("mely").isEmpty()) {
            administradoraRepository.save(new Administradora("mely", "Mely", Rol.ADMIN));
        }
    }

    @Test
    void postValidoCreaResena() throws Exception {
        MvcResult result = publicarResena(1);

        String content = result.getResponse().getContentAsString();
        assertThat((String) JsonPath.read(content, "$.nombreClienta")).isEqualTo("Ana");
        assertThat((String) JsonPath.read(content, "$.apellidoCliente")).isEqualTo("Ruiz");
        assertThat((String) JsonPath.read(content, "$.nombreServicio")).isEqualTo("Facial prueba");
        List<String> urls = JsonPath.read(content, "$.fotoUrls");
        assertThat(urls).hasSize(1);
        assertThat(urls.get(0)).startsWith("/media/fotos/");
        assertThat(JsonPath.<List<String>>read(content, "$.servicios")).containsExactly("Facial prueba");
        assertThat(JsonPath.<List<String>>read(content, "$.opciones")).isEmpty();
        assertThat(result.getResponse().getHeader("Location"))
                .isEqualTo("/api/resenas/" + JsonPath.read(content, "$.id"));
    }

    @Test
    void postSinFotoCreaResenaSinFotos() throws Exception {
        MvcResult result = publicarResena(0);

        List<String> urls = JsonPath.read(result.getResponse().getContentAsString(), "$.fotoUrls");
        assertThat(urls).isEmpty();
    }

    @Test
    void postHastaTresFotosCreaResena() throws Exception {
        MvcResult result = publicarResena(3);

        List<String> urls = JsonPath.read(result.getResponse().getContentAsString(), "$.fotoUrls");
        assertThat(urls).hasSize(3);
        assertThat(urls).allSatisfy(url -> assertThat(url).startsWith("/media/fotos/"));
    }

    @Test
    void postVariosServiciosYOpcionesGuardaRelaciones() throws Exception {
        MvcResult result = mockMvc.perform(multipart("/api/resenas")
                        .file(datos("Ana", "Ruiz", List.of(servicioId, servicioConOpcionesId),
                                List.of(opcionId), 5, "Excelente", ""))
                        .file(fotoValida("foto.png"))
                        .with(csrf()))
                .andExpect(status().isCreated())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        assertThat(JsonPath.<List<String>>read(content, "$.servicios"))
                .containsExactly("Facial prueba", "Tratamientos Extra");
        assertThat(JsonPath.<List<String>>read(content, "$.opciones")).containsExactly("Piel grasa");
        UUID id = UUID.fromString(JsonPath.read(content, "$.id"));
        Integer filasServicios = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM resena_servicios WHERE resena_id = ?", Integer.class, id);
        Integer filasOpciones = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM resena_opciones WHERE resena_id = ?", Integer.class, id);
        assertThat(filasServicios).isEqualTo(2);
        assertThat(filasOpciones).isEqualTo(1);
    }

    @Test
    void editarServicioConOpcionReferenciadaConservaElMismoId() throws Exception {
        UUID resenaId = publicarResenaConOpcion();

        MvcResult result = mockMvc.perform(multipartPut("/api/servicios/{id}", servicioConOpcionesId)
                        .file(datosServicioConOpcion(opcionId, "Piel grasa editable", true))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.opciones[0].id").value(opcionId.toString()))
                .andExpect(jsonPath("$.opciones[0].nombre").value("Piel grasa editable"))
                .andReturn();

        assertThat(result.getResponse().getContentAsString()).contains(opcionId.toString());
        Integer filas = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM resena_opciones WHERE resena_id = ? AND opcion_id = ?",
                Integer.class, resenaId, opcionId);
        assertThat(filas).isEqualTo(1);
        mockMvc.perform(get("/api/resenas/{id}", resenaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.opciones[0]").value("Piel grasa editable"));
    }

    @Test
    void editarServicioDesactivaOpcionReferenciadaSinBorrarla() throws Exception {
        UUID resenaId = publicarResenaConOpcion();

        mockMvc.perform(multipartPut("/api/servicios/{id}", servicioConOpcionesId)
                        .file(datosServicioConOpcion(opcionId, "Piel grasa", false))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.opciones[0].id").value(opcionId.toString()))
                .andExpect(jsonPath("$.opciones[0].activo").value(false));

        Integer filasServicio = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM servicio_opciones WHERE id = ?", Integer.class, opcionId);
        Integer filasResena = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM resena_opciones WHERE resena_id = ? AND opcion_id = ?",
                Integer.class, resenaId, opcionId);
        assertThat(filasServicio).isEqualTo(1);
        assertThat(filasResena).isEqualTo(1);

        mockMvc.perform(get("/api/servicios/{id}", servicioConOpcionesId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.opciones.length()").value(0));

        mockMvc.perform(get("/api/admin/servicios/{id}", servicioConOpcionesId)
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.opciones.length()").value(1))
                .andExpect(jsonPath("$.opciones[0].id").value(opcionId.toString()))
                .andExpect(jsonPath("$.opciones[0].activo").value(false));
    }

    @Test
    void editarServicioConOpcionDeOtroServicioDevuelve400() throws Exception {
        Servicio otro = new Servicio("Otro tratamiento", "desc", null, null, true);
        otro.agregarOpcion(new ServicioOpcion("Otra opcion", "d", null, 0, true));
        servicioRepository.saveAndFlush(otro);
        UUID opcionAjena = otro.getOpciones().get(0).getId();

        mockMvc.perform(multipartPut("/api/servicios/{id}", servicioConOpcionesId)
                        .file(datosServicioConOpcion(opcionAjena, "Piel grasa", true))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("La opción no pertenece al servicio"));
    }

    @Test
    void postServicioConOpcionesSinOpcionDevuelve400() throws Exception {
        mockMvc.perform(multipart("/api/resenas")
                        .file(datos("Ana", "Ruiz", List.of(servicioConOpcionesId), List.of(),
                                5, "Excelente", ""))
                        .with(csrf()))
                .andExpect(status().isBadRequest());
        assertThat(resenaRepository.count()).isZero();
    }

    @Test
    void postOpcionDeServicioNoSeleccionadoDevuelve400() throws Exception {
        mockMvc.perform(multipart("/api/resenas")
                        .file(datos("Ana", "Ruiz", List.of(servicioId), List.of(opcionId),
                                5, "Excelente", ""))
                        .with(csrf()))
                .andExpect(status().isBadRequest());
        assertThat(resenaRepository.count()).isZero();
    }

    @Test
    void postCuatroFotosDevuelve400() throws Exception {
        var peticion = multipart("/api/resenas")
                .file(datos("Ana", "Ruiz", servicioId, 5, "Excelente", ""));
        for (int i = 0; i < 4; i++) {
            peticion.file(fotoValida("foto" + i + ".png"));
        }

        mockMvc.perform(peticion.with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("Máximo 3 fotos por reseña"))
                .andExpect(jsonPath("$.campos").exists());
        assertThat(resenaRepository.count()).isZero();
    }

    @Test
    void postFotoInvalidaDevuelve400() throws Exception {
        MockMultipartFile fotoMala = new MockMultipartFile("fotos", "foto.png", "image/png",
                "no-es-imagen".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/api/resenas")
                        .file(datos("Ana", "Ruiz", servicioId, 5, "Excelente", ""))
                        .file(fotoMala)
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void postDatosInvalidosDevuelve400() throws Exception {
        mockMvc.perform(multipart("/api/resenas")
                        .file(datos("", "", servicioId, 6, "", ""))
                        .file(fotoValida("foto.png"))
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void postApellidoVacioDevuelve400() throws Exception {
        mockMvc.perform(multipart("/api/resenas")
                        .file(datos("Ana", "", servicioId, 5, "Excelente", ""))
                        .file(fotoValida("foto.png"))
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void postServicioInexistenteDevuelve404() throws Exception {
        mockMvc.perform(multipart("/api/resenas")
                        .file(datos("Ana", "Ruiz", UUID.randomUUID(), 5, "Excelente", ""))
                        .file(fotoValida("foto.png"))
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void postServicioInactivoDevuelve404() throws Exception {
        Servicio inactivo = servicioRepository.save(new Servicio("Inactivo", "d", null, null, false));
        mockMvc.perform(multipart("/api/resenas")
                        .file(datos("Ana", "Ruiz", inactivo.getId(), 5, "Excelente", ""))
                        .file(fotoValida("foto.png"))
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void postSinCsrfDevuelve403() throws Exception {
        mockMvc.perform(multipart("/api/resenas")
                        .file(datos("Ana", "Ruiz", servicioId, 5, "Excelente", ""))
                        .file(fotoValida("foto.png")))
                .andExpect(status().isForbidden());
    }

    @Test
    void postConHoneypotDevuelve400YNoPersiste() throws Exception {
        mockMvc.perform(multipart("/api/resenas")
                        .file(datos("Ana", "Ruiz", servicioId, 5, "Excelente", "soy-bot"))
                        .file(fotoValida("foto.png"))
                        .with(csrf()))
                .andExpect(status().isBadRequest());
        assertThat(resenaRepository.count()).isZero();
    }

    @Test
    void deleteSinAutenticacionDevuelve401Json() throws Exception {
        UUID id = crearResena(1);
        mockMvc.perform(delete("/api/resenas/{id}", id).with(csrf()))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("No autenticado"));
        assertThat(resenaRepository.existsById(id)).isTrue();
    }

    @Test
    void deleteConUsuarioNoAdminDevuelve403Json() throws Exception {
        UUID id = crearResena(1);
        mockMvc.perform(delete("/api/resenas/{id}", id)
                        .with(csrf())
                        .with(user("ana").roles("USER")))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje").value("Acceso denegado"));
        assertThat(resenaRepository.existsById(id)).isTrue();
    }

    @Test
    void deleteConAdminEliminaFilasYArchivosYDevuelve204() throws Exception {
        MvcResult creada = publicarResena(2);
        String content = creada.getResponse().getContentAsString();
        UUID id = UUID.fromString(JsonPath.read(content, "$.id"));
        List<String> urls = JsonPath.read(content, "$.fotoUrls");
        Integer filasAntes = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM resena_fotos WHERE resena_id = ?", Integer.class, id);
        assertThat(filasAntes).isEqualTo(2);

        mockMvc.perform(delete("/api/resenas/{id}", id)
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isNoContent());

        assertThat(resenaRepository.existsById(id)).isFalse();
        Integer filasDespues = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM resena_fotos WHERE resena_id = ?", Integer.class, id);
        assertThat(filasDespues).isZero();
        urls.forEach(url -> assertThat(Files.notExists(
                Path.of("target/test-media", url.replaceFirst("^/media/", "")))).isTrue());
    }

    @Test
    void adminEliminaUnaResenaYLaMismaPersonaNoPuedeVolverAPublicar() throws Exception {
        UUID id = crearResena(0);
        String huella = jdbcTemplate.queryForObject(
                "SELECT huella_persona FROM resenas WHERE id = ?", String.class, id);
        assertThat(huella).isNotBlank();

        mockMvc.perform(delete("/api/resenas/{id}", id)
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isNoContent());

        assertThat(resenaRepository.existsById(id)).isFalse();
        assertThat(huellasBloqueadas.existsById(huella)).isTrue();

        mockMvc.perform(multipart("/api/resenas")
                        .file(datos("Ana", "Ruiz", servicioId, 5, "Otra reseña", ""))
                        .with(csrf())
                        .with(request -> { request.setRemoteAddr("10.0.0.2"); return request; }))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Solo se permite una reseña por persona."));
        assertThat(resenaRepository.count()).isZero();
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
        UUID id = crearResena(1);

        mockMvc.perform(get("/api/resenas/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.nombreClienta").value("Ana"))
                .andExpect(jsonPath("$.apellidoCliente").value("Ruiz"))
                .andExpect(jsonPath("$.fotoUrls.length()").value(1))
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

    @Test
    void postDevuelveTokenDeEdicionPeroLaListaNoLoExpone() throws Exception {
        MvcResult creada = publicarResena(1);
        String contenido = creada.getResponse().getContentAsString();
        assertThat((String) JsonPath.read(contenido, "$.edicionToken")).isNotBlank();
        assertThat((String) JsonPath.read(contenido, "$.editableHasta")).isNotBlank();

        mockMvc.perform(get("/api/resenas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].edicionToken").doesNotExist())
                .andExpect(jsonPath("$[0].tokenEdicionHash").doesNotExist());
    }

    @Test
    void putConTokenValidoEditaTodosLosCampos() throws Exception {
        String contenido = publicarResena(1).getResponse().getContentAsString();
        UUID id = UUID.fromString(JsonPath.read(contenido, "$.id"));
        String token = JsonPath.read(contenido, "$.edicionToken");

        mockMvc.perform(multipart(HttpMethod.PUT, "/api/resenas/{id}", id)
                        .file(datosEdicion("Ana Maria", "Ruiz", List.of(servicioId), List.of(),
                                4, "Comentario actualizado", token, false))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.nombreClienta").value("Ana Maria"))
                .andExpect(jsonPath("$.apellidoCliente").value("Ruiz"))
                .andExpect(jsonPath("$.valoracion").value(4))
                .andExpect(jsonPath("$.comentario").value("Comentario actualizado"))
                .andExpect(jsonPath("$.fotoUrls.length()").value(1));
    }

    @Test
    void putRechazaTokenInvalidoYObligatorio() throws Exception {
        String contenido = publicarResena(0).getResponse().getContentAsString();
        UUID id = UUID.fromString(JsonPath.read(contenido, "$.id"));

        mockMvc.perform(multipart(HttpMethod.PUT, "/api/resenas/{id}", id)
                        .file(datosEdicion("Ana", "Ruiz", List.of(servicioId), List.of(),
                                5, "Otro comentario", "", false))
                        .with(csrf()))
                .andExpect(status().isBadRequest());

        mockMvc.perform(multipart(HttpMethod.PUT, "/api/resenas/{id}", id)
                        .file(datosEdicion("Ana", "Ruiz", List.of(servicioId), List.of(),
                                5, "Otro comentario", "token-incorrecto", false))
                        .with(csrf()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.mensaje").value("Token de edición inválido"));
    }

    private MvcResult publicarResena(int cantidadFotos) throws Exception {
        var peticion = multipart("/api/resenas")
                .file(datos("Ana", "Ruiz", servicioId, 5, "Excelente", ""));
        for (int i = 0; i < cantidadFotos; i++) {
            peticion.file(fotoValida("foto" + i + ".png"));
        }
        return mockMvc.perform(peticion.with(csrf()))
                .andExpect(status().isCreated())
                .andReturn();
    }

    private UUID crearResena(int cantidadFotos) throws Exception {
        String content = publicarResena(cantidadFotos).getResponse().getContentAsString();
        return UUID.fromString(JsonPath.read(content, "$.id"));
    }

    private MockMultipartFile datos(String nombre, String apellido, UUID servicio, int valoracion,
                                    String comentario, String honeypot) {
        return datos(nombre, apellido, List.of(servicio), List.of(), valoracion, comentario, honeypot);
    }

    private MockMultipartFile datos(String nombre, String apellido, List<UUID> servicios, List<UUID> opciones,
                                    int valoracion, String comentario, String honeypot) {
        String json = "{\"nombreClienta\":\"" + nombre + "\",\"apellidoCliente\":\"" + apellido
                + "\",\"servicioIds\":" + uuids(servicios)
                + ",\"opcionIds\":" + uuids(opciones)
                + ",\"valoracion\":" + valoracion
                + ",\"comentario\":\"" + comentario + "\",\"honeypot\":\"" + honeypot + "\"}";
        return new MockMultipartFile("datos", "", MediaType.APPLICATION_JSON_VALUE,
                json.getBytes(StandardCharsets.UTF_8));
    }

    private MockMultipartFile datosEdicion(String nombre, String apellido, List<UUID> servicios,
                                           List<UUID> opciones, int valoracion, String comentario,
                                           String tokenEdicion, boolean reemplazarFotos) {
        String json = "{\"nombreClienta\":\"" + nombre + "\",\"apellidoCliente\":\"" + apellido
                + "\",\"servicioIds\":" + uuids(servicios)
                + ",\"opcionIds\":" + uuids(opciones)
                + ",\"valoracion\":" + valoracion
                + ",\"comentario\":\"" + comentario + "\""
                + ",\"tokenEdicion\":\"" + tokenEdicion + "\""
                + ",\"reemplazarFotos\":" + reemplazarFotos + "}";
        return new MockMultipartFile("datos", "", MediaType.APPLICATION_JSON_VALUE,
                json.getBytes(StandardCharsets.UTF_8));
    }

    private String uuids(List<UUID> ids) {
        return ids.stream().map(id -> "\"" + id + "\"").collect(java.util.stream.Collectors.joining(",", "[", "]"));
    }

    private UUID publicarResenaConOpcion() throws Exception {
        MvcResult result = mockMvc.perform(multipart("/api/resenas")
                        .file(datos("Ana", "Ruiz", List.of(servicioConOpcionesId), List.of(opcionId),
                                5, "Excelente", ""))
                        .with(csrf()))
                .andExpect(status().isCreated())
                .andReturn();
        return UUID.fromString(JsonPath.read(result.getResponse().getContentAsString(), "$.id"));
    }

    private MockMultipartFile datosServicioConOpcion(UUID idOpcion, String nombre, boolean activo) {
        String json = """
                {"nombre":"Tratamientos Extra","descripcion":"desc","incluye":null,
                 "precio":10,"orden":0,"activo":true,
                 "opciones":[{"id":"%s","nombre":"%s","descripcion":"d2","incluye":"i2",
                              "orden":0,"activo":%b}]}
                """.formatted(idOpcion, nombre, activo);
        return new MockMultipartFile("datos", "", MediaType.APPLICATION_JSON_VALUE,
                json.getBytes(StandardCharsets.UTF_8));
    }

    private MockMultipartHttpServletRequestBuilder multipartPut(String urlTemplate, Object... uriVars) {
        MockMultipartHttpServletRequestBuilder builder = multipart(urlTemplate, uriVars);
        builder.with(request -> {
            request.setMethod("PUT");
            return request;
        });
        return builder;
    }

    private MockMultipartFile fotoValida(String nombre) throws Exception {
        byte[] png = Files.readAllBytes(Path.of("src/test/resources/fixtures/foto-prueba.png"));
        return new MockMultipartFile("fotos", nombre, "image/png", png);
    }
}
