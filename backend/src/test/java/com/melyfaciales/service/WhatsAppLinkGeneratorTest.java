package com.melyfaciales.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.melyfaciales.domain.Servicio;
import org.junit.jupiter.api.Test;

class WhatsAppLinkGeneratorTest {

    @Test
    void generaEnlaceValidoConServicioYNumeroConfigurado() {
        WhatsAppLinkGenerator generador = new WhatsAppLinkGenerator("5350000000");
        Servicio servicio = new Servicio("Limpieza facial", "Descripcion", null, true);

        String enlace = generador.construir(servicio);

        assertEquals("https://wa.me/5350000000?text=Hola+Mely%2C+quiero+informaci%C3%B3n+sobre+Limpieza+facial.", enlace);
    }

    @Test
    void normalizaElNumeroAntesDeConstruirElEnlace() {
        WhatsAppLinkGenerator generador = new WhatsAppLinkGenerator("+53 5000-0000");
        Servicio servicio = new Servicio("Limpieza facial", "Descripcion", null, true);

        String enlace = generador.construir(servicio);

        assertEquals("https://wa.me/5350000000?text=Hola+Mely%2C+quiero+informaci%C3%B3n+sobre+Limpieza+facial.", enlace);
    }

    @Test
    void fallaCuandoElNumeroNoEstaConfigurado() {
        WhatsAppLinkGenerator generador = new WhatsAppLinkGenerator("   ");
        Servicio servicio = new Servicio("Limpieza facial", "Descripcion", null, true);

        assertThrows(IllegalStateException.class, () -> generador.construir(servicio));
    }

    @Test
    void fallaCuandoElServicioEsNuloONoTieneNombre() {
        WhatsAppLinkGenerator generador = new WhatsAppLinkGenerator("5350000000");
        Servicio servicioSinNombre = new Servicio("   ", "Descripcion", null, true);

        assertThrows(IllegalArgumentException.class, () -> generador.construir(null));
        assertThrows(IllegalArgumentException.class, () -> generador.construir(servicioSinNombre));
    }
}
