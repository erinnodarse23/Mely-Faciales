package com.melyfaciales.service;

import com.melyfaciales.domain.Publicacion;
import com.melyfaciales.domain.Servicio;
import com.melyfaciales.domain.ServicioOpcion;
import com.melyfaciales.domain.SobreMi;
import com.melyfaciales.dto.request.OpcionRequest;
import com.melyfaciales.dto.request.ServicioRequest;
import com.melyfaciales.dto.request.SobreMiRequest;
import com.melyfaciales.dto.response.OpcionResponse;
import com.melyfaciales.dto.response.PublicacionResponse;
import com.melyfaciales.dto.response.ServicioDetalleResponse;
import com.melyfaciales.dto.response.ServicioResumenResponse;
import com.melyfaciales.dto.response.SobreMiResponse;
import com.melyfaciales.infrastructure.MediaStorage;
import com.melyfaciales.repository.PublicacionRepository;
import com.melyfaciales.repository.ServicioRepository;
import com.melyfaciales.repository.SobreMiRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ServicioService implements GestionServicios {

    private static final Logger log = LoggerFactory.getLogger(ServicioService.class);

    private final ServicioRepository servicios;
    private final SobreMiRepository sobreMi;
    private final PublicacionRepository publicaciones;
    private final MediaStorage media;

    public ServicioService(ServicioRepository servicios,
            SobreMiRepository sobreMi,
            PublicacionRepository publicaciones,
            MediaStorage media) {
        this.servicios = servicios;
        this.sobreMi = sobreMi;
        this.publicaciones = publicaciones;
        this.media = media;
    }

    @Override
    @Transactional(readOnly = true)
    public SobreMiResponse listarSobreMi() {
        return sobreMi.findFirstByOrderByIdAsc()
                .map(this::toSobreMiResponse)
                .orElse(null);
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
                                                  byte[] video, String nombreVideo) {
        String imagenUrl = guardarFotoSiPresente(imagen, nombreImagen);
        String videoUrl = guardarVideoSiPresente(video, nombreVideo);
        try {
            Servicio servicio = new Servicio(
                    datos.nombre().trim(),
                    normalizarOpcional(datos.descripcion()),
                    normalizarOpcional(datos.incluye()),
                    imagenUrl,
                    videoUrl,
                    datos.precio(),
                    datos.orden() == null ? 0 : datos.orden(),
                    datos.activo() == null || datos.activo());
            servicio.reemplazarOpciones(crearOpciones(datos.opciones()));
            Servicio guardado = servicios.save(servicio);
            return toDetalle(guardado, false);
        } catch (RuntimeException e) {
            eliminarMediaNuevaSiFalla(imagenUrl);
            eliminarMediaNuevaSiFalla(videoUrl);
            throw e;
        }
    }

    @Override
    @Transactional
    public ServicioDetalleResponse actualizarServicio(UUID id, ServicioRequest datos, byte[] imagen, String nombreImagen,
                                                       byte[] video, String nombreVideo) {
        Servicio servicio = servicios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado"));
        String imagenAnterior = servicio.getImagenUrl();
        String videoAnterior = servicio.getVideoUrl();
        String nuevaImagen = guardarFotoSiPresente(imagen, nombreImagen);
        String nuevoVideo = guardarVideoSiPresente(video, nombreVideo);
        try {
            servicio.actualizar(
                    datos.nombre().trim(),
                    normalizarOpcional(datos.descripcion()),
                    normalizarOpcional(datos.incluye()),
                    nuevaImagen != null ? nuevaImagen : imagenAnterior,
                    nuevoVideo != null ? nuevoVideo : videoAnterior,
                    datos.precio(),
                    datos.orden() == null ? servicio.getOrden() : datos.orden(),
                    datos.activo() == null ? servicio.isActivo() : datos.activo());
            if (datos.opciones() != null) {
                servicio.reemplazarOpciones(crearOpciones(datos.opciones()));
            }
            Servicio guardado = servicios.save(servicio);
            if (nuevaImagen != null) {
                eliminarMediaTrasCommit(imagenAnterior);
            }
            if (nuevoVideo != null) {
                eliminarMediaTrasCommit(videoAnterior);
            }
            return toDetalle(guardado, false);
        } catch (RuntimeException e) {
            eliminarMediaNuevaSiFalla(nuevaImagen);
            eliminarMediaNuevaSiFalla(nuevoVideo);
            throw e;
        }
    }

    @Override
    @Transactional
    public void desactivarServicio(UUID id) {
        Servicio servicio = servicios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado"));
        servicio.desactivar();
        servicios.save(servicio);
    }

    @Override
    @Transactional(readOnly = true)
    public SobreMiResponse obtenerSobreMiAdmin() {
        return sobreMi.findFirstByOrderByIdAsc()
                .map(this::toSobreMiResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contenido Sobre mí no encontrado"));
    }

    @Override
    @Transactional
    public SobreMiResponse guardarSobreMi(SobreMiRequest datos, byte[] foto, String nombreFoto) {
        SobreMi actual = sobreMi.findFirstByOrderByIdAsc().orElse(null);
        String fotoAnterior = actual == null ? null : actual.getFotoUrl();
        String nuevaFoto = guardarFotoSiPresente(foto, nombreFoto);
        String fotoFinal = nuevaFoto != null ? nuevaFoto : fotoAnterior;
        try {
            SobreMi guardado;
            if (actual == null) {
                guardado = sobreMi.save(new SobreMi(datos.direccion().trim(), datos.frase().trim(), fotoFinal));
            } else {
                actual.actualizar(datos.direccion().trim(), datos.frase().trim(), fotoFinal);
                guardado = sobreMi.save(actual);
            }
            if (nuevaFoto != null) {
                eliminarMediaTrasCommit(fotoAnterior);
            }
            return toSobreMiResponse(guardado);
        } catch (RuntimeException e) {
            eliminarMediaNuevaSiFalla(nuevaFoto);
            throw e;
        }
    }

    private List<ServicioOpcion> crearOpciones(List<OpcionRequest> datos) {
        if (datos == null) {
            return new ArrayList<>();
        }
        List<ServicioOpcion> opciones = new ArrayList<>();
        for (OpcionRequest opcion : datos) {
            opciones.add(new ServicioOpcion(
                    opcion.nombre().trim(),
                    normalizarOpcional(opcion.descripcion()),
                    normalizarOpcional(opcion.incluye()),
                    opcion.orden() == null ? 0 : opcion.orden(),
                    opcion.activo() == null || opcion.activo()));
        }
        return opciones;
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
                publicacionesDto);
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
                toOpciones(s, soloActivas));
    }

    private SobreMiResponse toSobreMiResponse(SobreMi s) {
        return new SobreMiResponse(s.getDireccion(), s.getFrase(), s.getFotoUrl());
    }
}
