package com.melyfaciales.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.melyfaciales.domain.MicroServicio;
import com.melyfaciales.domain.Publicacion;
import com.melyfaciales.domain.Servicio;
import com.melyfaciales.domain.SobreMi;
import com.melyfaciales.domain.TipoPublicacion;
import com.melyfaciales.dto.response.ServicioDetalleResponse;
import com.melyfaciales.infrastructure.MediaStorage;
import com.melyfaciales.repository.MicroServicioRepository;
import com.melyfaciales.repository.PublicacionRepository;
import com.melyfaciales.repository.ServicioRepository;
import com.melyfaciales.repository.SobreMiRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class ServicioServiceTest {

    private ServicioRepository servicios;
    private MicroServicioRepository microservicios;
    private SobreMiRepository sobreMi;
    private PublicacionRepository publicaciones;
    private ServicioService service;

    @BeforeEach
    void setUp() {
        servicios = mock(ServicioRepository.class);
        microservicios = mock(MicroServicioRepository.class);
        sobreMi = mock(SobreMiRepository.class);
        publicaciones = mock(PublicacionRepository.class);
        service = new ServicioService(servicios, microservicios, sobreMi, publicaciones, mock(MediaStorage.class));
    }

    @Test
    void listaCatalogoConSobreMi() {
        when(sobreMi.findFirstByOrderByIdAsc()).thenReturn(Optional.of(new SobreMi("Dir", "Frase", "foto")));
        when(servicios.findByActivoTrue()).thenReturn(List.of(new Servicio("Facial", "d", "img", new BigDecimal("10.00"), true)));
        when(microservicios.findByActivoTrueOrderByOrdenAsc()).thenReturn(List.of(new MicroServicio("M", "d", "v", 1, true)));

        assertEquals("Dir", service.listarSobreMi().direccion());
        assertEquals(1, service.listarActivos().size());
        assertEquals(1, service.listarTratamientosActivos().size());
    }

    @Test
    void listaCatalogoSinSobreMi() {
        when(sobreMi.findFirstByOrderByIdAsc()).thenReturn(Optional.empty());
        when(servicios.findByActivoTrue()).thenReturn(List.of());
        when(microservicios.findByActivoTrueOrderByOrdenAsc()).thenReturn(List.of());

        assertNull(service.listarSobreMi());
        assertTrue(service.listarActivos().isEmpty());
        assertTrue(service.listarTratamientosActivos().isEmpty());
    }

    @Test
    void detalleConVideo() {
        UUID id = UUID.randomUUID();
        Servicio s = new Servicio("Facial", "d", "img", null, true);
        MicroServicio m = new MicroServicio("Limpieza", "d", "v1", 1, true);
        s.getMicroservicios().add(m);
        when(servicios.findById(id)).thenReturn(Optional.of(s));
        when(publicaciones.findByServicioIdOrderByIdAsc(id)).thenReturn(List.of(new Publicacion(s, TipoPublicacion.VIDEO, "videos/x.mp4", "v")));

        ServicioDetalleResponse dto = service.obtenerDetalle(id);

        assertEquals("videos/x.mp4", dto.videoUrl());
        assertEquals(1, dto.tratamientos().size());
        assertEquals(1, dto.publicaciones().size());
    }

    @Test
    void detalleSinVideoUsaImagen() {
        UUID id = UUID.randomUUID();
        Servicio s = new Servicio("Facial", "d", "img.jpg", null, true);
        when(servicios.findById(id)).thenReturn(Optional.of(s));
        when(publicaciones.findByServicioIdOrderByIdAsc(id)).thenReturn(List.of());

        ServicioDetalleResponse dto = service.obtenerDetalle(id);

        assertEquals("img.jpg", dto.videoUrl());
        assertTrue(dto.tratamientos().isEmpty());
    }

    @Test
    void detalleNoEncontradoLanza404() {
        UUID id = UUID.randomUUID();
        when(servicios.findById(id)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.obtenerDetalle(id));
        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void detallePublicoNoExponeServicioInactivo() {
        UUID id = UUID.randomUUID();
        Servicio s = new Servicio("Facial", "d", "img.jpg", null, false);
        when(servicios.findById(id)).thenReturn(Optional.of(s));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.obtenerDetalle(id));
        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void detalleAdminPermiteServicioInactivo() {
        UUID id = UUID.randomUUID();
        Servicio s = new Servicio("Facial", "d", "img.jpg", null, false);
        when(servicios.findById(id)).thenReturn(Optional.of(s));
        when(publicaciones.findByServicioIdOrderByIdAsc(id)).thenReturn(List.of());

        ServicioDetalleResponse dto = service.obtenerDetalleAdmin(id);

        assertEquals("Facial", dto.nombre());
        assertEquals(false, dto.activo());
    }

    @Test
    void detalleFiltraYOrdenaTratamientosActivos() {
        UUID id = UUID.randomUUID();
        Servicio s = new Servicio("Facial", "d", "img.jpg", null, true);
        MicroServicio m2 = new MicroServicio("Segundo", "d", "v2", 2, true);
        MicroServicio inactivo = new MicroServicio("Inactivo", "d", "v0", 0, false);
        MicroServicio m1 = new MicroServicio("Primero", "d", "v1", 1, true);
        s.getMicroservicios().add(m2);
        s.getMicroservicios().add(inactivo);
        s.getMicroservicios().add(m1);
        when(servicios.findById(id)).thenReturn(Optional.of(s));
        when(publicaciones.findByServicioIdOrderByIdAsc(id)).thenReturn(List.of());

        ServicioDetalleResponse dto = service.obtenerDetalle(id);

        assertEquals(List.of("Primero", "Segundo"), dto.tratamientos().stream().map(m -> m.nombre()).toList());
    }

    @Test
    void detalleConMultiplesVideosUsaElPrimeroPorId() throws Exception {
        UUID id = UUID.randomUUID();
        Servicio s = new Servicio("Facial", "d", "img.jpg", null, true);
        Publicacion primero = new Publicacion(s, TipoPublicacion.VIDEO, "videos/primero.mp4", "v1");
        Publicacion segundo = new Publicacion(s, TipoPublicacion.VIDEO, "videos/segundo.mp4", "v2");
        setId(primero, UUID.fromString("00000000-0000-0000-0000-000000000001"));
        setId(segundo, UUID.fromString("00000000-0000-0000-0000-000000000002"));
        when(servicios.findById(id)).thenReturn(Optional.of(s));
        when(publicaciones.findByServicioIdOrderByIdAsc(id)).thenReturn(List.of(primero, segundo));

        ServicioDetalleResponse dto = service.obtenerDetalle(id);

        assertEquals("videos/primero.mp4", dto.videoUrl());
    }

    private void setId(Object entity, UUID id) throws Exception {
        java.lang.reflect.Field f = entity.getClass().getDeclaredField("id");
        f.setAccessible(true);
        f.set(entity, id);
    }
}
