package com.melyfaciales.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class DominioTest {

    private Servicio servicio() {
        return new Servicio("Limpieza facial", "Descripción anterior", "fotos/antigua.jpg", null, true);
    }

    @Test
    void publicarAsignaEstado() {
        Resena resena = new Resena(servicio(), "Clienta", "López", 5, "Excelente", null);

        resena.publicar();

        assertEquals(EstadoResena.PUBLICADA, resena.getEstado());
    }

    @Test
    void agregarFotosConservaElOrden() {
        Resena resena = new Resena(servicio(), "Clienta", "López", 4, "Muy bien", EstadoResena.PUBLICADA);

        resena.agregarFoto(new ResenaFoto("fotos/2.png", 1));
        resena.agregarFoto(new ResenaFoto("fotos/1.png", 0));

        assertEquals(List.of("fotos/1.png", "fotos/2.png"), resena.getFotoUrls());
        assertEquals("López", resena.getApellidoCliente());
    }

    @Test
    void actualizarContenidoServicioReemplazaValores() {
        Servicio servicio = servicio();

        servicio.actualizarContenido("Nueva descripción", "fotos/nueva.jpg", null, false);

        assertEquals("Nueva descripción", servicio.getDescripcion());
        assertEquals("fotos/nueva.jpg", servicio.getImagenUrl());
        assertFalse(servicio.isActivo());
    }

    @Test
    void actualizarContenidoPublicacionValidaUrl() {
        Publicacion publicacion = new Publicacion(servicio(), TipoPublicacion.VIDEO,
                "videos/antiguo.mp4", "Descripción antigua");

        publicacion.actualizarContenido("videos/nuevo.mp4", "Descripción nueva");

        assertEquals("videos/nuevo.mp4", publicacion.getUrl());
        assertEquals("Descripción nueva", publicacion.getDescripcion());
        assertThrows(IllegalArgumentException.class,
                () -> publicacion.actualizarContenido("  ", "Sin URL"));
    }
}
