package com.melyfaciales.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.melyfaciales.domain.Servicio;
import com.melyfaciales.repository.ResenaHuellaBloqueadaRepository;
import com.melyfaciales.repository.ResenaRepository;
import com.melyfaciales.repository.ServicioRepository;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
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
class ConcurrenciaInc07Test {

    private static final Path MEDIA_DIR = Path.of("target", "test-media");
    private static final byte[] FOTO_A;
    private static final byte[] FOTO_B;

    static {
        try {
            byte[] base = Files.readAllBytes(Path.of("src/test/resources/fixtures/foto-prueba.png"));
            FOTO_A = base;
            FOTO_B = java.util.Arrays.copyOf(base, base.length + 1);
            FOTO_B[FOTO_B.length - 1] = 42;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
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
    void limpiar() throws IOException {
        huellasBloqueadas.deleteAll();
        resenaRepository.deleteAll();
        servicioRepository.deleteAll();
        borrarMedia();
    }

    @AfterEach
    void limpiarMedia() throws IOException {
        borrarMedia();
    }

    @Test
    void dobleDeleteServicioDevuelve204Y404SinHuerfanos() throws Exception {
        MvcResult creado = mockMvc.perform(multipart("/api/servicios")
                        .file(datosJson("{\"nombre\":\"Facial concurrente\",\"incluye\":\"Limpieza\"}"))
                        .file(foto("foto.png", FOTO_A))
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andExpect(status().isCreated())
                .andReturn();
        String url = JsonPath.read(creado.getResponse().getContentAsString(), "$.imagenUrl");
        UUID id = UUID.fromString(JsonPath.read(creado.getResponse().getContentAsString(), "$.id"));
        assertThat(archivoDe(url)).exists();

        List<Integer> estados = ejecutarParalelo(
                () -> borrarServicio(id),
                () -> borrarServicio(id));

        assertThat(estados).containsExactlyInAnyOrder(204, 404);
        assertThat(estados).doesNotContain(500);
        assertThat(servicioRepository.count()).isZero();
        assertThat(conteo("servicio_fotos")).isZero();
        assertThat(archivosEnMedia()).isEmpty();
    }

    @Test
    void dobleDeleteResenaDevuelve204Y404ConUnaSolaHuellaSinHuerfanos() throws Exception {
        UUID servicioId = servicioRepository.save(new Servicio("Facial concurrente", "d", null, null, true)).getId();
        MvcResult creada = publicarResena(servicioId, FOTO_A);
        String cuerpo = creada.getResponse().getContentAsString();
        UUID id = UUID.fromString(JsonPath.read(cuerpo, "$.id"));
        String url = ((List<String>) JsonPath.read(cuerpo, "$.fotoUrls")).get(0);
        assertThat(archivoDe(url)).exists();

        List<Integer> estados = ejecutarParalelo(
                () -> borrarResena(id),
                () -> borrarResena(id));

        assertThat(estados).containsExactlyInAnyOrder(204, 404);
        assertThat(estados).doesNotContain(500);
        assertThat(resenaRepository.count()).isZero();
        assertThat(conteo("resena_fotos")).isZero();
        assertThat(conteo("resena_huellas_bloqueadas")).isEqualTo(1);
        assertThat(archivosEnMedia()).isEmpty();
    }

    @Test
    void doblePutResenaConMismoTokenSin500YMediaConsistente() throws Exception {
        UUID servicioId = servicioRepository.save(new Servicio("Facial concurrente", "d", null, null, true)).getId();
        MvcResult creada = publicarResena(servicioId, FOTO_A);
        String cuerpo = creada.getResponse().getContentAsString();
        UUID id = UUID.fromString(JsonPath.read(cuerpo, "$.id"));
        String token = JsonPath.read(cuerpo, "$.edicionToken");

        List<Integer> estados = ejecutarParalelo(
                () -> editarResena(id, servicioId, token, "Edicion concurrente A", FOTO_A),
                () -> editarResena(id, servicioId, token, "Edicion concurrente B", FOTO_B));

        assertThat(estados).doesNotContain(500);
        assertThat(estados).allSatisfy(estado ->
                assertThat(List.of(200, 404, 409)).contains(estado));

        String comentario = jdbcTemplate.queryForObject(
                "SELECT comentario FROM resenas WHERE id = ?", String.class, id);
        String url = jdbcTemplate.queryForObject(
                "SELECT url FROM resena_fotos WHERE resena_id = ?", String.class, id);
        assertThat(conteo("resena_fotos")).isEqualTo(1);
        assertThat(archivosEnMedia()).hasSize(1);
        assertThat(url).isNotNull();
        assertThat(archivoDe(url)).exists();
        byte[] bytes = Files.readAllBytes(archivoDe(url));
        if ("Edicion concurrente A".equals(comentario)) {
            assertThat(bytes).isEqualTo(FOTO_A);
        } else {
            assertThat(comentario).isEqualTo("Edicion concurrente B");
            assertThat(bytes).isEqualTo(FOTO_B);
        }
    }

    private MvcResult publicarResena(UUID servicioId, byte[] foto) throws Exception {
        return mockMvc.perform(multipart("/api/resenas")
                        .file(datosResena(servicioId, "Ana", "Ruiz", "Resena inicial", null, false))
                        .file(foto("inicial.png", foto))
                        .with(csrf()))
                .andExpect(status().isCreated())
                .andReturn();
    }

    private int borrarServicio(UUID id) throws Exception {
        return mockMvc.perform(delete("/api/servicios/{id}", id)
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andReturn().getResponse().getStatus();
    }

    private int borrarResena(UUID id) throws Exception {
        return mockMvc.perform(delete("/api/resenas/{id}", id)
                        .with(csrf())
                        .with(user("mely").roles("ADMIN")))
                .andReturn().getResponse().getStatus();
    }

    private int editarResena(UUID id, UUID servicioId, String token, String comentario, byte[] foto)
            throws Exception {
        return mockMvc.perform(multipartPut("/api/resenas/{id}", id)
                        .file(datosResena(servicioId, "Ana", "Ruiz", comentario, token, true))
                        .file(foto("edicion.png", foto))
                        .with(csrf()))
                .andReturn().getResponse().getStatus();
    }

    private List<Integer> ejecutarParalelo(Callable<Integer> primera, Callable<Integer> segunda) throws Exception {
        CountDownLatch listos = new CountDownLatch(2);
        CountDownLatch salida = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<Integer> f1 = pool.submit(sincronizada(primera, listos, salida));
            Future<Integer> f2 = pool.submit(sincronizada(segunda, listos, salida));
            assertThat(listos.await(20, TimeUnit.SECONDS)).isTrue();
            salida.countDown();
            return List.of(f1.get(30, TimeUnit.SECONDS), f2.get(30, TimeUnit.SECONDS));
        } finally {
            salida.countDown();
            pool.shutdownNow();
        }
    }

    private Callable<Integer> sincronizada(Callable<Integer> delegada, CountDownLatch listos,
                                           CountDownLatch salida) {
        return () -> {
            listos.countDown();
            assertThat(salida.await(20, TimeUnit.SECONDS)).isTrue();
            return delegada.call();
        };
    }

    private MockMultipartHttpServletRequestBuilder multipartPut(String plantilla, Object... variables) {
        var constructor = multipart(plantilla, variables);
        constructor.with(request -> {
            request.setMethod("PUT");
            return request;
        });
        return constructor;
    }

    private MockMultipartFile datosResena(UUID servicioId, String nombre, String apellido, String comentario,
                                          String token, boolean reemplazarFotos) {
        StringBuilder json = new StringBuilder()
                .append("{\"nombreClienta\":\"").append(nombre)
                .append("\",\"apellidoCliente\":\"").append(apellido)
                .append("\",\"servicioIds\":[\"").append(servicioId)
                .append("\"],\"opcionIds\":[],\"valoracion\":5,\"comentario\":\"").append(comentario).append('"');
        if (token != null) {
            json.append(",\"tokenEdicion\":\"").append(token)
                    .append("\",\"reemplazarFotos\":").append(reemplazarFotos);
        }
        json.append('}');
        return new MockMultipartFile("datos", "", MediaType.APPLICATION_JSON_VALUE,
                json.toString().getBytes(StandardCharsets.UTF_8));
    }

    private MockMultipartFile datosJson(String json) {
        return new MockMultipartFile("datos", "", MediaType.APPLICATION_JSON_VALUE,
                json.getBytes(StandardCharsets.UTF_8));
    }

    private MockMultipartFile foto(String nombre, byte[] bytes) {
        return new MockMultipartFile("fotos", nombre, "image/png", bytes);
    }

    private Path archivoDe(String url) {
        return Path.of(".").resolve(url.replaceFirst("^/media/", "target/test-media/")).normalize();
    }

    private List<Path> archivosEnMedia() throws IOException {
        if (!Files.isDirectory(MEDIA_DIR)) {
            return List.of();
        }
        try (Stream<Path> flujo = Files.walk(MEDIA_DIR)) {
            return flujo.filter(Files::isRegularFile).toList();
        }
    }

    private void borrarMedia() throws IOException {
        if (!Files.exists(MEDIA_DIR)) {
            return;
        }
        try (Stream<Path> flujo = Files.walk(MEDIA_DIR)) {
            for (Path ruta : flujo.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(ruta);
            }
        }
    }

    private int conteo(String tabla) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + tabla, Integer.class);
    }
}
