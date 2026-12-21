package com.melyfaciales.service;

import com.melyfaciales.domain.EstadoResena;
import com.melyfaciales.domain.Resena;
import com.melyfaciales.domain.ResenaFoto;
import com.melyfaciales.domain.Servicio;
import com.melyfaciales.domain.ServicioOpcion;
import com.melyfaciales.dto.request.CrearResenaRequest;
import com.melyfaciales.dto.response.ResenaResponse;
import com.melyfaciales.infrastructure.MediaStorage;
import com.melyfaciales.repository.ResenaRepository;
import com.melyfaciales.repository.ServicioOpcionRepository;
import com.melyfaciales.repository.ServicioRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.Normalizer;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ResenaService implements GestionResenas {

    private static final int MAX_FOTOS = 3;
    private static final int MAX_RESENAS_POR_IP = 1;
    private static final Duration VENTANA_IP = Duration.ofMinutes(60);

    private final ResenaRepository resenas;
    private final ServicioRepository servicios;
    private final ServicioOpcionRepository opciones;
    private final MediaStorage media;

    public ResenaService(ResenaRepository resenas, ServicioRepository servicios,
                         ServicioOpcionRepository opciones, MediaStorage media) {
        this.resenas = resenas;
        this.servicios = servicios;
        this.opciones = opciones;
        this.media = media;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResenaResponse> listarPublicadas() {
        return resenas.findByEstadoOrderByFechaDescIdDesc(EstadoResena.PUBLICADA).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ResenaResponse obtenerPublicada(UUID id) {
        Resena resena = resenas.findById(id)
                .filter(r -> r.getEstado() == EstadoResena.PUBLICADA)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reseña no encontrada"));
        return toResponse(resena);
    }

    @Override
    @Transactional
    public ResenaResponse publicar(CrearResenaRequest datos, List<byte[]> fotos, List<String> nombresArchivo, String ipEnvio) {
        if (datos.honeypot() != null && !datos.honeypot().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solicitud inválida");
        }
        if (fotos == null || nombresArchivo == null || fotos.size() != nombresArchivo.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datos de fotos inválidos");
        }
        if (fotos.size() > MAX_FOTOS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Máximo 3 fotos por reseña");
        }

        if (datos.servicioIds() == null || datos.servicioIds().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona al menos un servicio");
        }
        if (datos.servicioIds().stream().anyMatch(Objects::isNull)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El servicio es inválido");
        }
        if (datos.opcionIds() != null && datos.opcionIds().stream().anyMatch(Objects::isNull)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La opción es inválida");
        }

        List<UUID> idsServicios = datos.servicioIds().stream().distinct().toList();
        List<UUID> idsOpciones = datos.opcionIds() == null
                ? List.of()
                : datos.opcionIds().stream().distinct().toList();

        String nombre = normalizarTexto(datos.nombreClienta());
        String apellido = normalizarTexto(datos.apellidoCliente());
        String comentario = normalizarTexto(datos.comentario());
        if (nombre.length() < 2 || nombre.length() > 80) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre debe tener entre 2 y 80 caracteres");
        }
        if (apellido.length() < 2 || apellido.length() > 80) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Los apellidos deben tener entre 2 y 80 caracteres");
        }
        if (comentario.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El comentario es obligatorio");
        }
        if (comentario.length() > 2000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El comentario no debe superar 2000 caracteres");
        }

        String ip = normalizarIp(ipEnvio);
        if (ip != null && resenas.countByIpEnvioAndFechaAfter(ip, Instant.now().minus(VENTANA_IP)) >= MAX_RESENAS_POR_IP) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Solo se permite una reseña por persona.");
        }

        String huella = huellaPersona(nombre, apellido);
        if (resenas.existsByEstadoAndHuellaPersona(EstadoResena.PUBLICADA, huella)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Solo se permite una reseña por persona.");
        }

        Map<UUID, Servicio> seleccionados = new LinkedHashMap<>();
        for (UUID id : idsServicios) {
            Servicio servicio = servicios.findById(id)
                    .filter(Servicio::isActivo)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no disponible"));
            seleccionados.put(id, servicio);
        }

        List<ServicioOpcion> elegidas = idsOpciones.isEmpty()
                ? List.of()
                : opciones.findAllById(idsOpciones);
        if (elegidas.size() != idsOpciones.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Alguna opción no está disponible");
        }
        for (ServicioOpcion opcion : elegidas) {
            Servicio servicio = opcion.getServicio();
            if (!opcion.isActivo() || servicio == null || !seleccionados.containsKey(servicio.getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Las opciones deben pertenecer a los servicios seleccionados");
            }
        }

        for (Servicio servicio : seleccionados.values()) {
            boolean requiereOpcion = servicio.getOpciones().stream().anyMatch(ServicioOpcion::isActivo);
            boolean tieneOpcion = elegidas.stream()
                    .anyMatch(opcion -> opcion.getServicio() != null
                            && servicio.getId().equals(opcion.getServicio().getId()));
            if (requiereOpcion && !tieneOpcion) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Selecciona una opción para " + servicio.getNombre());
            }
        }

        List<String> urlsGuardadas = new ArrayList<>();
        try {
            for (int i = 0; i < fotos.size(); i++) {
                urlsGuardadas.add(media.guardarFoto(fotos.get(i), nombresArchivo.get(i)));
            }
            Servicio principal = seleccionados.values().stream()
                    .min(Comparator.comparing(Servicio::getNombre))
                    .orElseThrow();
            Resena resena = new Resena(
                    principal,
                    nombre,
                    apellido,
                    datos.valoracion(),
                    comentario,
                    EstadoResena.PUBLICADA);
            resena.registrarEnvio(ip, huella);
            for (Servicio servicio : seleccionados.values()) {
                resena.agregarServicio(servicio);
            }
            for (ServicioOpcion opcion : elegidas) {
                resena.agregarOpcion(opcion);
            }
            for (int i = 0; i < urlsGuardadas.size(); i++) {
                resena.agregarFoto(new ResenaFoto(urlsGuardadas.get(i), i));
            }
            Resena guardada = resenas.save(resena);
            return toResponse(guardada);
        } catch (RuntimeException e) {
            urlsGuardadas.forEach(this::eliminarArchivoBestEffort);
            throw e;
        }
    }

    @Override
    @Transactional
    public void eliminar(UUID id) {
        Resena resena = resenas.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reseña no encontrada"));
        List<String> urls = new ArrayList<>(resena.getFotoUrls());
        resenas.delete(resena);
        if (!urls.isEmpty() && TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    urls.forEach(ResenaService.this::eliminarArchivoBestEffort);
                }
            });
        } else {
            urls.forEach(this::eliminarArchivoBestEffort);
        }
    }

    private ResenaResponse toResponse(Resena r) {
        List<String> servicios = r.getServicios();
        List<String> opciones = r.getOpciones();
        String nombreServicio = servicios.isEmpty()
                ? (r.getServicio() == null ? null : r.getServicio().getNombre())
                : servicios.get(0);
        return new ResenaResponse(
                r.getId(),
                r.getNombreClienta(),
                r.getApellidoCliente(),
                r.getFotoUrls(),
                r.getValoracion(),
                r.getComentario(),
                r.getFecha(),
                nombreServicio,
                servicios,
                opciones);
    }

    private String normalizarTexto(String valor) {
        return valor == null ? "" : valor.trim().replaceAll("\\s+", " ");
    }

    private String normalizarIp(String ipEnvio) {
        if (ipEnvio == null) {
            return null;
        }
        String valor = ipEnvio.trim();
        return valor.isEmpty() ? null : valor;
    }

    private String huellaPersona(String nombre, String apellido) {
        String base = normalizarClave(nombre) + "|" + normalizarClave(apellido);
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(base.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("No se pudo calcular la huella de la reseña", e);
        }
    }

    private String normalizarClave(String valor) {
        String sinAcentos = Normalizer.normalize(normalizarTexto(valor), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        return sinAcentos.toLowerCase(Locale.ROOT);
    }

    private void eliminarArchivoBestEffort(String ruta) {
        try {
            media.eliminar(ruta);
        } catch (RuntimeException ignored) {
            // best-effort: no bloquear la respuesta por una limpieza fallida
        }
    }
}
