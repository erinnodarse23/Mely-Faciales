package com.melyfaciales.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.melyfaciales.domain.OpcionFoto;
import com.melyfaciales.domain.Servicio;
import com.melyfaciales.domain.ServicioFoto;
import com.melyfaciales.domain.ServicioOpcion;
import com.melyfaciales.dto.request.OpcionRequest;
import com.melyfaciales.dto.request.ServicioRequest;
import com.melyfaciales.dto.response.ServicioDetalleResponse;
import com.melyfaciales.infrastructure.MediaStorage;
import com.melyfaciales.repository.PublicacionRepository;
import com.melyfaciales.repository.ResenaHuellaBloqueadaRepository;
import com.melyfaciales.repository.ResenaRepository;
import com.melyfaciales.repository.ServicioRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

class ServicioServiceTest {

    private ServicioRepository servicios;
    private PublicacionRepository publicaciones;
    private ResenaRepository resenas;
    private ResenaHuellaBloqueadaRepository huellasBloqueadas;
    private MediaStorage media;
    private ServicioService service;

    @BeforeEach
    void setUp() {
        servicios = mock(ServicioRepository.class);
        publicaciones = mock(PublicacionRepository.class);
        resenas = mock(ResenaRepository.class);
        huellasBloqueadas = mock(ResenaHuellaBloqueadaRepository.class);
        media = mock(MediaStorage.class);
        service = new ServicioService(servicios, publicaciones, resenas, huellasBloqueadas, media);
    }

    @Test
    void listaActivosComoCatalogoPublico() {
        when(servicios.findByActivoTrueOrderByOrdenAsc()).thenReturn(List.of(
                new Servicio("Facial", "d", "i", null, null, new BigDecimal("10.00"), 0, true)));
        when(publicaciones.findByServicioIdOrderByIdAsc(any())).thenReturn(List.of());

        assertEquals(1, service.listarActivos().size());
    }

    @Test
    void detalleConOpcionesNoExponeMediaGeneral() {
        UUID id = UUID.randomUUID();
        Servicio servicio = new Servicio("Facial", "d", null, "img.jpg", "videos/x.mp4",
                new BigDecimal("20.00"), 1, true);
        ServicioOpcion opcion = new ServicioOpcion("Limpieza", "d", "i", "videos/opcion.mp4", 0, true);
        opcion.agregarFoto(new OpcionFoto("fotos/opcion.png", 0));
        servicio.agregarOpcion(opcion);
        when(servicios.findById(id)).thenReturn(Optional.of(servicio));
        when(publicaciones.findByServicioIdOrderByIdAsc(any())).thenReturn(List.of());

        ServicioDetalleResponse detalle = service.obtenerDetalle(id);

        assertNull(detalle.imagenUrl());
        assertNull(detalle.videoUrl());
        assertTrue(detalle.fotoUrls().isEmpty());
        assertEquals(1, detalle.opciones().size());
        assertEquals("videos/opcion.mp4", detalle.opciones().get(0).videoUrl());
        assertEquals(List.of("fotos/opcion.png"), detalle.opciones().get(0).fotoUrls());
    }

    @Test
    void detalleSinVideoConservaImagen() {
        UUID id = UUID.randomUUID();
        Servicio servicio = new Servicio("Facial", "d", null, "img.jpg", null, null, 0, true);
        when(servicios.findById(id)).thenReturn(Optional.of(servicio));
        when(publicaciones.findByServicioIdOrderByIdAsc(any())).thenReturn(List.of());

        ServicioDetalleResponse detalle = service.obtenerDetalle(id);

        assertNull(detalle.videoUrl());
        assertNull(detalle.precio());
    }

