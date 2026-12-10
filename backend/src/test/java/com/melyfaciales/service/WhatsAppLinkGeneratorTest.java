package com.melyfaciales.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.melyfaciales.domain.Servicio;
import org.junit.jupiter.api.Test;

class WhatsAppLinkGeneratorTest {

    @Test
    void generaEnlaceValidoConServicioYNumeroConfigurado() {
        WhatsAppLinkGenerator generador = new WhatsAppLinkGenerator("5350000000");
        Servicio servicio = new Servicio("Limpieza facial", "Descripcion", null, null, true);

        String enlace = generador.construir(servicio);

        assertEquals("https://wa.me/5350000000?text=Hola+Mely%2C+quiero+informaci%C3%B3n+sobre+Limpieza+facial.", enlace);
    }

    @Test
    void normalizaElNumeroAntesDeConstruirElEnlace() {
        WhatsAppLinkGenerator generador = new WhatsAppLinkGenerator("+53 5000-0000");
        Servicio servicio = new Servicio("Limpieza facial", "Descripcion", null, null, true);

        String enlace = generador.construir(servicio);

        assertEquals("https://wa.me/5350000000?text=Hola+Mely%2C+quiero+informaci%C3%B3n+sobre+Limpieza+facial.", enlace);
    }

    @Test
    void fallaCuandoElNumeroNoEstaConfigurado() {
        WhatsAppLinkGenerator generador = new WhatsAppLinkGenerator("   ");
        Servicio servicio = new Servicio("Limpieza facial", "Descripcion", null, null, true);

        assertThrows(IllegalStateException.class, () -> generador.construir(servicio));
    }

    @Test
    void fallaCuandoElServicioEsNuloONoTieneNombre() {
        WhatsAppLinkGenerator generador = new WhatsAppLinkGenerator("5350000000");
        Servicio servicioSinNombre = new Servicio("   ", "Descripcion", null, null, true);

        assertThrows(IllegalArgumentException.class, () -> generador.construir(null));
        assertThrows(IllegalArgumentException.class, () -> generador.construir(servicioSinNombre));
    }

    @Test
    void fallaCuandoElNumeroEsNuloOSinDigitos() {
        Servicio servicio = new Servicio("Limpieza facial", "Descripcion", null, null, true);

        assertThrows(IllegalStateException.class,
                () -> new WhatsAppLinkGenerator(null).construir(servicio));
        assertThrows(IllegalStateException.class,
                () -> new WhatsAppLinkGenerator("abc").construir(servicio));
    }

    @Test
    void normalizaElPrefijoInternacionalCeroCero() {
        WhatsAppLinkGenerator generador = new WhatsAppLinkGenerator("0053 5000-0000");
        Servicio servicio = new Servicio("Limpieza facial", "Descripcion", null, null, true);

        String enlace = generador.construir(servicio);

        assertEquals("https://wa.me/5350000000?text=Hola+Mely%2C+quiero+informaci%C3%B3n+sobre+Limpieza+facial.", enlace);
    }

    @Test
    void codificaAcentosYCaracteresEspeciales() {
        WhatsAppLinkGenerator generador = new WhatsAppLinkGenerator("5350000000");
        Servicio servicio = new Servicio("Limpieza & hidratación", "Descripcion", null, null, true);

        String enlace = generador.construir(servicio);

        assertTrue(enlace.contains("Limpieza+%26+hidrataci%C3%B3n"));
    }

    @Test
    void fallaCuandoElNumeroEsImplausible() {
        Servicio servicio = new Servicio("Limpieza facial", "Descripcion", null, null, true);

        assertThrows(IllegalStateException.class,
                () -> new WhatsAppLinkGenerator("0").construir(servicio));
        assertThrows(IllegalStateException.class,
                () -> new WhatsAppLinkGenerator("123").construir(servicio));
        assertThrows(IllegalStateException.class,
                () -> new WhatsAppLinkGenerator("1234567890123456").construir(servicio));
    }
}
