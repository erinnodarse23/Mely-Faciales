package com.melyfaciales.infrastructure;

import com.melyfaciales.infrastructure.exception.MediaInvalidoException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DiscoMediaStorage implements MediaStorage {

    public static final int MAX_FOTO = 5 * 1024 * 1024;
    public static final int MAX_VIDEO = 20 * 1024 * 1024;

    private static final String PREFIJO_PUBLICO = "/media/";
    private static final String FOTOS = "fotos";
    private static final String VIDEOS = "videos";
    private static final Set<String> EXTENSIONES_FOTO = Set.of(".jpg", ".jpeg", ".png");
    private static final Set<String> EXTENSIONES_VIDEO = Set.of(".mp4", ".webm");
    private static final byte[] CABECERA_JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] CABECERA_PNG = {
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
    };
    private static final byte[] TIPO_FTYP = {0x66, 0x74, 0x79, 0x70};
    private static final byte[] TIPO_FREE = {0x66, 0x72, 0x65, 0x65};
    private static final byte[] TIPO_WIDE = {0x77, 0x69, 0x64, 0x65};
    private static final byte[] TIPO_SKIP = {0x73, 0x6B, 0x69, 0x70};
    private static final int MAX_CAJAS_PREVIAS = 8;
    private static final byte[] CABECERA_WEBM = {
            (byte) 0x1A, 0x45, (byte) 0xDF, (byte) 0xA3
    };
    private static final int MAX_NOMBRE_BASE = 80;

    private final Path directorio;

    public DiscoMediaStorage(@Value("${mely.media.dir}") String directorio) {
        if (directorio == null || directorio.isBlank()) {
            throw new IllegalStateException("El directorio de medios no está configurado");
        }
        this.directorio = Path.of(directorio).toAbsolutePath().normalize();
    }

    @Override
    public String guardarFoto(byte[] contenido, String nombreArchivo) {
        validar(contenido, nombreArchivo, true);
        return guardar(contenido, nombreArchivo, FOTOS);
    }

    @Override
    public String guardarVideo(byte[] contenido, String nombreArchivo) {
        validar(contenido, nombreArchivo, false);
        return guardar(contenido, nombreArchivo, VIDEOS);
    }

    private void validar(byte[] contenido, String nombreArchivo, boolean foto) {
        if (contenido == null || contenido.length == 0) {
            throw new MediaInvalidoException("El contenido del medio no puede estar vacío");
        }
        String nombre = nombreArchivo == null ? "" : nombreArchivo;
        int punto = nombre.lastIndexOf('.');
        String extension = punto < 0 ? "" : nombre.substring(punto);
        if (!extension.equals(extension.toLowerCase(Locale.ROOT))) {
            throw new MediaInvalidoException("La extensión del medio debe estar en minúsculas");
        }
        Set<String> permitidas = foto ? EXTENSIONES_FOTO : EXTENSIONES_VIDEO;
        if (!permitidas.contains(extension)) {
            throw new MediaInvalidoException(foto
                    ? "La extensión de la foto no es permitida"
                    : "La extensión del video no es permitida");
        }
        int maximo = foto ? MAX_FOTO : MAX_VIDEO;
        if (contenido.length > maximo) {
            throw new MediaInvalidoException(foto
                    ? "La foto supera el tamaño máximo de 5 MB"
                    : "El video supera el tamaño máximo de 20 MB");
        }
        if (foto && !coincideCabecera(contenido,
                extension.equals(".png") ? CABECERA_PNG : CABECERA_JPEG, 0)) {
            throw new MediaInvalidoException("La cabecera de la foto no es válida");
        }
        if (!foto && !coincideCabeceraVideo(contenido, extension)) {
            throw new MediaInvalidoException("La cabecera del video no es válida");
        }
    }

    private boolean coincideCabecera(byte[] contenido, byte[] esperada, int offset) {
        if (contenido.length < offset + esperada.length) {
            return false;
        }
        for (int i = 0; i < esperada.length; i++) {
            if (contenido[offset + i] != esperada[i]) {
                return false;
            }
        }
        return true;
    }

    private boolean coincideCabeceraVideo(byte[] contenido, String extension) {
        if (extension.equals(".webm")) {
            return coincideCabecera(contenido, CABECERA_WEBM, 0);
        }
        int tipo = 4;
        for (int caja = 0; caja < MAX_CAJAS_PREVIAS && tipo + 4 <= contenido.length; caja++) {
            if (coincideCabecera(contenido, TIPO_FTYP, tipo)) {
                return true;
            }
            if (!esCajaPrevia(contenido, tipo)) {
                return false;
            }
            long tamano = leerEntero(contenido, tipo - 4);
            if (tamano < 8 || tamano > contenido.length) {
                return false;
            }
            int siguiente = (int) (tipo - 4 + tamano);
            if (siguiente <= tipo - 4) {
                return false;
            }
            tipo = siguiente + 4;
        }
        return false;
    }

    private boolean esCajaPrevia(byte[] contenido, int tipo) {
        return coincideCabecera(contenido, TIPO_FREE, tipo)
                || coincideCabecera(contenido, TIPO_WIDE, tipo)
                || coincideCabecera(contenido, TIPO_SKIP, tipo);
    }

    private static long leerEntero(byte[] contenido, int inicio) {
        return ((contenido[inicio] & 0xFFL) << 24)
                | ((contenido[inicio + 1] & 0xFFL) << 16)
                | ((contenido[inicio + 2] & 0xFFL) << 8)
                | (contenido[inicio + 3] & 0xFFL);
    }

    private String guardar(byte[] contenido, String nombreArchivo, String subcarpeta) {
        try {
            Path destinoCarpeta = directorio.resolve(subcarpeta);
            Files.createDirectories(destinoCarpeta);
            String nombre = UUID.randomUUID() + "_" + nombreSeguro(nombreArchivo);
            Files.write(destinoCarpeta.resolve(nombre), contenido);
            return PREFIJO_PUBLICO + subcarpeta + "/" + nombre;
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar el medio", e);
        }
    }

    private String nombreSeguro(String nombreArchivo) {
        String base = nombreArchivo == null ? "" : nombreArchivo;
        int punto = base.lastIndexOf('.');
        String extension = punto < 0 ? "" : base.substring(punto).toLowerCase(Locale.ROOT);
        String sinExtension = punto < 0 ? base : base.substring(0, punto);
        String limpio = sinExtension.replaceAll("[^A-Za-z0-9_-]", "_");
        if (limpio.isEmpty()) {
            limpio = "archivo";
        }
        if (limpio.length() > MAX_NOMBRE_BASE) {
            limpio = limpio.substring(0, MAX_NOMBRE_BASE);
        }
        return limpio + extension;
    }

    @Override
    public void eliminar(String url) {
        if (url == null || url.isBlank()) {
            return;
        }
        String relativa = url.replace('\\', '/');
        if (relativa.startsWith(PREFIJO_PUBLICO)) {
            relativa = relativa.substring(PREFIJO_PUBLICO.length());
        }
        Path objetivo = directorio.resolve(relativa).normalize();
        Path fotos = directorio.resolve(FOTOS);
        Path videos = directorio.resolve(VIDEOS);
        if (!objetivo.startsWith(fotos) && !objetivo.startsWith(videos)) {
            return;
        }
        if (!Files.isRegularFile(objetivo)) {
            return;
        }
        try {
            Files.deleteIfExists(objetivo);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo eliminar el medio", e);
        }
    }
}
