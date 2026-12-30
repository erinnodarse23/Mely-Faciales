package com.melyfaciales.service;

import com.melyfaciales.domain.OpcionFoto;
import com.melyfaciales.domain.Publicacion;
import com.melyfaciales.domain.Resena;
import com.melyfaciales.domain.ResenaHuellaBloqueada;
import com.melyfaciales.domain.Servicio;
import com.melyfaciales.domain.ServicioFoto;
import com.melyfaciales.domain.ServicioOpcion;
import com.melyfaciales.dto.request.OpcionRequest;
import com.melyfaciales.dto.request.ServicioRequest;
import com.melyfaciales.dto.response.OpcionResponse;
import com.melyfaciales.dto.response.PublicacionResponse;
import com.melyfaciales.dto.response.ServicioDetalleResponse;
import com.melyfaciales.dto.response.ServicioResumenResponse;
import com.melyfaciales.infrastructure.MediaStorage;
import com.melyfaciales.repository.PublicacionRepository;
import com.melyfaciales.repository.ResenaHuellaBloqueadaRepository;
import com.melyfaciales.repository.ResenaRepository;
import com.melyfaciales.repository.ServicioRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.ObjectDeletedException;
import org.hibernate.StaleStateException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ServicioService implements GestionServicios {

    private static final Logger log = LoggerFactory.getLogger(ServicioService.class);
    private static final int MAX_FOTOS_SERVICIO = 10;
    private static final int MAX_FOTOS_OPCION = 3;
    private static final int MAX_VIDEO = 20 * 1024 * 1024;

    private final ServicioRepository servicios;
    private final PublicacionRepository publicaciones;
    private final ResenaRepository resenas;
    private final ResenaHuellaBloqueadaRepository huellasBloqueadas;
    private final MediaStorage media;

    public ServicioService(ServicioRepository servicios,
            PublicacionRepository publicaciones,
            ResenaRepository resenas,
            ResenaHuellaBloqueadaRepository huellasBloqueadas,
            MediaStorage media) {
        this.servicios = servicios;
        this.publicaciones = publicaciones;
        this.resenas = resenas;
        this.huellasBloqueadas = huellasBloqueadas;
        this.media = media;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServicioResumenResponse> listarActivos() {
        return servicios.findByActivoTrueOrderByOrdenAsc().stream()
                .map(s -> toServicioResumen(s, true))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ServicioDetalleResponse obtenerDetalle(UUID id) {
        Servicio servicio = servicios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado"));
        if (!servicio.isActivo()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado");
        }
        return toDetalle(servicio, true);
    }

    @Override
    @Transactional(readOnly = true)
    public ServicioDetalleResponse obtenerDetalleAdmin(UUID id) {
        Servicio servicio = servicios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado"));
        return toDetalle(servicio, false);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServicioResumenResponse> listarServiciosAdmin() {
        return servicios.findAll().stream()
                .sorted(Comparator.comparingInt(Servicio::getOrden)
                        .thenComparing(Servicio::getNombre, String.CASE_INSENSITIVE_ORDER))
                .map(s -> toServicioResumen(s, false))
                .toList();
    }

    @Override
    @Transactional
    public ServicioDetalleResponse crearServicio(ServicioRequest datos, byte[] imagen, String nombreImagen,
                                                 byte[] video, String nombreVideo,
                                                 List<byte[]> fotos, List<String> nombresFotos,
                                                 List<OpcionMedia> opcionesMedia) {
        boolean conOpciones = hayOpcionActiva(datos.opciones());
        List<OpcionMedia> mediaOpciones = conOpciones
                ? validarOpcionesMedia(datos.opciones(), opcionesMedia)
                : List.of();
        List<FotoNueva> fotosNuevas = conOpciones
                ? List.of()
                : fotosNuevas(imagen, nombreImagen, fotos, nombresFotos);
        byte[] videoNuevo = conOpciones ? null : video;
        validarMediosNuevos(fotosNuevas, videoNuevo);
        validarTamanoVideo(videoNuevo);
        List<String> guardadas = new ArrayList<>();
        try {
            List<String> urlsFotos = new ArrayList<>();
            for (FotoNueva foto : fotosNuevas) {
                String url = media.guardarFoto(foto.contenido(), foto.nombre());
                urlsFotos.add(url);
                guardadas.add(url);
            }
            String videoUrl = guardarVideoSiPresente(videoNuevo, nombreVideo, guardadas);
            Servicio servicio = new Servicio(
                    datos.nombre().trim(),
                    normalizarOpcional(datos.descripcion()),
                    normalizarOpcional(datos.incluye()),
                    urlsFotos.isEmpty() ? null : urlsFotos.get(0),
                    videoUrl,
                    datos.precio(),
                    datos.orden() == null ? 0 : datos.orden(),
                    datos.activo() == null || datos.activo());
            agregarFotos(servicio, urlsFotos);
            servicio.reemplazarOpciones(crearOpciones(datos.opciones(), mediaOpciones, guardadas));
            Servicio guardado = servicios.save(servicio);
            return toDetalle(guardado, false);
        } catch (RuntimeException e) {
            guardadas.forEach(this::eliminarMediaNuevaSiFalla);
            throw e;
        }
    }

    @Override
    @Transactional
    public ServicioDetalleResponse actualizarServicio(UUID id, ServicioRequest datos, byte[] imagen, String nombreImagen,
                                                       byte[] video, String nombreVideo,
                                                       List<byte[]> fotos, List<String> nombresFotos,
                                                       List<OpcionMedia> opcionesMedia, boolean reemplazar) {
        return conConflictoServicio(() -> actualizarServicioBloqueada(
                id, datos, imagen, nombreImagen, video, nombreVideo, fotos, nombresFotos, opcionesMedia, reemplazar));
    }

    private ServicioDetalleResponse actualizarServicioBloqueada(UUID id, ServicioRequest datos, byte[] imagen,
                                                                 String nombreImagen, byte[] video, String nombreVideo,
                                                                 List<byte[]> fotos, List<String> nombresFotos,
                                                                 List<OpcionMedia> opcionesMedia, boolean reemplazar) {
        Servicio servicio = servicios.findByIdBloqueada(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado"));
        boolean conOpciones = datos.opciones() != null
                ? hayOpcionActiva(datos.opciones())
                : conOpcionesActivas(servicio);
        List<OpcionMedia> mediaOpciones = conOpciones && datos.opciones() != null
                ? validarOpcionesMedia(datos.opciones(), opcionesMedia)
                : List.of();
        List<FotoNueva> fotosNuevas = conOpciones
                ? List.of()
                : fotosNuevas(imagen, nombreImagen, fotos, nombresFotos);
        byte[] videoNuevo = conOpciones ? null : video;
        validarMediosNuevos(fotosNuevas, videoNuevo);
        validarTamanoVideo(videoNuevo);
        boolean reemplazaFotos = !fotosNuevas.isEmpty();
        boolean reemplazaVideo = videoNuevo != null && videoNuevo.length > 0;
        List<String> fotosAnteriores = servicio.getFotoUrls();
        String videoAnterior = servicio.getVideoUrl();
        List<String> urlsNuevas = new ArrayList<>();
        List<String> urlsObsoletas = new ArrayList<>();
        try {
            String imagenFinal = servicio.getImagenUrl();
            String videoFinal = videoAnterior;
            if (conOpciones) {
                servicio.limpiarFotos();
                imagenFinal = null;
                videoFinal = null;
                urlsObsoletas.addAll(fotosAnteriores);
                if (servicio.getImagenUrl() != null) {
                    urlsObsoletas.add(servicio.getImagenUrl());
                }
                if (videoAnterior != null) {
                    urlsObsoletas.add(videoAnterior);
                }
            } else if (reemplazaFotos || reemplazaVideo || reemplazar) {
                List<String> urlsFotosNuevas = new ArrayList<>();
                for (FotoNueva foto : fotosNuevas) {
                    String url = media.guardarFoto(foto.contenido(), foto.nombre());
                    urlsFotosNuevas.add(url);
                    urlsNuevas.add(url);
                }
                String nuevoVideo = guardarVideoSiPresente(videoNuevo, nombreVideo, urlsNuevas);
                servicio.limpiarFotos();
                agregarFotos(servicio, urlsFotosNuevas);
                imagenFinal = urlsFotosNuevas.isEmpty() ? null : urlsFotosNuevas.get(0);
                videoFinal = nuevoVideo;
                urlsObsoletas.addAll(fotosAnteriores);
                if (servicio.getImagenUrl() != null) {
                    urlsObsoletas.add(servicio.getImagenUrl());
                }
                if (videoAnterior != null) {
                    urlsObsoletas.add(videoAnterior);
                }
            }
            servicio.actualizar(
                    datos.nombre().trim(),
                    normalizarOpcional(datos.descripcion()),
                    normalizarOpcional(datos.incluye()),
                    imagenFinal,
                    videoFinal,
                    datos.precio(),
                    datos.orden() == null ? servicio.getOrden() : datos.orden(),
                    datos.activo() == null ? servicio.isActivo() : datos.activo());
            if (datos.opciones() != null) {
                sincronizarOpciones(servicio, datos.opciones(), mediaOpciones, urlsNuevas, urlsObsoletas);
            }
            Servicio guardado = servicios.save(servicio);
            urlsObsoletas.stream().distinct().forEach(this::eliminarMediaTrasCommit);
            return toDetalle(guardado, false);
        } catch (RuntimeException e) {
            urlsNuevas.forEach(this::eliminarMediaNuevaSiFalla);
            throw e;
        }
    }

    @Override
    @Transactional
    public void eliminarServicio(UUID id) {
        conConflictoServicio(() -> {
            eliminarServicioBloqueada(id);
            return null;
        });
    }

    private void eliminarServicioBloqueada(UUID id) {
        Servicio servicio = servicios.findByIdBloqueada(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado"));
        List<String> rutas = new ArrayList<>();
        for (Resena resena : resenas.findByServicioIdIncluyendoRelaciones(id)) {
            String huella = resena.getHuellaPersona();
            if (huella != null && !huella.isBlank() && !huellasBloqueadas.existsById(huella)) {
                huellasBloqueadas.save(new ResenaHuellaBloqueada(huella, Instant.now()));
            }
            rutas.addAll(resena.getFotoUrls());
            resenas.delete(resena);
        }
        rutas.add(servicio.getImagenUrl());
        rutas.add(servicio.getVideoUrl());
        rutas.addAll(servicio.getFotoUrls());
        for (ServicioOpcion opcion : servicio.getOpciones()) {
            rutas.add(opcion.getVideoUrl());
            rutas.addAll(opcion.getFotoUrls());
        }
        publicaciones.findByServicioIdOrderByIdAsc(id).forEach(publicacion -> rutas.add(publicacion.getUrl()));
        servicios.delete(servicio);
        rutas.stream().distinct().forEach(this::eliminarMediaTrasCommit);
    }

    private <T> T conConflictoServicio(Supplier<T> operacion) {
        try {
            return operacion.get();
        } catch (ObjectOptimisticLockingFailureException | ObjectDeletedException
                | StaleStateException | EntityNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado");
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Conflicto de concurrencia al modificar el servicio");
        }
    }

    private record FotoNueva(byte[] contenido, String nombre) {
    }

    private record MediaGuardadaOpcion(String videoUrl, List<String> fotoUrls) {
    }

    private List<FotoNueva> fotosNuevas(byte[] imagen, String nombreImagen,
                                       List<byte[]> fotos, List<String> nombresFotos) {
        List<FotoNueva> resultado = new ArrayList<>();
        if (fotos != null && !fotos.isEmpty()) {
            for (int i = 0; i < fotos.size(); i++) {
                byte[] contenido = fotos.get(i);
                if (contenido == null || contenido.length == 0) {
                    continue;
                }
                resultado.add(new FotoNueva(contenido, nombreFoto(nombresFotos, i)));
            }
        } else if (imagen != null && imagen.length > 0) {
            resultado.add(new FotoNueva(imagen, nombreImagen));
        }
        if (resultado.size() > MAX_FOTOS_SERVICIO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Máximo 10 fotos por servicio");
        }
        return resultado;
    }

    private void validarMediosNuevos(List<FotoNueva> fotos, byte[] video) {
        if (!fotos.isEmpty() && video != null && video.length > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El servicio puede tener video o fotos, no ambos");
        }
    }

    private void validarTamanoVideo(byte[] video) {
        if (video != null && video.length > MAX_VIDEO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El video supera el tamaño máximo de 20 MB");
        }
    }

    private boolean hayOpcionActiva(List<OpcionRequest> opciones) {
        return opciones != null && opciones.stream()
                .anyMatch(o -> o != null && (o.activo() == null || o.activo()));
    }

    private boolean conOpcionesActivas(Servicio servicio) {
        return servicio.getOpciones().stream().anyMatch(ServicioOpcion::isActivo);
    }

    private List<OpcionMedia> validarOpcionesMedia(List<OpcionRequest> opciones, List<OpcionMedia> media) {
        List<OpcionMedia> resultado = media == null ? List.of() : media;
        if (resultado.size() > opciones.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Las opciones no coinciden con los archivos enviados");
        }
        for (OpcionMedia opcion : resultado) {
            if (opcion == null) {
                continue;
            }
            long fotos = archivosFotos(opcion).stream()
                    .filter(a -> a.contenido() != null && a.contenido().length > 0)
                    .count();
            if (fotos > MAX_FOTOS_OPCION) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Máximo 3 fotos por opción");
            }
            boolean hayVideo = opcion.video() != null
                    && opcion.video().contenido() != null && opcion.video().contenido().length > 0;
            if (fotos > 0 && hayVideo) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "La opción puede tener video o fotos, no ambos");
            }
            if (hayVideo) {
                validarTamanoVideo(opcion.video().contenido());
            }
        }
        return resultado;
    }

    private List<OpcionMedia.Archivo> archivosFotos(OpcionMedia media) {
        return media.fotos() == null ? List.of() : media.fotos();
    }

    private String nombreFoto(List<String> nombresFotos, int indice) {
        if (nombresFotos != null && indice < nombresFotos.size()) {
            String nombre = nombresFotos.get(indice);
            if (nombre != null && !nombre.isBlank()) {
                return nombre;
            }
        }
        return "foto-" + (indice + 1) + ".jpg";
    }

    private void agregarFotos(Servicio servicio, List<String> urls) {
        for (int i = 0; i < urls.size(); i++) {
            servicio.agregarFoto(new ServicioFoto(urls.get(i), i));
        }
    }

    private List<ServicioOpcion> crearOpciones(List<OpcionRequest> datos, List<OpcionMedia> media,
                                               List<String> guardadas) {
        if (datos == null) {
            return new ArrayList<>();
        }
        List<ServicioOpcion> opciones = new ArrayList<>();
        for (int i = 0; i < datos.size(); i++) {
            OpcionRequest opcion = datos.get(i);
            if (opcion == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La opción es inválida");
            }
            OpcionMedia archivos = i < media.size() ? media.get(i) : OpcionMedia.vacia();
            MediaGuardadaOpcion guardada = guardarMediaOpcion(archivos, guardadas);
            ServicioOpcion entidad = new ServicioOpcion(
                    opcion.nombre().trim(),
                    normalizarOpcional(opcion.descripcion()),
                    normalizarOpcional(opcion.incluye()),
                    guardada.videoUrl(),
                    opcion.orden() == null ? 0 : opcion.orden(),
                    opcion.activo() == null || opcion.activo());
            entidad.actualizarMedia(guardada.videoUrl(), guardada.fotoUrls());
            opciones.add(entidad);
        }
        return opciones;
    }

    private void sincronizarOpciones(Servicio servicio, List<OpcionRequest> datos, List<OpcionMedia> media,
                                     List<String> urlsNuevas, List<String> urlsObsoletas) {
        Map<UUID, ServicioOpcion> actuales = new HashMap<>();
        for (ServicioOpcion opcion : servicio.getOpciones()) {
            if (opcion.getId() != null) {
                actuales.put(opcion.getId(), opcion);
            }
        }
        Set<UUID> enviadas = new HashSet<>();
        for (int i = 0; i < datos.size(); i++) {
            OpcionRequest opcion = datos.get(i);
            if (opcion == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La opción es inválida");
            }
            String nombre = opcion.nombre().trim();
            String descripcion = normalizarOpcional(opcion.descripcion());
            String incluye = normalizarOpcional(opcion.incluye());
            int orden = opcion.orden() == null ? 0 : opcion.orden();
            boolean activo = opcion.activo() == null || opcion.activo();
            OpcionMedia archivos = i < media.size() ? media.get(i) : OpcionMedia.vacia();
            if (opcion.id() != null) {
                ServicioOpcion actual = actuales.get(opcion.id());
                if (actual == null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La opción no pertenece al servicio");
                }
                actual.actualizar(nombre, descripcion, incluye, orden, activo);
                actualizarMediaOpcion(actual, archivos, urlsNuevas, urlsObsoletas);
                enviadas.add(opcion.id());
            } else {
                MediaGuardadaOpcion guardada = guardarMediaOpcion(archivos, urlsNuevas);
                ServicioOpcion nueva = new ServicioOpcion(
                        nombre, descripcion, incluye, guardada.videoUrl(), orden, activo);
                nueva.actualizarMedia(guardada.videoUrl(), guardada.fotoUrls());
                servicio.agregarOpcion(nueva);
            }
        }
        actuales.forEach((id, opcion) -> {
            if (!enviadas.contains(id)) {
                opcion.actualizar(opcion.getNombre(), opcion.getDescripcion(), opcion.getIncluye(),
                        opcion.getOrden(), false);
            }
        });
    }

    private void actualizarMediaOpcion(ServicioOpcion actual, OpcionMedia archivos,
                                       List<String> urlsNuevas, List<String> urlsObsoletas) {
        boolean hayFotos = archivosFotos(archivos).stream()
                .anyMatch(a -> a != null && a.contenido() != null && a.contenido().length > 0);
        boolean hayVideo = archivos.video() != null
                && archivos.video().contenido() != null && archivos.video().contenido().length > 0;
        if (!archivos.reemplazar() && !hayFotos && !hayVideo) {
            return;
        }
        List<String> fotosAnteriores = actual.getFotoUrls();
        String videoAnterior = actual.getVideoUrl();
        MediaGuardadaOpcion guardada = guardarMediaOpcion(archivos, urlsNuevas);
        actual.actualizarMedia(guardada.videoUrl(), guardada.fotoUrls());
        urlsObsoletas.addAll(fotosAnteriores);
        if (videoAnterior != null) {
            urlsObsoletas.add(videoAnterior);
        }
    }

    private MediaGuardadaOpcion guardarMediaOpcion(OpcionMedia archivos, List<String> guardadas) {
        if (archivos == null) {
            return new MediaGuardadaOpcion(null, List.of());
        }
        List<String> fotos = new ArrayList<>();
        for (OpcionMedia.Archivo foto : archivosFotos(archivos)) {
            if (foto == null || foto.contenido() == null || foto.contenido().length == 0) {
                continue;
            }
            String url = media.guardarFoto(foto.contenido(), foto.nombre());
            fotos.add(url);
            guardadas.add(url);
        }
        String videoUrl = guardarVideoSiPresente(
                archivos.video() == null ? null : archivos.video().contenido(),
                archivos.video() == null ? null : archivos.video().nombre(),
                guardadas);
        return new MediaGuardadaOpcion(videoUrl, fotos);
    }

    private String guardarVideoSiPresente(byte[] archivo, String nombre, List<String> guardadas) {
        if (archivo == null || archivo.length == 0) {
            return null;
        }
        String url = media.guardarVideo(archivo, nombre);
        guardadas.add(url);
        return url;
    }

    private void eliminarMediaNuevaSiFalla(String rutaNueva) {
        if (rutaNueva == null || rutaNueva.isBlank()) {
            return;
        }
        try {
            media.eliminar(rutaNueva);
        } catch (RuntimeException ex) {
            log.warn("No se pudo limpiar media nueva {}: {}", rutaNueva, ex.getMessage());
        }
    }

    private void eliminarMediaTrasCommit(String ruta) {
        if (ruta == null || ruta.isBlank()) {
            return;
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    try {
                        media.eliminar(ruta);
                    } catch (RuntimeException e) {
                        log.warn("No se pudo eliminar media anterior {}: {}", ruta, e.getMessage());
                    }
                }
            });
        } else {
            try {
                media.eliminar(ruta);
            } catch (RuntimeException e) {
                log.warn("No se pudo eliminar media anterior {}: {}", ruta, e.getMessage());
            }
        }
    }

    private String normalizarOpcional(String valor) {
        return valor == null ? null : valor.trim();
    }

    private ServicioDetalleResponse toDetalle(Servicio servicio, boolean soloActivas) {
        List<Publicacion> pubs = publicaciones.findByServicioIdOrderByIdAsc(servicio.getId());
        List<PublicacionResponse> publicacionesDto = pubs.stream()
                .map(p -> new PublicacionResponse(p.getId(), p.getTipo(), p.getUrl(), p.getDescripcion()))
                .toList();
        boolean conOpciones = conOpcionesActivas(servicio);
        return new ServicioDetalleResponse(
                servicio.getId(),
                servicio.getNombre(),
                servicio.getDescripcion(),
                servicio.getIncluye(),
                servicio.getPrecio(),
                conOpciones ? null : servicio.getImagenUrl(),
                conOpciones ? null : servicio.getVideoUrl(),
                servicio.getOrden(),
                servicio.isActivo(),
                toOpciones(servicio, soloActivas),
                publicacionesDto,
                conOpciones ? List.of() : servicio.getFotoUrls());
    }

    private List<OpcionResponse> toOpciones(Servicio servicio, boolean soloActivas) {
        return servicio.getOpciones().stream()
                .filter(o -> !soloActivas || o.isActivo())
                .sorted(Comparator.comparingInt(ServicioOpcion::getOrden))
                .map(o -> new OpcionResponse(o.getId(), o.getNombre(), o.getDescripcion(), o.getIncluye(),
                        o.getOrden(), o.isActivo(), o.getVideoUrl(), o.getFotoUrls()))
                .toList();
    }

    private ServicioResumenResponse toServicioResumen(Servicio s, boolean soloActivas) {
        boolean conOpciones = conOpcionesActivas(s);
        return new ServicioResumenResponse(
                s.getId(),
                s.getNombre(),
                s.getDescripcion(),
                s.getIncluye(),
                s.getPrecio(),
                conOpciones ? null : s.getImagenUrl(),
                conOpciones ? null : s.getVideoUrl(),
                s.getOrden(),
                s.isActivo(),
                toOpciones(s, soloActivas),
                conOpciones ? List.of() : s.getFotoUrls());
    }

}