    @Test
    void detalleNoEncontradoLanza404() {
        UUID id = UUID.randomUUID();
        when(servicios.findById(id)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.obtenerDetalle(id));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void detallePublicoNoExponeServicioInactivo() {
        UUID id = UUID.randomUUID();
        when(servicios.findById(id)).thenReturn(Optional.of(
                new Servicio("Oculto", "d", null, null, null, null, 0, false)));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.obtenerDetalle(id));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void detalleAdminPermiteServicioInactivo() {
        UUID id = UUID.randomUUID();
        when(servicios.findById(id)).thenReturn(Optional.of(
                new Servicio("Oculto", "d", null, null, null, null, 0, false)));
        when(publicaciones.findByServicioIdOrderByIdAsc(any())).thenReturn(List.of());

        ServicioDetalleResponse detalle = service.obtenerDetalleAdmin(id);

        assertEquals("Oculto", detalle.nombre());
        assertTrue(!detalle.activo());
    }

    @Test
    void detalleFiltraYOrdenaOpcionesActivas() {
        UUID id = UUID.randomUUID();
        Servicio servicio = new Servicio("Facial", "d", null, null, null, null, 0, true);
        servicio.agregarOpcion(new ServicioOpcion("Segundo", "d", "i", 2, true));
        servicio.agregarOpcion(new ServicioOpcion("Inactiva", "d", "i", 0, false));
        servicio.agregarOpcion(new ServicioOpcion("Primero", "d", "i", 1, true));
        when(servicios.findById(id)).thenReturn(Optional.of(servicio));
        when(publicaciones.findByServicioIdOrderByIdAsc(any())).thenReturn(List.of());

        assertEquals(List.of("Primero", "Segundo"), service.obtenerDetalle(id).opciones().stream()
                .map(op -> op.nombre()).toList());
        assertEquals(3, service.obtenerDetalleAdmin(id).opciones().size());
    }

    @Test
    void crearConOpcionesNoEscribeMediaGeneral() {
        when(servicios.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(publicaciones.findByServicioIdOrderByIdAsc(any())).thenReturn(List.of());

        ServicioRequest datos = new ServicioRequest("Facial", "Desc", null, new BigDecimal("30.00"),
                1, true, List.of(new OpcionRequest(null, "Limpieza", "d", "i", 0, true)));
        ServicioDetalleResponse creado = service.crearServicio(datos, null, null, new byte[]{1}, "v.mp4",
                List.of(new byte[]{1}), List.of("f.png"), List.of());

        assertNull(creado.imagenUrl());
        assertNull(creado.videoUrl());
        assertTrue(creado.fotoUrls().isEmpty());
        assertEquals(1, creado.opciones().size());
        verify(media, never()).guardarFoto(any(), any());
        verify(media, never()).guardarVideo(any(), any());
    }

    @Test
    void crearConDiezFotosGuardaTodas() {
        List<byte[]> fotos = new ArrayList<>();
        List<String> nombres = new ArrayList<>();
        List<String> urls = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            fotos.add(new byte[]{(byte) i});
            nombres.add(i + ".png");
            urls.add("fotos/" + i + ".png");
        }
        when(media.guardarFoto(any(), any())).thenAnswer(inv -> "fotos/" + inv.getArgument(1));
        when(servicios.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(publicaciones.findByServicioIdOrderByIdAsc(any())).thenReturn(List.of());

        ServicioRequest datos = new ServicioRequest("Facial", "d", "i", new BigDecimal("30.00"), 1, true, List.of());
        ServicioDetalleResponse creado = service.crearServicio(datos, null, null, null, null, fotos, nombres, List.of());

        assertEquals(urls, creado.fotoUrls());
        assertEquals("fotos/1.png", creado.imagenUrl());
        assertNull(creado.videoUrl());
    }

    @Test
    void crearRechazaMasDeDiezFotos() {
        ServicioRequest datos = new ServicioRequest("Facial", "d", "i", new BigDecimal("30.00"), 1, true, List.of());
        List<byte[]> fotos = new ArrayList<>();
        for (int i = 0; i < 11; i++) {
            fotos.add(new byte[]{(byte) i});
        }

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.crearServicio(datos, null, null, null, null, fotos, List.of(), List.of()));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        assertEquals("Máximo 10 fotos por servicio", ex.getReason());
        verify(media, never()).guardarFoto(any(), any());
        verify(servicios, never()).save(any());
    }

    @Test
    void crearRechazaFotosYVideoJuntos() {
        ServicioRequest datos = new ServicioRequest("Facial", "d", "i", new BigDecimal("30.00"), 1, true, List.of());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.crearServicio(datos, null, null, new byte[]{1}, "v.mp4",
                        List.of(new byte[]{1}), List.of("f.png"), List.of()));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        assertEquals("El servicio puede tener video o fotos, no ambos", ex.getReason());
        verify(media, never()).guardarFoto(any(), any());
        verify(media, never()).guardarVideo(any(), any());
    }

