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

import com.melyfaciales.domain.Servicio;
import com.melyfaciales.domain.ServicioOpcion;
import com.melyfaciales.domain.SobreMi;
import com.melyfaciales.dto.request.OpcionRequest;
import com.melyfaciales.dto.request.ServicioRequest;
import com.melyfaciales.dto.response.ServicioDetalleResponse;
import com.melyfaciales.infrastructure.MediaStorage;
import com.melyfaciales.repository.PublicacionRepository;
import com.melyfaciales.repository.ServicioRepository;
import com.melyfaciales.repository.SobreMiRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class ServicioServiceTest {

    private ServicioRepository servicios;
    private SobreMiRepository sobreMi;
    private PublicacionRepository publicaciones;
    private MediaStorage media;
    private ServicioService service;

    @BeforeEach
    void setUp() {
        servicios = mock(ServicioRepository.class);
        sobreMi = mock(SobreMiRepository.class);
        publicaciones = mock(PublicacionRepository.class);
        media = mock(MediaStorage.class);
        service = new ServicioService(servicios, sobreMi, publicaciones, media);
    }

    @Test
    void listaCatalogoConSobreMi() {
        when(sobreMi.findFirstByOrderByIdAsc()).thenReturn(Optional.of(
                new SobreMi("Dir", "Frase", "foto.jpg")));
        when(servicios.findByActivoTrueOrderByOrdenAsc()).thenReturn(List.of(
                new Servicio("Facial", "d", "i", null, null, new BigDecimal("10.00"), 0, true)));
        when(publicaciones.findByServicioIdOrderByIdAsc(any())).thenReturn(List.of());

        assertEquals("Dir", service.listarSobreMi().direccion());
        assertEquals(1, service.listarActivos().size());
    }

    @Test
    void listaCatalogoSinSobreMi() {
        when(sobreMi.findFirstByOrderByIdAsc()).thenReturn(Optional.empty());
        when(servicios.findByActivoTrueOrderByOrdenAsc()).thenReturn(List.of());
        when(publicaciones.findByServicioIdOrderByIdAsc(any())).thenReturn(List.of());

        assertNull(service.listarSobreMi());
        assertTrue(service.listarActivos().isEmpty());
    }

    @Test
    void detalleUsaVideoDelServicio() {
        UUID id = UUID.randomUUID();
        Servicio servicio = new Servicio("Facial", "d", "Incluye", "img.jpg", "videos/x.mp4",
                new BigDecimal("20.00"), 1, true);
        servicio.agregarOpcion(new ServicioOpcion("Limpieza", "d", "i", 0, true));
        when(servicios.findById(id)).thenReturn(Optional.of(servicio));
        when(publicaciones.findByServicioIdOrderByIdAsc(any())).thenReturn(List.of());

        ServicioDetalleResponse detalle = service.obtenerDetalle(id);

        assertEquals("Incluye", detalle.incluye());
        assertEquals("videos/x.mp4", detalle.videoUrl());
        assertEquals(1, detalle.opciones().size());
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
    void crearConMediaYOpcionesGuardaTodo() {
        when(media.guardarFoto(any(), any())).thenReturn("fotos/nueva.png");
        when(media.guardarVideo(any(), any())).thenReturn("videos/nuevo.mp4");
        when(servicios.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(publicaciones.findByServicioIdOrderByIdAsc(any())).thenReturn(List.of());

        ServicioRequest datos = new ServicioRequest("Facial", "Desc", "Incluye", new BigDecimal("30.00"),
                1, true, List.of(new OpcionRequest("Limpieza", "d", "i", 0, true)));
        ServicioDetalleResponse creado = service.crearServicio(datos, new byte[]{1}, "f.png",
                new byte[]{1}, "v.mp4");

        assertEquals("fotos/nueva.png", creado.imagenUrl());
        assertEquals("videos/nuevo.mp4", creado.videoUrl());
        assertEquals("Incluye", creado.incluye());
        assertEquals(1, creado.opciones().size());
        verify(media).guardarFoto(any(), any());
        verify(media).guardarVideo(any(), any());
    }

    @Test
    void actualizarSinMediaConservaUrlsPrevias() {
        UUID id = UUID.randomUUID();
        Servicio servicio = new Servicio("Facial", "d", "i", "fotos/antes.png", "videos/antes.mp4",
                new BigDecimal("10.00"), 0, true);
        when(servicios.findById(id)).thenReturn(Optional.of(servicio));
        when(servicios.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(publicaciones.findByServicioIdOrderByIdAsc(any())).thenReturn(List.of());

        ServicioRequest datos = new ServicioRequest("Nuevo", "d2", "i2", null, null, null, null);
        ServicioDetalleResponse actualizado = service.actualizarServicio(id, datos, null, null, null, null);

        assertEquals("fotos/antes.png", actualizado.imagenUrl());
        assertEquals("videos/antes.mp4", actualizado.videoUrl());
        assertNull(actualizado.precio());
        assertTrue(actualizado.activo());
        verify(media, never()).guardarFoto(any(), any());
        verify(media, never()).guardarVideo(any(), any());
    }

    @Test
    void desactivarServicioMarcaInactivo() {
        UUID id = UUID.randomUUID();
        Servicio servicio = new Servicio("Facial", "d", null, null, null, null, 0, true);
        when(servicios.findById(id)).thenReturn(Optional.of(servicio));

        service.desactivarServicio(id);

        assertTrue(!servicio.isActivo());
        verify(servicios).save(servicio);
    }

    @Test
    void guardarSobreMiConservaFotoSiNoVieneNueva() {
        SobreMi actual = new SobreMi("Vieja", "Frase", "fotos/mely.jpg");
        when(sobreMi.findFirstByOrderByIdAsc()).thenReturn(Optional.of(actual));
        when(sobreMi.save(any())).thenAnswer(inv -> inv.getArgument(0));

        assertEquals("fotos/mely.jpg", service.guardarSobreMi(
                new com.melyfaciales.dto.request.SobreMiRequest("Nueva", "Frase2"), null, null).fotoUrl());
    }
}
