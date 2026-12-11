package com.melyfaciales.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.melyfaciales.domain.EstadoResena;
import com.melyfaciales.domain.Resena;
import com.melyfaciales.domain.Servicio;
import com.melyfaciales.dto.request.CrearResenaRequest;
import com.melyfaciales.dto.response.ResenaResponse;
import com.melyfaciales.infrastructure.MediaStorage;
import com.melyfaciales.repository.ResenaRepository;
import com.melyfaciales.repository.ServicioRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class ResenaServiceTest {

    @Test
    void listaPublicadasConDatos() {
        ResenaRepository repo = mock(ResenaRepository.class);
        ServicioRepository servicios = mock(ServicioRepository.class);
        MediaStorage media = mock(MediaStorage.class);
        Servicio s = new Servicio("Facial", "d", null, null, true);
        Resena r = new Resena(s, "Ana", 5, "Bien", "foto.jpg", EstadoResena.PUBLICADA);
        when(repo.findByEstadoOrderByFechaDescIdDesc(EstadoResena.PUBLICADA)).thenReturn(List.of(r));

        List<ResenaResponse> dtos = new ResenaService(repo, servicios, media).listarPublicadas();

        assertEquals(1, dtos.size());
        assertEquals("Ana", dtos.get(0).nombreClienta());
        assertEquals("Facial", dtos.get(0).nombreServicio());
    }

    @Test
    void listaPublicadasVacia() {
        ResenaRepository repo = mock(ResenaRepository.class);
        when(repo.findByEstadoOrderByFechaDescIdDesc(EstadoResena.PUBLICADA)).thenReturn(List.of());

        assertTrue(new ResenaService(repo, mock(ServicioRepository.class), mock(MediaStorage.class)).listarPublicadas().isEmpty());
    }

    @Test
    void publicarGuardaFotoYMapea() {
        ResenaRepository repo = mock(ResenaRepository.class);
        ServicioRepository servicios = mock(ServicioRepository.class);
        MediaStorage media = mock(MediaStorage.class);
        UUID servicioId = UUID.randomUUID();
        Servicio s = new Servicio("Facial", "d", null, null, true);
        when(servicios.findById(servicioId)).thenReturn(Optional.of(s));
        when(media.guardarFoto(any(), any())).thenReturn("fotos/guardada.jpg");
        when(repo.save(any(Resena.class))).thenAnswer(inv -> inv.getArgument(0));

        CrearResenaRequest req = new CrearResenaRequest("Ana", servicioId, 5, "Excelente", "");
        ResenaResponse dto = new ResenaService(repo, servicios, media).publicar(req, new byte[] {1, 2}, "foto.jpg");

        assertEquals("Ana", dto.nombreClienta());
        assertEquals("Facial", dto.nombreServicio());
        assertEquals("fotos/guardada.jpg", dto.fotoUrl());
        verify(media).guardarFoto(any(), any());
        verify(repo).save(any(Resena.class));
    }

    @Test
    void publicarRechazaHoneypot() {
        ResenaRepository repo = mock(ResenaRepository.class);
        ServicioRepository servicios = mock(ServicioRepository.class);
        MediaStorage media = mock(MediaStorage.class);
        CrearResenaRequest req = new CrearResenaRequest("Ana", UUID.randomUUID(), 5, "ok", "bot");

        assertThrows(ResponseStatusException.class,
                () -> new ResenaService(repo, servicios, media).publicar(req, new byte[] {1}, "f.jpg"));
        verify(media, never()).guardarFoto(any(), any());
        verify(repo, never()).save(any());
    }

    @Test
    void eliminarBorraResenaYLimpiaFoto() {
        ResenaRepository repo = mock(ResenaRepository.class);
        ServicioRepository servicios = mock(ServicioRepository.class);
        MediaStorage media = mock(MediaStorage.class);
        Servicio s = new Servicio("Facial", "d", null, null, true);
        Resena r = new Resena(s, "Ana", 5, "Bien", "fotos/x.jpg", EstadoResena.PUBLICADA);
        UUID id = UUID.randomUUID();
        when(repo.findById(id)).thenReturn(Optional.of(r));

        new ResenaService(repo, servicios, media).eliminar(id);

        verify(repo).delete(r);
        verify(media).eliminar("fotos/x.jpg");
    }
}
