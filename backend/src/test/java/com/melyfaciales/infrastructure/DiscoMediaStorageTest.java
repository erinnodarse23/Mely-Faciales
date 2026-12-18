package com.melyfaciales.infrastructure;

import com.melyfaciales.infrastructure.exception.MediaInvalidoException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DiscoMediaStorageTest {

    private static final byte[] JPEG = {
            (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x00, 0x01
    };

    private static final byte[] PNG = {
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00, 0x01
    };

    private static final byte[] MP4 = {
            0x00, 0x00, 0x00, 0x18, 0x66, 0x74, 0x79, 0x70,
            0x69, 0x73, 0x6F, 0x6D
    };

    private static final byte[] MP4_CON_FREE = {
            0x00, 0x00, 0x00, 0x10, 0x66, 0x72, 0x65, 0x65,
            0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
            0x00, 0x00, 0x00, 0x18, 0x66, 0x74, 0x79, 0x70,
            0x69, 0x73, 0x6F, 0x6D, 0x00, 0x00, 0x00, 0x00
    };

    @TempDir
    Path temporal;

    private DiscoMediaStorage storage;

    @BeforeEach
    void setUp() {
        storage = new DiscoMediaStorage(temporal.toString());
    }

    private Path archivo(String url) {
        return temporal.resolve(url.replaceFirst("^/media/", ""));
    }

    @Test
    void guardarFotoCreaUrlPublicaYArchivo() throws IOException {
        String url = storage.guardarFoto(JPEG, "foto.jpg");
        Path archivo = archivo(url);

        assertTrue(url.startsWith("/media/fotos/"));
        assertFalse(url.contains(".."));
        assertTrue(Files.exists(archivo));
        assertArrayEquals(JPEG, Files.readAllBytes(archivo));
        assertTrue(url.endsWith(".jpg"));
    }

    @Test
    void guardarVideoCreaUrlPublicaYArchivo() throws IOException {
        String url = storage.guardarVideo(MP4, "clip.mp4");
        Path archivo = archivo(url);

        assertTrue(url.startsWith("/media/videos/"));
        assertFalse(url.contains(".."));
        assertTrue(Files.exists(archivo));
        assertArrayEquals(MP4, Files.readAllBytes(archivo));
        assertTrue(url.endsWith(".mp4"));
    }

    @Test
    void eliminarRemovesStoredFile() {
        String url = storage.guardarFoto(PNG, "borrar.png");
        Path archivo = archivo(url);
        assertTrue(Files.exists(archivo));

        storage.eliminar(url);

        assertFalse(Files.exists(archivo));
    }

    @Test
    void eliminarAceptaUrlsPublicasYRelativas() throws IOException {
        String publica = storage.guardarFoto(PNG, "publica.png");
        String relativa = storage.guardarFoto(PNG, "relativa.png");
        Path archivoPublica = archivo(publica);
        Path archivoRelativa = temporal.resolve(relativa.replaceFirst("^/media/", ""));

        storage.eliminar(publica);
        storage.eliminar(relativa.replaceFirst("^/media/", ""));

        assertFalse(Files.exists(archivoPublica));
        assertFalse(Files.exists(archivoRelativa));
    }

    @Test
    void guardarFotoSanitizesTraversalName() {
        String url = storage.guardarFoto(PNG, "../malicioso.png");
        String nombre = Path.of(url).getFileName().toString();
        Path archivo = archivo(url).normalize();

        assertFalse(url.contains(".."));
        assertTrue(nombre.matches("[A-Za-z0-9_-]+\\.png"));
        assertTrue(archivo.startsWith(temporal.toAbsolutePath().normalize()));
        assertTrue(Files.exists(archivo));
    }

    @Test
    void guardarFotoRechazaExtensionNoPermitida() {
        assertThrows(MediaInvalidoException.class,
                () -> storage.guardarFoto(JPEG, "foto.gif"));
    }

    @Test
    void guardarFotoRechazaCabeceraInvalida() {
        assertThrows(MediaInvalidoException.class,
                () -> storage.guardarFoto(new byte[]{1, 2, 3, 4}, "foto.jpg"));
    }

    @Test
    void guardarFotoRechazaTamanoMayorACincoMB() {
        byte[] contenido = Arrays.copyOf(JPEG, 5 * 1024 * 1024 + 1);

        assertThrows(MediaInvalidoException.class,
                () -> storage.guardarFoto(contenido, "foto.jpg"));
    }

    @Test
    void guardarVideoRechazaExtensionNoPermitida() {
        assertThrows(MediaInvalidoException.class,
                () -> storage.guardarVideo(PNG, "clip.avi"));
    }

    @Test
    void guardarFotoRechazaContenidoNuloOVacioYNombreNulo() {
        assertThrows(MediaInvalidoException.class,
                () -> storage.guardarFoto(null, "foto.jpg"));
        assertThrows(MediaInvalidoException.class,
                () -> storage.guardarFoto(new byte[0], "foto.jpg"));
        assertThrows(MediaInvalidoException.class,
                () -> storage.guardarFoto(PNG, null));
    }

    @Test
    void guardarFotoRechazaExtensionEnMayusculas() {
        assertThrows(MediaInvalidoException.class,
                () -> storage.guardarFoto(PNG, "foto.JPG"));
    }

    @Test
    void guardarFotoAceptaExactamenteCincoMB() throws IOException {
        byte[] contenido = Arrays.copyOf(JPEG, 5 * 1024 * 1024);
        String url = storage.guardarFoto(contenido, "foto.jpg");
        assertEquals(5 * 1024 * 1024, Files.size(archivo(url)));
    }

    @Test
    void guardarVideoRechazaTamanoMayorAVeinteMB() {
        byte[] contenido = Arrays.copyOf(MP4, 20 * 1024 * 1024 + 1);
        assertThrows(MediaInvalidoException.class,
                () -> storage.guardarVideo(contenido, "clip.mp4"));
    }

    @Test
    void guardarVideoRechazaCabeceraInvalida() {
        assertThrows(MediaInvalidoException.class,
                () -> storage.guardarVideo(PNG, "clip.mp4"));
    }

    @Test
    void eliminarNoBorraDirectoriosNiRutasFueraDelDirectorio() throws IOException {
        Files.createDirectories(temporal.resolve("fotos"));
        storage.eliminar("fotos");
        storage.eliminar(".");
        storage.eliminar("../fuera");
        storage.eliminar("/media/fotos");
        storage.eliminar("/media/../fuera");
        storage.eliminar(null);
        storage.eliminar("   ");
        assertTrue(Files.exists(temporal.resolve("fotos")));
    }

    @Test
    void eliminarNoBorraArchivosFueraDeFotosNiVideos() throws IOException {
        Files.createDirectories(temporal.resolve("fotos"));
        Path raiz = temporal.resolve("raiz.png");
        Files.write(raiz, PNG);

        storage.eliminar("fotos/../raiz.png");
        storage.eliminar("videos/../raiz.png");
        storage.eliminar("/media/fotos/../raiz.png");
        storage.eliminar("/media/videos/../raiz.png");

        assertTrue(Files.exists(raiz));
    }

    @Test
    void guardarFotoTruncaNombreMuyLargo() throws IOException {
        String url = storage.guardarFoto(PNG, "a".repeat(300) + ".png");
        Path archivo = archivo(url);

        assertTrue(Files.exists(archivo));
        assertTrue(archivo.getFileName().toString().length() <= 125);
        assertTrue(url.endsWith(".png"));
    }

    @Test
    void constructorRechazaDirectorioVacio() {
        assertThrows(IllegalStateException.class, () -> new DiscoMediaStorage(null));
        assertThrows(IllegalStateException.class, () -> new DiscoMediaStorage(""));
        assertThrows(IllegalStateException.class, () -> new DiscoMediaStorage("   "));
    }

    @Test
    void guardarVideoAceptaMp4ConCajaFreeAntesDeFtyp() {
        String url = storage.guardarVideo(MP4_CON_FREE, "clip.mp4");

        assertTrue(url.startsWith("/media/videos/"));
    }

    @Test
    void guardarVideoRechazaArchivoSinFtyp() {
        byte[] soloFree = Arrays.copyOf(MP4_CON_FREE, 16);

        assertThrows(MediaInvalidoException.class,
                () -> storage.guardarVideo(soloFree, "clip.mp4"));
    }
}
