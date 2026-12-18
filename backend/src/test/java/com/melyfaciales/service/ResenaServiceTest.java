package com.melyfaciales.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.melyfaciales.domain.EstadoResena;
import com.melyfaciales.domain.Resena;
import com.melyfaciales.domain.ResenaFoto;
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
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class ResenaServiceTest {

    @Test
    void listaPublicadasConDatos() {
        ResenaRepository repo = mock(ResenaRepository.class);
        ServicioRepository servicios = mock(ServicioRepository.class);
        MediaStorage media = mock(MediaStorage.class);
        Servicio s = new Servicio("Facial", "d", null, null, true);
        Resena r = new Resena(s, "Ana", "Ruiz", 5, "Bien", EstadoResena.PUBLICADA);
        r.agregarFoto(new ResenaFoto("/media/fotos/1.png", 0));
        when(repo.findByEstadoOrderByFechaDescIdDesc(EstadoResena.PUBLICADA)).thenReturn(List.of(r));

        List<ResenaResponse> dtos = new ResenaService(repo, servicios, media).listarPublicadas();

        assertEquals(1, dtos.size());
        assertEquals("Ana", dtos.get(0).nombreClienta());
        assertEquals("Ruiz", dtos.get(0).apellidoCliente());
        assertEquals(List.of("/media/fotos/1.png"), dtos.get(0).fotoUrls());
        assertEquals("Facial", dtos.get(0).nombreServicio());
    }

    @Test
    void listaPublicadasVacia() {
        ResenaRepository repo = mock(ResenaRepository.class);
        when(repo.findByEstadoOrderByFechaDescIdDesc(EstadoResena.PUBLICADA)).thenReturn(List.of());

        assertTrue(new ResenaService(repo, mock(ServicioRepository.class), mock(MediaStorage.class)).listarPublicadas().isEmpty());
    }

    @Test
    void publicarGuardaFotosYMapea() {
        ResenaRepository repo = mock(ResenaRepository.class);
        ServicioRepository servicios = mock(ServicioRepository.class);
        MediaStorage media = mock(MediaStorage.class);
        UUID servicioId = UUID.randomUUID();
        Servicio s = new Servicio("Facial", "d", null, null, true);
        when(servicios.findById(servicioId)).thenReturn(Optional.of(s));
        when(media.guardarFoto(any(), any())).thenReturn("/media/fotos/1.png", "/media/fotos/2.png");
        when(repo.save(any(Resena.class))).thenAnswer(inv -> inv.getArgument(0));

        CrearResenaRequest req = new CrearResenaRequest("Ana", "Ruiz", servicioId, 5, "Excelente", "");
        ResenaResponse dto = new ResenaService(repo, servicios, media).publicar(
                req,
                List.of(new byte[] {1}, new byte[] {2}),
                List.of("uno.png", "dos.png"));

        assertEquals("Ana", dto.nombreClienta());
        assertEquals("Ruiz", dto.apellidoCliente());
        assertEquals("Facial", dto.nombreServicio());
        assertEquals(List.of("/media/fotos/1.png", "/media/fotos/2.png"), dto.fotoUrls());
        verify(media, times(2)).guardarFoto(any(), any());
        verify(repo).save(any(Resena.class));
    }

    @Test
    void publicarSinFotosNoGuardaArchivos() {
        ResenaRepository repo = mock(ResenaRepository.class);
        ServicioRepository servicios = mock(ServicioRepository.class);
        MediaStorage media = mock(MediaStorage.class);
        UUID servicioId = UUID.randomUUID();
        when(servicios.findById(servicioId)).thenReturn(Optional.of(new Servicio("Facial", "d", null, null, true)));
        when(repo.save(any(Resena.class))).thenAnswer(inv -> inv.getArgument(0));

        CrearResenaRequest req = new CrearResenaRequest("Ana", "Ruiz", servicioId, 5, "Excelente", "");
        ResenaResponse dto = new ResenaService(repo, servicios, media).publicar(req, List.of(), List.of());

        assertTrue(dto.fotoUrls().isEmpty());
        verify(media, never()).guardarFoto(any(), any());
        verify(repo).save(any(Resena.class));
    }

    @Test
    void publicarRechazaMasDeTresFotos() {
        ResenaRepository repo = mock(ResenaRepository.class);
        ServicioRepository servicios = mock(ServicioRepository.class);
        MediaStorage media = mock(MediaStorage.class);
        CrearResenaRequest req = new CrearResenaRequest("Ana", "Ruiz", UUID.randomUUID(), 5, "Excelente", "");

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> new ResenaService(repo, servicios, media).publicar(
                        req,
                        List.of(new byte[] {1}, new byte[] {1}, new byte[] {1}, new byte[] {1}),
                        List.of("1.png", "2.png", "3.png", "4.png")));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        assertEquals("Máximo 3 fotos por reseña", error.getReason());
        verify(media, never()).guardarFoto(any(), any());
        verify(repo, never()).save(any());
    }

    @Test
    void publicarRechazaHoneypot() {
        ResenaRepository repo = mock(ResenaRepository.class);
        ServicioRepository servicios = mock(ServicioRepository.class);
        MediaStorage media = mock(MediaStorage.class);
        CrearResenaRequest req = new CrearResenaRequest("Ana", "Ruiz", UUID.randomUUID(), 5, "ok", "bot");

        assertThrows(ResponseStatusException.class,
                () -> new ResenaService(repo, servicios, media).publicar(req, List.of(), List.of()));
        verify(media, never()).guardarFoto(any(), any());
        verify(repo, never()).save(any());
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
        when(repo.findById(id)).thenReturn(Optional.of(r));

        new ResenaService(repo, servicios, media).eliminar(id);

        verify(repo).delete(r);
        verify(media).eliminar("/media/fotos/1.png");
        verify(media).eliminar("/media/fotos/2.png");
    }
}
