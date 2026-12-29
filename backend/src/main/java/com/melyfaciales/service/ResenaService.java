package com.melyfaciales.service;

import com.melyfaciales.domain.EstadoResena;
import com.melyfaciales.domain.Resena;
import com.melyfaciales.domain.ResenaFoto;
import com.melyfaciales.domain.ResenaHuellaBloqueada;
import com.melyfaciales.domain.Servicio;
import com.melyfaciales.domain.ServicioOpcion;
import com.melyfaciales.dto.request.CrearResenaRequest;
import com.melyfaciales.dto.request.DatosResena;
import com.melyfaciales.dto.request.EditarResenaRequest;
import com.melyfaciales.dto.response.ResenaCreadaResponse;
import com.melyfaciales.dto.response.ResenaResponse;
import com.melyfaciales.infrastructure.MediaStorage;
import com.melyfaciales.repository.ResenaHuellaBloqueadaRepository;
import com.melyfaciales.repository.ResenaRepository;
import com.melyfaciales.repository.ServicioOpcionRepository;
import com.melyfaciales.repository.ServicioRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.text.Normalizer;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.ObjectDeletedException;
import org.hibernate.StaleStateException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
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
    private static final Duration VENTANA_EDICION = Duration.ofMinutes(5);
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final ResenaRepository resenas;
    private final ResenaHuellaBloqueadaRepository huellasBloqueadas;
    private final ServicioRepository servicios;
    private final ServicioOpcionRepository opciones;
    private final MediaStorage media;

    public ResenaService(ResenaRepository resenas, ResenaHuellaBloqueadaRepository huellasBloqueadas,
                         ServicioRepository servicios, ServicioOpcionRepository opciones, MediaStorage media) {
        this.resenas = resenas;
        this.huellasBloqueadas = huellasBloqueadas;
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
    public ResenaCreadaResponse publicar(CrearResenaRequest datos, List<byte[]> fotos,
                                         List<String> nombresArchivo, String ipEnvio) {
        if (datos.honeypot() != null && !datos.honeypot().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solicitud inválida");
        }
        ValidacionBasica basico = validarBasico(datos, fotos, nombresArchivo);

        String ip = normalizarIp(ipEnvio);
        if (ip != null && resenas.countByIpEnvioAndFechaAfter(ip, Instant.now().minus(VENTANA_IP)) >= MAX_RESENAS_POR_IP) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Solo se permite una reseña por persona.");
        }
        if (resenas.existsByEstadoAndHuellaPersona(EstadoResena.PUBLICADA, basico.huella())
                || huellasBloqueadas.existsById(basico.huella())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Solo se permite una reseña por persona.");
        }
        ContenidoValidado contenido = validarSelecciones(basico);

        List<String> urlsGuardadas = new ArrayList<>();
        try {
            guardarFotos(fotos, nombresArchivo, urlsGuardadas);
            Servicio principal = servicioPrincipal(contenido.seleccionados());
            Resena resena = new Resena(
                    principal,
                    contenido.nombre(),
                    contenido.apellido(),
                    datos.valoracion(),
                    contenido.comentario(),
                    EstadoResena.PUBLICADA);
            resena.registrarEnvio(ip, contenido.huella());
            contenido.seleccionados().values().forEach(resena::agregarServicio);
            contenido.elegidas().forEach(resena::agregarOpcion);
            for (int i = 0; i < urlsGuardadas.size(); i++) {
                resena.agregarFoto(new ResenaFoto(urlsGuardadas.get(i), i));
            }
            String tokenEdicion = generarTokenEdicion();
            Instant editableHasta = Instant.now().plus(VENTANA_EDICION);
            resena.configurarEdicion(editableHasta, sha256Hex(tokenEdicion));
            Resena guardada = resenas.save(resena);
            return ResenaCreadaResponse.de(toResponse(guardada), tokenEdicion, editableHasta);
        } catch (RuntimeException e) {
            urlsGuardadas.forEach(this::eliminarArchivoBestEffort);
            throw e;
        }
    }

    @Override
    @Transactional
    public ResenaResponse editar(UUID id, EditarResenaRequest datos, List<byte[]> fotos,
                                 List<String> nombresArchivo) {
        return conConflictoResena(() -> editarBloqueada(id, datos, fotos, nombresArchivo));
    }

    private ResenaResponse editarBloqueada(UUID id, EditarResenaRequest datos, List<byte[]> fotos,
                                           List<String> nombresArchivo) {
        Resena resena = resenas.findByIdBloqueada(id)
                .filter(r -> r.getEstado() == EstadoResena.PUBLICADA)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reseña no encontrada"));
        if (datos.tokenEdicion() == null || datos.tokenEdicion().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El token de edición es obligatorio");
        }
        if (!tokenValido(resena, datos.tokenEdicion())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Token de edición inválido");
        }
        if (!resena.esEditableEn(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El tiempo para editar la reseña ha terminado");
        }

        boolean reemplazarFotos = datos.reemplazarFotos();
        List<byte[]> fotosAplicables = reemplazarFotos ? fotos : List.of();
        List<String> nombresAplicables = reemplazarFotos ? nombresArchivo : List.of();
        ValidacionBasica basico = validarBasico(datos, fotosAplicables, nombresAplicables);
        if (resenas.existsByEstadoAndHuellaPersonaAndIdNot(
                EstadoResena.PUBLICADA, basico.huella(), id)
                || huellasBloqueadas.existsById(basico.huella())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Solo se permite una reseña por persona.");
        }
        ContenidoValidado contenido = validarSelecciones(basico);

        List<String> urlsAnteriores = new ArrayList<>();
        List<String> urlsNuevas = new ArrayList<>();
        try {
            if (reemplazarFotos) {
                urlsAnteriores.addAll(resena.getFotoUrls());
                guardarFotos(fotos, nombresArchivo, urlsNuevas);
            }
            Servicio principal = servicioPrincipal(contenido.seleccionados());
            resena.actualizarContenido(
                    principal,
                    contenido.nombre(),
                    contenido.apellido(),
                    datos.valoracion(),
                    contenido.comentario(),
                    new ArrayList<>(contenido.seleccionados().values()),
                    contenido.elegidas());
            resena.registrarEnvio(resena.getIpEnvio(), contenido.huella());
            if (reemplazarFotos) {
                List<ResenaFoto> fotosNuevas = new ArrayList<>();
                for (int i = 0; i < urlsNuevas.size(); i++) {
                    fotosNuevas.add(new ResenaFoto(urlsNuevas.get(i), i));
                }
                resena.reemplazarFotos(fotosNuevas);
            }
            Resena guardada = resenas.save(resena);
            eliminarArchivosTrasCommit(urlsAnteriores);
            return toResponse(guardada);
        } catch (RuntimeException e) {
            urlsNuevas.forEach(this::eliminarArchivoBestEffort);
            throw e;
        }
    }

    @Override
    @Transactional
    public void eliminar(UUID id) {
        conConflictoResena(() -> {
            eliminarBloqueada(id);
            return null;
        });
    }

    private void eliminarBloqueada(UUID id) {
        Resena resena = resenas.findByIdBloqueada(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reseña no encontrada"));
        String huella = resena.getHuellaPersona();
        if (huella != null && !huella.isBlank() && !huellasBloqueadas.existsById(huella)) {
            huellasBloqueadas.save(new ResenaHuellaBloqueada(huella, Instant.now()));
        }
        eliminarArchivosTrasCommit(new ArrayList<>(resena.getFotoUrls()));
        resenas.delete(resena);
    }

    private <T> T conConflictoResena(Supplier<T> operacion) {
        try {
            return operacion.get();
        } catch (ObjectOptimisticLockingFailureException | ObjectDeletedException
                | StaleStateException | EntityNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Reseña no encontrada");
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Conflicto de concurrencia al modificar la reseña");
        }
    }

    private record ValidacionBasica(
            String nombre,
            String apellido,
            String comentario,
            String huella,
            List<UUID> idsServicios,
            List<UUID> idsOpciones) {
    }

    private record ContenidoValidado(
            String nombre,
            String apellido,
            String comentario,
            String huella,
            Map<UUID, Servicio> seleccionados,
            List<ServicioOpcion> elegidas) {
    }

    private ValidacionBasica validarBasico(DatosResena datos, List<byte[]> fotos,
                                           List<String> nombresArchivo) {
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

        return new ValidacionBasica(nombre, apellido, comentario,
                huellaPersona(nombre, apellido), idsServicios, idsOpciones);
    }

    private ContenidoValidado validarSelecciones(ValidacionBasica basico) {
        Map<UUID, Servicio> seleccionados = new LinkedHashMap<>();
        for (UUID id : basico.idsServicios()) {
            Servicio servicio = servicios.findById(id)
                    .filter(Servicio::isActivo)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no disponible"));
            seleccionados.put(id, servicio);
        }

        List<UUID> idsOpciones = basico.idsOpciones();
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

        return new ContenidoValidado(basico.nombre(), basico.apellido(), basico.comentario(),
                basico.huella(), seleccionados, elegidas);
    }

    private void guardarFotos(List<byte[]> fotos, List<String> nombresArchivo, List<String> destino) {
        for (int i = 0; i < fotos.size(); i++) {
            destino.add(media.guardarFoto(fotos.get(i), nombresArchivo.get(i)));
        }
    }

    private Servicio servicioPrincipal(Map<UUID, Servicio> seleccionados) {
        return seleccionados.values().stream()
                .min(Comparator.comparing(Servicio::getNombre))
                .orElseThrow();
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

    private String generarTokenEdicion() {
        byte[] bytes = new byte[32];
        ALEATORIO.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private boolean tokenValido(Resena resena, String token) {
        String hashGuardado = resena.getTokenEdicionHash();
        if (hashGuardado == null || token.isBlank()) {
            return false;
        }
        String candidato = sha256Hex(token.trim());
        return MessageDigest.isEqual(
                hashGuardado.getBytes(StandardCharsets.UTF_8),
                candidato.getBytes(StandardCharsets.UTF_8));
    }

    private String huellaPersona(String nombre, String apellido) {
        return sha256Hex(normalizarClave(nombre) + "|" + normalizarClave(apellido));
    }

    private String sha256Hex(String valor) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(valor.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("No se pudo calcular el hash de la reseña", e);
        }
    }

    private String normalizarClave(String valor) {
        String sinAcentos = Normalizer.normalize(normalizarTexto(valor), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        return sinAcentos.toLowerCase(Locale.ROOT);
    }

    private void eliminarArchivosTrasCommit(List<String> urls) {
        if (urls.isEmpty()) {
            return;
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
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

    private void eliminarArchivoBestEffort(String ruta) {
        try {
            media.eliminar(ruta);
        } catch (RuntimeException ignored) {
            // best-effort: no bloquear la respuesta por una limpieza fallida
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
}
