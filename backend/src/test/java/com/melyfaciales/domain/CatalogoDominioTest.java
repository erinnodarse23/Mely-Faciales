package com.melyfaciales.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class CatalogoDominioTest {

    @Test
    void servicioConOpcionYSobreMiConservanDatos() {
        Servicio servicio = new Servicio("Facial", "Desc", "Incluye", "img.jpg", "videos/m.mp4",
                new BigDecimal("25.50"), 2, true);
        servicio.agregarOpcion(new ServicioOpcion("Limpieza", "Desc", "Incluye", 1, true));
        SobreMi sobreMi = new SobreMi("Direccion", "Frase", "fotos/mely.jpg");

        assertEquals("Incluye", servicio.getIncluye());
        assertEquals("videos/m.mp4", servicio.getVideoUrl());
        assertEquals(2, servicio.getOrden());
        assertEquals("Limpieza", servicio.getOpciones().getFirst().getNombre());
        assertEquals(1, servicio.getOpciones().getFirst().getOrden());
        assertTrue(servicio.getOpciones().getFirst().isActivo());
        assertEquals("Direccion", sobreMi.getDireccion());
        assertEquals("Frase", sobreMi.getFrase());
        assertEquals("fotos/mely.jpg", sobreMi.getFotoUrl());
    }

    @Test
    void servicioConPrecioYResenaConFecha() {
        Servicio servicio = new Servicio("Facial", "Desc", "img.jpg", new BigDecimal("25.50"), true);
        Resena resena = new Resena(servicio, "Clienta", "García", 5, "Bien", EstadoResena.PUBLICADA);

        assertEquals(new BigDecimal("25.50"), servicio.getPrecio());
        assertEquals("García", resena.getApellidoCliente());
        assertNotNull(resena.getFecha());
        assertTrue(!resena.getFecha().isAfter(Instant.now().plusSeconds(5)));
    }
}
