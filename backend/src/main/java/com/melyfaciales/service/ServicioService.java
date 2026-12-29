package com.melyfaciales.service;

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
                                                  List<byte[]> fotos, List<String> nombresFotos) {
        List<FotoNueva> fotosNuevas = fotosNuevas(imagen, nombreImagen, fotos, nombresFotos);
        validarMediosNuevos(fotosNuevas, video);
        List<String> urlsFotos = new ArrayList<>();
        String videoUrl = null;
        try {
            for (FotoNueva foto : fotosNuevas) {
                urlsFotos.add(media.guardarFoto(foto.contenido(), foto.nombre()));
            }
            videoUrl = guardarVideoSiPresente(video, nombreVideo);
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
            servicio.reemplazarOpciones(crearOpciones(datos.opciones()));
            Servicio guardado = servicios.save(servicio);
            return toDetalle(guardado, false);
        } catch (RuntimeException e) {
            urlsFotos.forEach(this::eliminarMediaNuevaSiFalla);
            eliminarMediaNuevaSiFalla(videoUrl);
            throw e;
        }
    }

    @Override
    @Transactional
    public ServicioDetalleResponse actualizarServicio(UUID id, ServicioRequest datos, byte[] imagen, String nombreImagen,
                                                       byte[] video, String nombreVideo,
                                                       List<byte[]> fotos, List<String> nombresFotos) {
        return conConflictoServicio(() -> actualizarServicioBloqueada(
                id, datos, imagen, nombreImagen, video, nombreVideo, fotos, nombresFotos));
    }

    private ServicioDetalleResponse actualizarServicioBloqueada(UUID id, ServicioRequest datos, byte[] imagen,
                                                                 String nombreImagen, byte[] video, String nombreVideo,
                                                                 List<byte[]> fotos, List<String> nombresFotos) {
        Servicio servicio = servicios.findByIdBloqueada(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado"));
        List<FotoNueva> fotosNuevas = fotosNuevas(imagen, nombreImagen, fotos, nombresFotos);
        validarMediosNuevos(fotosNuevas, video);
        boolean reemplazaFotos = !fotosNuevas.isEmpty();
        boolean reemplazaVideo = video != null && video.length > 0;
        List<String> fotosAnteriores = servicio.getFotoUrls();
        String videoAnterior = servicio.getVideoUrl();
        List<String> urlsFotosNuevas = new ArrayList<>();
        String nuevoVideo = null;
        try {
            for (FotoNueva foto : fotosNuevas) {
                urlsFotosNuevas.add(media.guardarFoto(foto.contenido(), foto.nombre()));
            }
            if (reemplazaVideo) {
                nuevoVideo = media.guardarVideo(video, nombreVideo);
            }
            String imagenFinal = servicio.getImagenUrl();
            String videoFinal = videoAnterior;
            if (reemplazaFotos) {
                servicio.limpiarFotos();
                agregarFotos(servicio, urlsFotosNuevas);
                imagenFinal = urlsFotosNuevas.get(0);
                videoFinal = null;
            } else if (reemplazaVideo) {
                servicio.limpiarFotos();
                imagenFinal = null;
                videoFinal = nuevoVideo;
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
                sincronizarOpciones(servicio, datos.opciones());
            }
            Servicio guardado = servicios.save(servicio);
            if (reemplazaFotos || reemplazaVideo) {
                fotosAnteriores.forEach(this::eliminarMediaTrasCommit);
                if (videoAnterior != null) {
                    eliminarMediaTrasCommit(videoAnterior);
                }
            }
            return toDetalle(guardado, false);
        } catch (RuntimeException e) {
            urlsFotosNuevas.forEach(this::eliminarMediaNuevaSiFalla);
            eliminarMediaNuevaSiFalla(nuevoVideo);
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

    private List<ServicioOpcion> crearOpciones(List<OpcionRequest> datos) {
        if (datos == null) {
            return new ArrayList<>();
        }
        List<ServicioOpcion> opciones = new ArrayList<>();
        for (OpcionRequest opcion : datos) {
            if (opcion == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La opción es inválida");
            }
            opciones.add(new ServicioOpcion(
                    opcion.nombre().trim(),
                    normalizarOpcional(opcion.descripcion()),
                    normalizarOpcional(opcion.incluye()),
                    opcion.orden() == null ? 0 : opcion.orden(),
                    opcion.activo() == null || opcion.activo()));
        }
        return opciones;
    }

    private void sincronizarOpciones(Servicio servicio, List<OpcionRequest> datos) {
        Map<UUID, ServicioOpcion> actuales = new HashMap<>();
        for (ServicioOpcion opcion : servicio.getOpciones()) {
            if (opcion.getId() != null) {
                actuales.put(opcion.getId(), opcion);
            }
        }
        Set<UUID> enviadas = new HashSet<>();
        for (OpcionRequest opcion : datos) {
            if (opcion == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La opción es inválida");
            }
            String nombre = opcion.nombre().trim();
            String descripcion = normalizarOpcional(opcion.descripcion());
            String incluye = normalizarOpcional(opcion.incluye());
            int orden = opcion.orden() == null ? 0 : opcion.orden();
            boolean activo = opcion.activo() == null || opcion.activo();
            if (opcion.id() != null) {
                ServicioOpcion actual = actuales.get(opcion.id());
                if (actual == null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La opción no pertenece al servicio");
                }
                actual.actualizar(nombre, descripcion, incluye, orden, activo);
                enviadas.add(opcion.id());
            } else {
                servicio.agregarOpcion(new ServicioOpcion(nombre, descripcion, incluye, orden, activo));
            }
        }
        actuales.forEach((id, opcion) -> {
            if (!enviadas.contains(id)) {
                opcion.actualizar(opcion.getNombre(), opcion.getDescripcion(), opcion.getIncluye(),
                        opcion.getOrden(), false);
            }
        });
    }

    private String guardarFotoSiPresente(byte[] archivo, String nombre) {
        if (archivo == null || archivo.length == 0) {
            return null;
        }
        return media.guardarFoto(archivo, nombre);
    }

    private String guardarVideoSiPresente(byte[] archivo, String nombre) {
        if (archivo == null || archivo.length == 0) {
            return null;
        }
        return media.guardarVideo(archivo, nombre);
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
        return new ServicioDetalleResponse(
                servicio.getId(),
                servicio.getNombre(),
                servicio.getDescripcion(),
                servicio.getIncluye(),
                servicio.getPrecio(),
                servicio.getImagenUrl(),
                servicio.getVideoUrl(),
                servicio.getOrden(),
                servicio.isActivo(),
                toOpciones(servicio, soloActivas),
                publicacionesDto,
                servicio.getFotoUrls());
    }

    private List<OpcionResponse> toOpciones(Servicio servicio, boolean soloActivas) {
        return servicio.getOpciones().stream()
                .filter(o -> !soloActivas || o.isActivo())
                .sorted(Comparator.comparingInt(ServicioOpcion::getOrden))
                .map(o -> new OpcionResponse(o.getId(), o.getNombre(), o.getDescripcion(), o.getIncluye(),
                        o.getOrden(), o.isActivo()))
                .toList();
    }

    private ServicioResumenResponse toServicioResumen(Servicio s, boolean soloActivas) {
        return new ServicioResumenResponse(
                s.getId(),
                s.getNombre(),
                s.getDescripcion(),
                s.getIncluye(),
                s.getPrecio(),
                s.getImagenUrl(),
                s.getVideoUrl(),
                s.getOrden(),
                s.isActivo(),
                toOpciones(s, soloActivas),
                s.getFotoUrls());
    }

}
