package com.melyfaciales.service;

import com.melyfaciales.domain.MicroServicio;
import com.melyfaciales.domain.Publicacion;
import com.melyfaciales.domain.Servicio;
import com.melyfaciales.domain.SobreMi;
import com.melyfaciales.domain.TipoPublicacion;
import com.melyfaciales.dto.request.MicroServicioRequest;
import com.melyfaciales.dto.request.ServicioRequest;
import com.melyfaciales.dto.request.SobreMiRequest;
import com.melyfaciales.dto.response.MicroServicioResponse;
import com.melyfaciales.dto.response.PublicacionResponse;
import com.melyfaciales.dto.response.ServicioDetalleResponse;
import com.melyfaciales.dto.response.ServicioResumenResponse;
import com.melyfaciales.dto.response.SobreMiResponse;
import com.melyfaciales.infrastructure.MediaStorage;
import com.melyfaciales.repository.MicroServicioRepository;
import com.melyfaciales.repository.PublicacionRepository;
import com.melyfaciales.repository.ServicioRepository;
import com.melyfaciales.repository.SobreMiRepository;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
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
    private final MicroServicioRepository microservicios;
    private final SobreMiRepository sobreMi;
    private final PublicacionRepository publicaciones;
    private final MediaStorage media;

    public ServicioService(ServicioRepository servicios,
            MicroServicioRepository microservicios,
            SobreMiRepository sobreMi,
            PublicacionRepository publicaciones,
            MediaStorage media) {
        this.servicios = servicios;
        this.microservicios = microservicios;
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
        return servicios.findByActivoTrue().stream()
                .map(this::toServicioResumen)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MicroServicioResponse> listarTratamientosActivos() {
        return microservicios.findByActivoTrueOrderByOrdenAsc().stream()
                .map(this::toMicroServicioResponse)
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
        return toDetalle(servicio, id);
    }

    @Override
    @Transactional(readOnly = true)
    public ServicioDetalleResponse obtenerDetalleAdmin(UUID id) {
        Servicio servicio = servicios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado"));
        return toDetalle(servicio, id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServicioResumenResponse> listarServiciosAdmin() {
        return servicios.findAll().stream()
                .sorted(Comparator.comparing(Servicio::getNombre, String.CASE_INSENSITIVE_ORDER))
                .map(this::toServicioResumen)
                .toList();
    }

    @Override
    @Transactional
    public ServicioDetalleResponse crearServicio(ServicioRequest datos, byte[] imagen, String nombreImagen) {
        String imagenUrl = guardarFotoSiPresente(imagen, nombreImagen);
        try {
            Servicio servicio = new Servicio(
                    datos.nombre().trim(),
                    normalizarOpcional(datos.descripcion()),
                    imagenUrl,
                    datos.precio(),
                    datos.activo() == null || datos.activo());
            servicio.reemplazarMicroservicios(resolverMicroservicios(datos.microservicioIds()));
            Servicio guardado = servicios.save(servicio);
            return toDetalle(guardado, guardado.getId());
        } catch (RuntimeException e) {
            eliminarMediaNuevaSiFalla(imagenUrl);
            throw e;
        }
    }

    @Override
    @Transactional
    public ServicioDetalleResponse actualizarServicio(UUID id, ServicioRequest datos, byte[] imagen, String nombreImagen) {
        Servicio servicio = servicios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado"));
        String imagenAnterior = servicio.getImagenUrl();
        String nuevaImagen = guardarFotoSiPresente(imagen, nombreImagen);
        try {
            servicio.actualizar(
                    datos.nombre().trim(),
                    normalizarOpcional(datos.descripcion()),
                    nuevaImagen != null ? nuevaImagen : imagenAnterior,
                    datos.precio(),
                    datos.activo() == null ? servicio.isActivo() : datos.activo());
            if (datos.microservicioIds() != null) {
                servicio.reemplazarMicroservicios(resolverMicroservicios(datos.microservicioIds()));
            }
            Servicio guardado = servicios.save(servicio);
            if (nuevaImagen != null) {
                eliminarMediaTrasCommit(imagenAnterior);
            }
            return toDetalle(guardado, guardado.getId());
        } catch (RuntimeException e) {
            eliminarMediaNuevaSiFalla(nuevaImagen);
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
    public List<MicroServicioResponse> listarMicroserviciosAdmin() {
        return microservicios.findAll().stream()
                .sorted(Comparator.comparingInt(MicroServicio::getOrden).thenComparing(MicroServicio::getNombre, String.CASE_INSENSITIVE_ORDER))
                .map(this::toMicroServicioResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MicroServicioResponse obtenerMicroservicio(UUID id) {
        MicroServicio micro = microservicios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Microservicio no encontrado"));
        return toMicroServicioResponse(micro);
    }

    @Override
    @Transactional
    public MicroServicioResponse crearMicroservicio(MicroServicioRequest datos, byte[] video, String nombreVideo) {
        if (video == null || video.length == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El video es obligatorio");
        }
        String videoUrl = media.guardarVideo(video, nombreVideo);
        try {
            MicroServicio micro = new MicroServicio(
                    datos.nombre().trim(),
                    datos.descripcion().trim(),
                    videoUrl,
                    datos.orden() == null ? 0 : datos.orden(),
                    datos.activo() == null || datos.activo());
            return toMicroServicioResponse(microservicios.save(micro));
        } catch (RuntimeException e) {
            eliminarMediaNuevaSiFalla(videoUrl);
            throw e;
        }
    }

    @Override
    @Transactional
    public MicroServicioResponse actualizarMicroservicio(UUID id, MicroServicioRequest datos, byte[] video, String nombreVideo) {
        MicroServicio micro = microservicios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Microservicio no encontrado"));
        String videoAnterior = micro.getVideoUrl();
        String nuevoVideo = (video != null && video.length > 0) ? media.guardarVideo(video, nombreVideo) : null;
        try {
            micro.actualizar(
                    datos.nombre().trim(),
                    datos.descripcion().trim(),
                    nuevoVideo != null ? nuevoVideo : videoAnterior,
                    datos.orden() == null ? micro.getOrden() : datos.orden(),
                    datos.activo() == null ? micro.isActivo() : datos.activo());
            MicroServicio guardado = microservicios.save(micro);
            if (nuevoVideo != null) {
                eliminarMediaTrasCommit(videoAnterior);
            }
            return toMicroServicioResponse(guardado);
        } catch (RuntimeException e) {
            eliminarMediaNuevaSiFalla(nuevoVideo);
            throw e;
        }
    }

    @Override
    @Transactional
    public void desactivarMicroservicio(UUID id) {
        MicroServicio micro = microservicios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Microservicio no encontrado"));
        micro.desactivar();
        microservicios.save(micro);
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

    private Set<MicroServicio> resolverMicroservicios(List<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return new LinkedHashSet<>();
        }
        Set<MicroServicio> encontrados = new LinkedHashSet<>();
        for (UUID id : ids) {
            MicroServicio micro = microservicios.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Microservicio no encontrado: " + id));
            encontrados.add(micro);
        }
        return encontrados;
    }

    private String guardarFotoSiPresente(byte[] archivo, String nombre) {
        if (archivo == null || archivo.length == 0) {
            return null;
        }
        return media.guardarFoto(archivo, nombre);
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

    private ServicioDetalleResponse toDetalle(Servicio servicio, UUID id) {
        List<Publicacion> pubs = publicaciones.findByServicioIdOrderByIdAsc(id);
        String videoUrl = pubs.stream()
                .filter(p -> p.getTipo() == TipoPublicacion.VIDEO)
                .map(Publicacion::getUrl)
                .findFirst()
                .orElse(servicio.getImagenUrl());
        List<MicroServicioResponse> tratamientos = servicio.getMicroservicios().stream()
                .filter(MicroServicio::isActivo)
                .sorted(Comparator.comparingInt(MicroServicio::getOrden))
                .map(this::toMicroServicioResponse)
                .toList();
        List<PublicacionResponse> publicacionesDto = pubs.stream()
                .map(p -> new PublicacionResponse(p.getId(), p.getTipo(), p.getUrl(), p.getDescripcion()))
                .toList();
        return new ServicioDetalleResponse(
                servicio.getId(),
                servicio.getNombre(),
                servicio.getDescripcion(),
                servicio.getImagenUrl(),
                videoUrl,
                servicio.getPrecio(),
                servicio.isActivo(),
                tratamientos,
                publicacionesDto);
    }

    private MicroServicioResponse toMicroServicioResponse(MicroServicio m) {
        return new MicroServicioResponse(m.getId(), m.getNombre(), m.getDescripcion(), m.getVideoUrl(), m.getOrden(), m.isActivo());
    }

    private ServicioResumenResponse toServicioResumen(Servicio s) {
        return new ServicioResumenResponse(s.getId(), s.getNombre(), s.getDescripcion(), s.getImagenUrl(), s.getPrecio(), s.isActivo());
    }

    private SobreMiResponse toSobreMiResponse(SobreMi s) {
        return new SobreMiResponse(s.getDireccion(), s.getFrase(), s.getFotoUrl());
    }
}
