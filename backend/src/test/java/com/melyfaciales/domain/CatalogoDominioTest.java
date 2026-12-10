package com.melyfaciales.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class CatalogoDominioTest {

    @Test
    void microServicioYSobreMiConservanDatos() {
        MicroServicio micro = new MicroServicio("Limpieza", "Desc", "videos/m.mp4", 1, true);
        SobreMi sobreMi = new SobreMi("Direccion", "Frase", "fotos/mely.jpg");

        assertEquals("Limpieza", micro.getNombre());
        assertEquals("Desc", micro.getDescripcion());
        assertEquals("videos/m.mp4", micro.getVideoUrl());
        assertEquals(1, micro.getOrden());
        assertTrue(micro.isActivo());
        assertEquals("Direccion", sobreMi.getDireccion());
        assertEquals("Frase", sobreMi.getFrase());
        assertEquals("fotos/mely.jpg", sobreMi.getFotoUrl());
    }

    @Test
    void servicioConPrecioYResenaConFecha() {
        Servicio servicio = new Servicio("Facial", "Desc", "img.jpg", new BigDecimal("25.50"), true);
        Resena resena = new Resena(servicio, "Clienta", 5, "Bien", "foto.jpg", EstadoResena.PUBLICADA);

        assertEquals(new BigDecimal("25.50"), servicio.getPrecio());
        assertNotNull(resena.getFecha());
        assertTrue(!resena.getFecha().isAfter(Instant.now().plusSeconds(5)));
    }
}