    @Test
    void crearConVideoSoloGuardaVideo() {
        when(media.guardarVideo(any(), any())).thenReturn("videos/nuevo.mp4");
        when(servicios.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(publicaciones.findByServicioIdOrderByIdAsc(any())).thenReturn(List.of());

        ServicioRequest datos = new ServicioRequest("Facial", "d", "i", new BigDecimal("30.00"), 1, true, List.of());
        ServicioDetalleResponse creado = service.crearServicio(datos, null, null,
                new byte[]{1}, "v.mp4", List.of(), List.of(), List.of());

        assertEquals("videos/nuevo.mp4", creado.videoUrl());
        assertNull(creado.imagenUrl());
        assertTrue(creado.fotoUrls().isEmpty());
        verify(media, never()).guardarFoto(any(), any());
    }

    @Test
    void crearRechazaOpcionNula() {
        List<OpcionRequest> opciones = new ArrayList<>();
        opciones.add(null);
        ServicioRequest datos = new ServicioRequest("Facial", "Desc", "Incluye", new BigDecimal("30.00"),
                1, true, opciones);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.crearServicio(datos, null, null, null, null, List.of(), List.of(), List.of()));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(servicios, never()).save(any());
    }

    @Test
    void actualizarSinMediaConservaUrlsPrevias() {
        UUID id = UUID.randomUUID();
        Servicio servicio = new Servicio("Facial", "d", "i", "fotos/antes.png", "videos/antes.mp4",
                new BigDecimal("10.00"), 0, true);
        when(servicios.findByIdBloqueada(id)).thenReturn(Optional.of(servicio));
        when(servicios.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(publicaciones.findByServicioIdOrderByIdAsc(any())).thenReturn(List.of());

        ServicioRequest datos = new ServicioRequest("Nuevo", "d2", "i2", null, null, null, null);
        ServicioDetalleResponse actualizado = service.actualizarServicio(id, datos, null, null,
                null, null, List.of(), List.of(), List.of(), false);

        assertEquals("fotos/antes.png", actualizado.imagenUrl());
        assertEquals("videos/antes.mp4", actualizado.videoUrl());
        assertTrue(actualizado.fotoUrls().isEmpty());
        assertNull(actualizado.precio());
        assertTrue(actualizado.activo());
        verify(media, never()).guardarFoto(any(), any());
        verify(media, never()).guardarVideo(any(), any());
    }

    @Test
    void actualizarReemplazaVideoPorFotosYLimpiaVideoAnterior() {
        UUID id = UUID.randomUUID();
        Servicio servicio = new Servicio("Facial", "d", "i", null, "videos/antes.mp4",
                new BigDecimal("10.00"), 0, true);
        when(servicios.findByIdBloqueada(id)).thenReturn(Optional.of(servicio));
        when(servicios.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(publicaciones.findByServicioIdOrderByIdAsc(any())).thenReturn(List.of());
        when(media.guardarFoto(any(), any())).thenReturn("fotos/nueva.png");

        ServicioRequest datos = new ServicioRequest("Facial", "d", "i", new BigDecimal("10.00"), 0, true, null);
        ServicioDetalleResponse actualizado = service.actualizarServicio(id, datos, null, null,
                null, null, List.of(new byte[]{1}), List.of("nueva.png"), List.of(), false);

        assertEquals("fotos/nueva.png", actualizado.imagenUrl());
        assertNull(actualizado.videoUrl());
        assertEquals(List.of("fotos/nueva.png"), actualizado.fotoUrls());
        verify(media).eliminar("videos/antes.mp4");
    }

    @Test
    void actualizarReemplazaFotosPorVideoYLimpiaFotosAnteriores() {
        UUID id = UUID.randomUUID();
        Servicio servicio = new Servicio("Facial", "d", "i", "fotos/antes.png", null,
                new BigDecimal("10.00"), 0, true);
        servicio.agregarFoto(new ServicioFoto("fotos/antes.png", 0));
        when(servicios.findByIdBloqueada(id)).thenReturn(Optional.of(servicio));
        when(servicios.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(publicaciones.findByServicioIdOrderByIdAsc(any())).thenReturn(List.of());
        when(media.guardarVideo(any(), any())).thenReturn("videos/nuevo.mp4");

        ServicioRequest datos = new ServicioRequest("Facial", "d", "i", new BigDecimal("10.00"), 0, true, null);
        ServicioDetalleResponse actualizado = service.actualizarServicio(id, datos, null, null,
                new byte[]{1}, "nuevo.mp4", List.of(), List.of(), List.of(), false);

        assertEquals("videos/nuevo.mp4", actualizado.videoUrl());
        assertNull(actualizado.imagenUrl());
        assertTrue(actualizado.fotoUrls().isEmpty());
        verify(media).eliminar("fotos/antes.png");
    }

    @Test
    void actualizarDesactivaOpcionesAusentesDelPayload() {
        UUID id = UUID.randomUUID();
        Servicio servicio = new Servicio("Facial", "d", "i", null, null, null, 0, true);
        ServicioOpcion opcion = new ServicioOpcion("Manual", "d", "i", 0, true);
        ReflectionTestUtils.setField(opcion, "id", UUID.randomUUID());
        servicio.agregarOpcion(opcion);
        when(servicios.findByIdBloqueada(id)).thenReturn(Optional.of(servicio));
        when(servicios.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(publicaciones.findByServicioIdOrderByIdAsc(any())).thenReturn(List.of());

        ServicioRequest datos = new ServicioRequest("Facial", "d", "i", null, null, null, List.of());
        ServicioDetalleResponse actualizado = service.actualizarServicio(id, datos, null, null,
                null, null, List.of(), List.of(), List.of(), false);

        assertEquals(1, actualizado.opciones().size());
        assertTrue(!actualizado.opciones().get(0).activo());
        assertEquals("Manual", actualizado.opciones().get(0).nombre());
    }

    @Test
    void eliminarServicioBorraServicioYMedia() {
        UUID id = UUID.randomUUID();
        Servicio servicio = new Servicio("Facial", "d", null, "fotos/antes.png", "videos/antes.mp4",
                null, 0, true);
        when(servicios.findByIdBloqueada(id)).thenReturn(Optional.of(servicio));
        when(resenas.findByServicioIdIncluyendoRelaciones(id)).thenReturn(List.of());
        when(publicaciones.findByServicioIdOrderByIdAsc(id)).thenReturn(List.of());

        service.eliminarServicio(id);

        verify(servicios).delete(servicio);
        verify(media).eliminar("fotos/antes.png");
        verify(media).eliminar("videos/antes.mp4");
    }

    @Test
    void crearOpcionConTresFotosGuardaUrlsEnOrden() {
        when(media.guardarFoto(any(), any())).thenAnswer(inv -> "fotos/" + inv.getArgument(1));
        when(servicios.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(publicaciones.findByServicioIdOrderByIdAsc(any())).thenReturn(List.of());

        ServicioRequest datos = new ServicioRequest("Facial", "d", null, null, 0, true,
                List.of(new OpcionRequest(null, "Manual", "d", "i", 0, true)));
        List<OpcionMedia.Archivo> fotos = List.of(
                new OpcionMedia.Archivo(new byte[]{1}, "1.jpg"),
                new OpcionMedia.Archivo(new byte[]{2}, "2.jpg"),
                new OpcionMedia.Archivo(new byte[]{3}, "3.jpg"));
        ServicioDetalleResponse creado = service.crearServicio(datos, null, null, null, null,
                List.of(), List.of(), List.of(new OpcionMedia(fotos, null, false)));

        assertEquals(List.of("fotos/1.jpg", "fotos/2.jpg", "fotos/3.jpg"),
                creado.opciones().get(0).fotoUrls());
        assertNull(creado.opciones().get(0).videoUrl());
        assertNull(creado.imagenUrl());
        assertTrue(creado.fotoUrls().isEmpty());
    }

    @Test
    void crearOpcionConCuatroFotosEsRechazada() {
        ServicioRequest datos = new ServicioRequest("Facial", "d", null, null, 0, true,
                List.of(new OpcionRequest(null, "Manual", "d", "i", 0, true)));
        List<OpcionMedia.Archivo> fotos = List.of(
                new OpcionMedia.Archivo(new byte[]{1}, "1.jpg"),
                new OpcionMedia.Archivo(new byte[]{2}, "2.jpg"),
                new OpcionMedia.Archivo(new byte[]{3}, "3.jpg"),
                new OpcionMedia.Archivo(new byte[]{4}, "4.jpg"));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.crearServicio(datos, null, null, null, null,
                        List.of(), List.of(), List.of(new OpcionMedia(fotos, null, false))));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        assertEquals("Máximo 3 fotos por opción", ex.getReason());
        verify(media, never()).guardarFoto(any(), any());
        verify(servicios, never()).save(any());
    }

    @Test
    void crearOpcionConVideoYFotosEsRechazada() {
        ServicioRequest datos = new ServicioRequest("Facial", "d", null, null, 0, true,
                List.of(new OpcionRequest(null, "Manual", "d", "i", 0, true)));
        OpcionMedia opcion = new OpcionMedia(
                List.of(new OpcionMedia.Archivo(new byte[]{1}, "1.jpg")),
                new OpcionMedia.Archivo(new byte[]{2}, "v.mp4"), false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.crearServicio(datos, null, null, null, null,
                        List.of(), List.of(), List.of(opcion)));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        assertEquals("La opción puede tener video o fotos, no ambos", ex.getReason());
        verify(media, never()).guardarVideo(any(), any());
        verify(servicios, never()).save(any());
    }

    @Test
    void crearOpcionConVideoMayorAVeinteMBEsRechazada() {
        ServicioRequest datos = new ServicioRequest("Facial", "d", null, null, 0, true,
                List.of(new OpcionRequest(null, "Manual", "d", "i", 0, true)));
        OpcionMedia opcion = new OpcionMedia(List.of(),
                new OpcionMedia.Archivo(new byte[20 * 1024 * 1024 + 1], "v.mp4"), false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.crearServicio(datos, null, null, null, null,
                        List.of(), List.of(), List.of(opcion)));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        assertEquals("El video supera el tamaño máximo de 20 MB", ex.getReason());
        verify(media, never()).guardarVideo(any(), any());
        verify(servicios, never()).save(any());
    }

    @Test
    void actualizarReemplazaMediaDeOpcionYLimpiaLaAnterior() {
        UUID id = UUID.randomUUID();
        Servicio servicio = new Servicio("Facial", "d", null, null, null, null, 0, true);
        ServicioOpcion opcion = new ServicioOpcion("Manual", "d", "i", "videos/antes.mp4", 0, true);
        ReflectionTestUtils.setField(opcion, "id", UUID.randomUUID());
        opcion.agregarFoto(new OpcionFoto("fotos/antes.png", 0));
        servicio.agregarOpcion(opcion);
        when(servicios.findByIdBloqueada(id)).thenReturn(Optional.of(servicio));
        when(servicios.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(publicaciones.findByServicioIdOrderByIdAsc(any())).thenReturn(List.of());
        when(media.guardarFoto(any(), any())).thenReturn("fotos/nueva.png");

        ServicioRequest datos = new ServicioRequest("Facial", "d", null, null, 0, true,
                List.of(new OpcionRequest(opcion.getId(), "Manual", "d", "i", 0, true)));
        OpcionMedia mediaOpcion = new OpcionMedia(
                List.of(new OpcionMedia.Archivo(new byte[]{1}, "nueva.png")), null, true);
        ServicioDetalleResponse actualizado = service.actualizarServicio(id, datos, null, null,
                null, null, List.of(), List.of(), List.of(mediaOpcion), false);

        assertEquals(List.of("fotos/nueva.png"), actualizado.opciones().get(0).fotoUrls());
        assertNull(actualizado.opciones().get(0).videoUrl());
        verify(media).eliminar("fotos/antes.png");
        verify(media).eliminar("videos/antes.mp4");
    }

    @Test
    void eliminarServicioBorraMediaDeTodasLasOpciones() {
        UUID id = UUID.randomUUID();
        Servicio servicio = new Servicio("Facial", "d", null, null, null, null, 0, true);
        ServicioOpcion opcion = new ServicioOpcion("Manual", "d", "i", "videos/opcion.mp4", 0, true);
        opcion.agregarFoto(new OpcionFoto("fotos/opcion.png", 0));
        servicio.agregarOpcion(opcion);
        when(servicios.findByIdBloqueada(id)).thenReturn(Optional.of(servicio));
        when(resenas.findByServicioIdIncluyendoRelaciones(id)).thenReturn(List.of());
        when(publicaciones.findByServicioIdOrderByIdAsc(id)).thenReturn(List.of());

        service.eliminarServicio(id);

        verify(servicios).delete(servicio);
        verify(media).eliminar("videos/opcion.mp4");
        verify(media).eliminar("fotos/opcion.png");
    }
}
