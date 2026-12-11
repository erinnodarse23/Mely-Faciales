package com.melyfaciales.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.melyfaciales.domain.EstadoResena;
import com.melyfaciales.domain.Resena;
import com.melyfaciales.domain.Servicio;
import com.melyfaciales.dto.response.ResenaResponse;
import com.melyfaciales.repository.ResenaRepository;
import java.util.List;
import org.junit.jupiter.api.Test;

class ResenaServiceTest {

    @Test
    void listaPublicadasConDatos() {
        ResenaRepository repo = mock(ResenaRepository.class);
        Servicio s = new Servicio("Facial", "d", null, null, true);
        Resena r = new Resena(s, "Ana", 5, "Bien", "foto.jpg", EstadoResena.PUBLICADA);
        when(repo.findByEstadoOrderByFechaDescIdDesc(EstadoResena.PUBLICADA)).thenReturn(List.of(r));

        List<ResenaResponse> dtos = new ResenaService(repo).listarPublicadas();

        assertEquals(1, dtos.size());
        assertEquals("Ana", dtos.get(0).nombreClienta());
        assertEquals("Facial", dtos.get(0).nombreServicio());
    }

    @Test
    void listaPublicadasVacia() {
        ResenaRepository repo = mock(ResenaRepository.class);
        when(repo.findByEstadoOrderByFechaDescIdDesc(EstadoResena.PUBLICADA)).thenReturn(List.of());

        assertTrue(new ResenaService(repo).listarPublicadas().isEmpty());
    }
}
