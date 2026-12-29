package com.melyfaciales.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.melyfaciales.domain.EstadoResena;
import com.melyfaciales.domain.Resena;
import com.melyfaciales.domain.ResenaFoto;
import com.melyfaciales.domain.Servicio;
import com.melyfaciales.domain.ServicioOpcion;
import com.melyfaciales.dto.request.CrearResenaRequest;
import com.melyfaciales.dto.request.EditarResenaRequest;
import com.melyfaciales.dto.response.ResenaCreadaResponse;
import com.melyfaciales.dto.response.ResenaResponse;
import com.melyfaciales.infrastructure.MediaStorage;
import com.melyfaciales.repository.ResenaHuellaBloqueadaRepository;
import com.melyfaciales.repository.ResenaRepository;
import com.melyfaciales.repository.ServicioOpcionRepository;
import com.melyfaciales.repository.ServicioRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

class ResenaServiceTest {

    private static ResenaHuellaBloqueadaRepository huellas() {
        return mock(ResenaHuellaBloqueadaRepository.class);
    }

    @Test
    void listaPublicadasConDatos() {
        ResenaRepository repo = mock(ResenaRepository.class);
        ServicioRepository servicios = mock(ServicioRepository.class);
        ServicioOpcionRepository opciones = mock(ServicioOpcionRepository.class);
        MediaStorage media = mock(MediaStorage.class);
        Servicio s = new Servicio("Facial", "d", null, null, true);
        ServicioOpcion opcion = new ServicioOpcion("Manual", null, null, 1, true);
        s.agregarOpcion(opcion);
        Resena r = new Resena(s, "Ana", "Ruiz", 5, "Bien", EstadoResena.PUBLICADA);
        r.agregarServicio(s);
        r.agregarOpcion(opcion);
        r.agregarFoto(new ResenaFoto("/media/fotos/1.png", 0));
        when(repo.findByEstadoOrderByFechaDescIdDesc(EstadoResena.PUBLICADA)).thenReturn(List.of(r));

        List<ResenaResponse> dtos = new ResenaService(repo, huellas(), servicios, opciones, media).listarPublicadas();

        assertEquals(1, dtos.size());
        assertEquals("Ana", dtos.get(0).nombreClienta());
        assertEquals("Ruiz", dtos.get(0).apellidoCliente());
        assertEquals(List.of("/media/fotos/1.png"), dtos.get(0).fotoUrls());
        assertEquals("Facial", dtos.get(0).nombreServicio());
        assertEquals(List.of("Facial"), dtos.get(0).servicios());
        assertEquals(List.of("Manual"), dtos.get(0).opciones());
    }

    @Test
    void listaPublicadasVacia() {
        ResenaRepository repo = mock(ResenaRepository.class);
        when(repo.findByEstadoOrderByFechaDescIdDesc(EstadoResena.PUBLICADA)).thenReturn(List.of());

        assertTrue(new ResenaService(repo, huellas(), mock(ServicioRepository.class),
                mock(ServicioOpcionRepository.class), mock(MediaStorage.class)).listarPublicadas().isEmpty());
    }

    @Test
    void publicarGuardaFotosYMapea() {
        ResenaRepository repo = mock(ResenaRepository.class);
        ServicioRepository servicios = mock(ServicioRepository.class);
        ServicioOpcionRepository opciones = mock(ServicioOpcionRepository.class);
        MediaStorage media = mock(MediaStorage.class);
        UUID servicioId = UUID.randomUUID();
        Servicio s = new Servicio("Facial", "d", null, null, true);
        when(servicios.findById(servicioId)).thenReturn(Optional.of(s));
        when(media.guardarFoto(any(), any())).thenReturn("/media/fotos/1.png", "/media/fotos/2.png");
        when(repo.save(any(Resena.class))).thenAnswer(inv -> inv.getArgument(0));
        when(repo.existsByEstadoAndHuellaPersona(eq(EstadoResena.PUBLICADA), anyString())).thenReturn(false);
        when(repo.countByIpEnvioAndFechaAfter(eq("127.0.0.1"), any(Instant.class))).thenReturn(0L);

        CrearResenaRequest req = new CrearResenaRequest("Ana", "Ruiz", List.of(servicioId), List.of(),
                5, "Excelente", "");
        ResenaCreadaResponse dto = new ResenaService(repo, huellas(), servicios, opciones, media).publicar(
                req,
                List.of(new byte[] {1}, new byte[] {2}),
                List.of("uno.png", "dos.png"),
                "127.0.0.1");

        assertEquals("Ana", dto.nombreClienta());
        assertEquals("Ruiz", dto.apellidoCliente());
        assertEquals("Facial", dto.nombreServicio());
        assertEquals(List.of("Facial"), dto.servicios());
        assertTrue(dto.opciones().isEmpty());
        assertEquals(List.of("/media/fotos/1.png", "/media/fotos/2.png"), dto.fotoUrls());
        verify(media, times(2)).guardarFoto(any(), any());
        ArgumentCaptor<Resena> captor = ArgumentCaptor.forClass(Resena.class);
        verify(repo).save(captor.capture());
        assertEquals("127.0.0.1", captor.getValue().getIpEnvio());
        assertEquals(64, captor.getValue().getHuellaPersona().length());
    }

    @Test
    void publicarSinFotosNoGuardaArchivos() {
        ResenaRepository repo = mock(ResenaRepository.class);
        ServicioRepository servicios = mock(ServicioRepository.class);
        MediaStorage media = mock(MediaStorage.class);
        UUID servicioId = UUID.randomUUID();
        when(servicios.findById(servicioId)).thenReturn(Optional.of(new Servicio("Facial", "d", null, null, true)));
        when(repo.save(any(Resena.class))).thenAnswer(inv -> inv.getArgument(0));
        when(repo.existsByEstadoAndHuellaPersona(eq(EstadoResena.PUBLICADA), anyString())).thenReturn(false);

        CrearResenaRequest req = new CrearResenaRequest("Ana", "Ruiz", List.of(servicioId), List.of(),
                5, "Excelente", "");
        ResenaCreadaResponse dto = new ResenaService(repo, huellas(), servicios, mock(ServicioOpcionRepository.class), media)
                .publicar(req, List.of(), List.of(), null);

        assertTrue(dto.fotoUrls().isEmpty());
        verify(media, never()).guardarFoto(any(), any());
        verify(repo).save(any(Resena.class));
        verify(repo, never()).countByIpEnvioAndFechaAfter(anyString(), any(Instant.class));
    }

    @Test
    void publicarGuardaVariosServiciosYOpciones() {
        ResenaRepository repo = mock(ResenaRepository.class);
        ServicioRepository servicios = mock(ServicioRepository.class);
        ServicioOpcionRepository opciones = mock(ServicioOpcionRepository.class);
        MediaStorage media = mock(MediaStorage.class);
        UUID idUno = UUID.randomUUID();
        UUID idDos = UUID.randomUUID();
        UUID idOpcion = UUID.randomUUID();
        Servicio uno = mock(Servicio.class);
        when(uno.getId()).thenReturn(idUno);
        when(uno.getNombre()).thenReturn("Limpieza");
        when(uno.isActivo()).thenReturn(true);
        Servicio dos = mock(Servicio.class);
        when(dos.getId()).thenReturn(idDos);
        when(dos.getNombre()).thenReturn("Masajes");
        when(dos.isActivo()).thenReturn(true);
        ServicioOpcion opcion = mock(ServicioOpcion.class);
        when(opcion.getId()).thenReturn(idOpcion);
        when(opcion.getServicio()).thenReturn(dos);
        when(opcion.isActivo()).thenReturn(true);
        when(opcion.getNombre()).thenReturn("Manual");
        when(dos.getOpciones()).thenReturn(List.of(opcion));
        when(servicios.findById(idUno)).thenReturn(Optional.of(uno));
        when(servicios.findById(idDos)).thenReturn(Optional.of(dos));
        when(opciones.findAllById(List.of(idOpcion))).thenReturn(List.of(opcion));
        when(repo.save(any(Resena.class))).thenAnswer(inv -> inv.getArgument(0));
        when(repo.existsByEstadoAndHuellaPersona(eq(EstadoResena.PUBLICADA), anyString())).thenReturn(false);

        CrearResenaRequest req = new CrearResenaRequest("Ana", "Ruiz", List.of(idUno, idDos),
                List.of(idOpcion), 5, "Excelente", "");
        ResenaCreadaResponse dto = new ResenaService(repo, huellas(), servicios, opciones, media).publicar(req, List.of(), List.of(), "127.0.0.1");

        assertEquals(List.of("Limpieza", "Masajes"), dto.servicios());
        assertEquals(List.of("Manual"), dto.opciones());
        verify(repo).save(any(Resena.class));
    }

    @Test
    void publicarRechazaMasDeTresFotos() {
        ResenaRepository repo = mock(ResenaRepository.class);
        ServicioRepository servicios = mock(ServicioRepository.class);
        MediaStorage media = mock(MediaStorage.class);
        CrearResenaRequest req = new CrearResenaRequest("Ana", "Ruiz", List.of(UUID.randomUUID()), List.of(),
                5, "Excelente", "");

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> new ResenaService(repo, huellas(), servicios, mock(ServicioOpcionRepository.class), media).publicar(
                        req,
                        List.of(new byte[] {1}, new byte[] {1}, new byte[] {1}, new byte[] {1}),
                        List.of("1.png", "2.png", "3.png", "4.png"),
                        "127.0.0.1"));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        assertEquals("Máximo 3 fotos por reseña", error.getReason());
        verify(media, never()).guardarFoto(any(), any());
        verify(repo, never()).save(any());
    }

    @Test
    void publicarRechazaSinServicios() {
        ResenaRepository repo = mock(ResenaRepository.class);
        MediaStorage media = mock(MediaStorage.class);
        CrearResenaRequest req = new CrearResenaRequest("Ana", "Ruiz", List.of(), List.of(), 5, "Excelente", "");

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> new ResenaService(repo, huellas(), mock(ServicioRepository.class),
                        mock(ServicioOpcionRepository.class), media).publicar(req, List.of(), List.of(), "127.0.0.1"));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(repo, never()).save(any());
    }

    @Test
    void publicarRechazaServicioConOpcionesSinOpcion() {
        ResenaRepository repo = mock(ResenaRepository.class);
        ServicioRepository servicios = mock(ServicioRepository.class);
        MediaStorage media = mock(MediaStorage.class);
        UUID servicioId = UUID.randomUUID();
        Servicio s = new Servicio("Tratamientos Extra", "d", null, null, true);
        s.agregarOpcion(new ServicioOpcion("Piel grasa", null, null, 0, true));
        when(servicios.findById(servicioId)).thenReturn(Optional.of(s));
        when(repo.existsByEstadoAndHuellaPersona(eq(EstadoResena.PUBLICADA), anyString())).thenReturn(false);
        CrearResenaRequest req = new CrearResenaRequest("Ana", "Ruiz", List.of(servicioId), List.of(),
                5, "Excelente", "");

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> new ResenaService(repo, huellas(), servicios, mock(ServicioOpcionRepository.class), media)
                        .publicar(req, List.of(), List.of(), "127.0.0.1"));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        assertEquals("Selecciona una opción para Tratamientos Extra", error.getReason());
        verify(repo, never()).save(any());
    }

    @Test
    void publicarRechazaOpcionDeOtroServicio() {
        ResenaRepository repo = mock(ResenaRepository.class);
        ServicioRepository servicios = mock(ServicioRepository.class);
        ServicioOpcionRepository opciones = mock(ServicioOpcionRepository.class);
        MediaStorage media = mock(MediaStorage.class);
        UUID servicioId = UUID.randomUUID();
        UUID otroId = UUID.randomUUID();
        UUID opcionId = UUID.randomUUID();
        Servicio seleccionado = new Servicio("Limpieza", "d", null, null, true);
        Servicio otro = mock(Servicio.class);
        when(otro.getId()).thenReturn(otroId);
        ServicioOpcion opcion = mock(ServicioOpcion.class);
        when(opcion.getServicio()).thenReturn(otro);
        when(opcion.isActivo()).thenReturn(true);
        when(servicios.findById(servicioId)).thenReturn(Optional.of(seleccionado));
        when(opciones.findAllById(List.of(opcionId))).thenReturn(List.of(opcion));
        when(repo.existsByEstadoAndHuellaPersona(eq(EstadoResena.PUBLICADA), anyString())).thenReturn(false);
        CrearResenaRequest req = new CrearResenaRequest("Ana", "Ruiz", List.of(servicioId),
                List.of(opcionId), 5, "Excelente", "");

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> new ResenaService(repo, huellas(), servicios, opciones, media).publicar(req, List.of(), List.of(), "127.0.0.1"));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        assertEquals("Las opciones deben pertenecer a los servicios seleccionados", error.getReason());
        verify(repo, never()).save(any());
    }

    @Test
    void publicarRechazaHoneypot() {
        ResenaRepository repo = mock(ResenaRepository.class);
        MediaStorage media = mock(MediaStorage.class);
        CrearResenaRequest req = new CrearResenaRequest("Ana", "Ruiz", List.of(UUID.randomUUID()), List.of(),
                5, "ok", "bot");

        assertThrows(ResponseStatusException.class,
                () -> new ResenaService(repo, huellas(), mock(ServicioRepository.class),
                        mock(ServicioOpcionRepository.class), media).publicar(req, List.of(), List.of(), "127.0.0.1"));
        verify(media, never()).guardarFoto(any(), any());
        verify(repo, never()).save(any());
    }

    @Test
    void publicarRechazaDuplicadoPorHuella() {
        ResenaRepository repo = mock(ResenaRepository.class);
        ServicioRepository servicios = mock(ServicioRepository.class);
        MediaStorage media = mock(MediaStorage.class);
        when(repo.existsByEstadoAndHuellaPersona(eq(EstadoResena.PUBLICADA), anyString())).thenReturn(true);
        CrearResenaRequest req = new CrearResenaRequest("  Ana  ", "Ruíz  Pérez ", List.of(UUID.randomUUID()), List.of(),
                5, "Excelente", "");

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> new ResenaService(repo, huellas(), servicios, mock(ServicioOpcionRepository.class), media)
                        .publicar(req, List.of(), List.of(), "127.0.0.1"));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        assertEquals("Solo se permite una reseña por persona.", error.getReason());
        verify(repo, never()).save(any());
    }

    @Test
    void publicarRechazaRateLimitPorIp() {
        ResenaRepository repo = mock(ResenaRepository.class);
        ServicioRepository servicios = mock(ServicioRepository.class);
        MediaStorage media = mock(MediaStorage.class);
        when(repo.countByIpEnvioAndFechaAfter(eq("127.0.0.1"), any(Instant.class))).thenReturn(1L);
        CrearResenaRequest req = new CrearResenaRequest("Ana", "Ruiz", List.of(UUID.randomUUID()), List.of(),
                5, "Excelente", "");

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> new ResenaService(repo, huellas(), servicios, mock(ServicioOpcionRepository.class), media)
                        .publicar(req, List.of(), List.of(), "127.0.0.1"));

        assertEquals(HttpStatus.TOO_MANY_REQUESTS, error.getStatusCode());
        assertEquals("Solo se permite una reseña por persona.", error.getReason());
        verify(repo, never()).existsByEstadoAndHuellaPersona(any(), anyString());
        verify(repo, never()).save(any());
    }

    @Test
    void publicarConIpNulaNoAplicaRateLimit() {
        ResenaRepository repo = mock(ResenaRepository.class);
        ServicioRepository servicios = mock(ServicioRepository.class);
        MediaStorage media = mock(MediaStorage.class);
        UUID servicioId = UUID.randomUUID();
        when(servicios.findById(servicioId)).thenReturn(Optional.of(new Servicio("Facial", "d", null, null, true)));
        when(repo.save(any(Resena.class))).thenAnswer(inv -> inv.getArgument(0));
        when(repo.existsByEstadoAndHuellaPersona(eq(EstadoResena.PUBLICADA), anyString())).thenReturn(false);

        CrearResenaRequest req = new CrearResenaRequest("Ana", "Ruiz", List.of(servicioId), List.of(),
                5, "Excelente", "");
        new ResenaService(repo, huellas(), servicios, mock(ServicioOpcionRepository.class), media).publicar(req, List.of(), List.of(), null);

        verify(repo, never()).countByIpEnvioAndFechaAfter(anyString(), any(Instant.class));
        verify(repo).save(any(Resena.class));
    }

    @Test
    void eliminarBorraResenaYLimpiaFotos() {
        ResenaRepository repo = mock(ResenaRepository.class);
        ServicioRepository servicios = mock(ServicioRepository.class);
        MediaStorage media = mock(MediaStorage.class);
        Servicio s = new Servicio("Facial", "d", null, null, true);
        Resena r = new Resena(s, "Ana", "Ruiz", 5, "Bien", EstadoResena.PUBLICADA);
        r.agregarFoto(new ResenaFoto("/media/fotos/1.png", 0));
        r.agregarFoto(new ResenaFoto("/media/fotos/2.png", 1));
        UUID id = UUID.randomUUID();
        when(repo.findByIdBloqueada(id)).thenReturn(Optional.of(r));

        new ResenaService(repo, huellas(), servicios, mock(ServicioOpcionRepository.class), media).eliminar(id);

        verify(repo).delete(r);
        verify(media).eliminar("/media/fotos/1.png");
        verify(media).eliminar("/media/fotos/2.png");
    }

    @Test
    void publicarDevuelveTokenDeEdicionYGuardaSoloSuHash() {
        ResenaRepository repo = mock(ResenaRepository.class);
        ServicioRepository servicios = mock(ServicioRepository.class);
        MediaStorage media = mock(MediaStorage.class);
        UUID servicioId = UUID.randomUUID();
        when(servicios.findById(servicioId)).thenReturn(Optional.of(new Servicio("Facial", "d", null, null, true)));
        when(repo.save(any(Resena.class))).thenAnswer(inv -> inv.getArgument(0));
        when(repo.existsByEstadoAndHuellaPersona(eq(EstadoResena.PUBLICADA), anyString())).thenReturn(false);

        CrearResenaRequest req = new CrearResenaRequest("Ana", "Ruiz", List.of(servicioId), List.of(),
                5, "Excelente", "");
        ResenaCreadaResponse creada = new ResenaService(repo, huellas(), servicios,
                mock(ServicioOpcionRepository.class), media).publicar(req, List.of(), List.of(), null);

        assertThatTokenValido(creada.edicionToken());
        Instant ahora = Instant.now();
        assertTrue(!creada.editableHasta().isBefore(ahora.plus(Duration.ofMinutes(4).plusSeconds(50))));
        assertTrue(!creada.editableHasta().isAfter(ahora.plus(Duration.ofMinutes(5).plusSeconds(10))));
        ArgumentCaptor<Resena> captor = ArgumentCaptor.forClass(Resena.class);
        verify(repo).save(captor.capture());
        assertEquals(sha256(creada.edicionToken()), captor.getValue().getTokenEdicionHash());
        assertEquals(creada.editableHasta(), captor.getValue().getEditableHasta());
    }

    @Test
    void editarActualizaTodosLosCamposSinReiniciarLaVentana() {
        ResenaRepository repo = mock(ResenaRepository.class);
        ServicioRepository servicios = mock(ServicioRepository.class);
        ServicioOpcionRepository opcionesRepo = mock(ServicioOpcionRepository.class);
        MediaStorage media = mock(MediaStorage.class);
        UUID servicioId = UUID.randomUUID();
        UUID opcionId = UUID.randomUUID();
        Servicio s = new Servicio("Facial", "d", null, null, true);
        ReflectionTestUtils.setField(s, "id", servicioId);
        ServicioOpcion opcion = new ServicioOpcion("Manual", null, null, 0, true);
        ReflectionTestUtils.setField(opcion, "id", opcionId);
        s.agregarOpcion(opcion);
        UUID resenaId = UUID.randomUUID();
        String token = "token-de-edicion";
        Instant limite = Instant.now().plus(Duration.ofMinutes(3));
        Resena r = new Resena(s, "Ana", "Ruiz", 5, "Bien", EstadoResena.PUBLICADA);
        r.registrarEnvio("127.0.0.1", "huella");
        r.agregarFoto(new ResenaFoto("/media/fotos/1.png", 0));
        r.configurarEdicion(limite, sha256(token));
        when(repo.findByIdBloqueada(resenaId)).thenReturn(Optional.of(r));
        when(repo.save(any(Resena.class))).thenAnswer(inv -> inv.getArgument(0));
        when(servicios.findById(servicioId)).thenReturn(Optional.of(s));
        when(opcionesRepo.findAllById(List.of(opcionId))).thenReturn(List.of(opcion));

        EditarResenaRequest req = new EditarResenaRequest("Ana Maria", "Ruiz Diaz", List.of(servicioId),
                List.of(opcionId), 4, "Muy bien", "", token, false);
        ResenaResponse dto = new ResenaService(repo, huellas(), servicios, opcionesRepo, media)
                .editar(resenaId, req, List.of(), List.of());

        assertEquals("Ana Maria", dto.nombreClienta());
        assertEquals("Ruiz Diaz", dto.apellidoCliente());
        assertEquals(4, dto.valoracion());
        assertEquals("Muy bien", dto.comentario());
        assertEquals(List.of("Manual"), dto.opciones());
        assertEquals(List.of("/media/fotos/1.png"), dto.fotoUrls());
        assertEquals(limite, r.getEditableHasta());
        verify(media, never()).guardarFoto(any(), any());
        verify(repo, never()).existsByEstadoAndHuellaPersona(eq(EstadoResena.PUBLICADA), anyString());
        verify(repo).existsByEstadoAndHuellaPersonaAndIdNot(eq(EstadoResena.PUBLICADA), anyString(), eq(resenaId));
    }

    @Test
    void editarRechazaTokenInvalido() {
        ResenaRepository repo = mock(ResenaRepository.class);
        UUID id = UUID.randomUUID();
        Resena r = new Resena(new Servicio("Facial", "d", null, null, true), "Ana", "Ruiz", 5,
                "Bien", EstadoResena.PUBLICADA);
        r.configurarEdicion(Instant.now().plus(Duration.ofMinutes(3)), sha256("token-real"));
        when(repo.findByIdBloqueada(id)).thenReturn(Optional.of(r));
        EditarResenaRequest req = new EditarResenaRequest("Ana", "Ruiz", List.of(UUID.randomUUID()),
                List.of(), 5, "Bien", "", "token-incorrecto", false);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> new ResenaService(repo, huellas(), mock(ServicioRepository.class),
                        mock(ServicioOpcionRepository.class), mock(MediaStorage.class))
                        .editar(id, req, List.of(), List.of()));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        assertEquals("Token de edición inválido", error.getReason());
        verify(repo, never()).save(any());
    }

    @Test
    void editarRechazaFueraDeLaVentana() {
        ResenaRepository repo = mock(ResenaRepository.class);
        UUID id = UUID.randomUUID();
        String token = "token-de-edicion";
        Resena r = new Resena(new Servicio("Facial", "d", null, null, true), "Ana", "Ruiz", 5,
                "Bien", EstadoResena.PUBLICADA);
        r.configurarEdicion(Instant.now().minusSeconds(1), sha256(token));
        when(repo.findByIdBloqueada(id)).thenReturn(Optional.of(r));
        EditarResenaRequest req = new EditarResenaRequest("Ana", "Ruiz", List.of(UUID.randomUUID()),
                List.of(), 5, "Bien", "", token, false);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> new ResenaService(repo, huellas(), mock(ServicioRepository.class),
                        mock(ServicioOpcionRepository.class), mock(MediaStorage.class))
                        .editar(id, req, List.of(), List.of()));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        assertEquals("El tiempo para editar la reseña ha terminado", error.getReason());
        verify(repo, never()).save(any());
    }

    private void assertThatTokenValido(String token) {
        assertTrue(token != null && token.length() >= 40);
        assertEquals(token, token.trim());
    }

    private String sha256(String valor) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(valor.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
