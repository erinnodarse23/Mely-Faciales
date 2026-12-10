package com.melyfaciales.service;

import com.melyfaciales.domain.MicroServicio;
import com.melyfaciales.domain.Publicacion;
import com.melyfaciales.domain.Servicio;
import com.melyfaciales.domain.TipoPublicacion;
import com.melyfaciales.dto.MicroServicioDto;
import com.melyfaciales.dto.PublicacionDto;
import com.melyfaciales.dto.ServicioDetalleDto;
import com.melyfaciales.dto.ServicioResumenDto;
import com.melyfaciales.dto.SobreMiDto;
import com.melyfaciales.repository.MicroServicioRepository;
import com.melyfaciales.repository.PublicacionRepository;
import com.melyfaciales.repository.ServicioRepository;
import com.melyfaciales.repository.SobreMiRepository;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ServicioService implements GestionServicios {

    private final ServicioRepository servicios;
    private final MicroServicioRepository microservicios;
    private final SobreMiRepository sobreMi;
    private final PublicacionRepository publicaciones;

    public ServicioService(ServicioRepository servicios,
            MicroServicioRepository microservicios,
            SobreMiRepository sobreMi,
            PublicacionRepository publicaciones) {
        this.servicios = servicios;
        this.microservicios = microservicios;
        this.sobreMi = sobreMi;
        this.publicaciones = publicaciones;
    }

    @Override
    @Transactional(readOnly = true)
    public SobreMiDto listarSobreMi() {
        return sobreMi.findFirstByOrderByIdAsc()
                .map(s -> new SobreMiDto(s.getDireccion(), s.getFrase(), s.getFotoUrl()))
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServicioResumenDto> listarActivos() {
        return servicios.findByActivoTrue().stream()
                .map(s -> new ServicioResumenDto(s.getId(), s.getNombre(), s.getDescripcion(), s.getImagenUrl(), s.getPrecio()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MicroServicioDto> listarTratamientosActivos() {
        return microservicios.findByActivoTrueOrderByOrdenAsc().stream()
                .map(this::toMicroServicioDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ServicioDetalleDto obtenerDetalle(UUID id) {
        Servicio servicio = servicios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado"));
        List<Publicacion> pubs = publicaciones.findByServicioIdOrderByIdAsc(id);
        String videoUrl = pubs.stream()
                .filter(p -> p.getTipo() == TipoPublicacion.VIDEO)
                .map(Publicacion::getUrl)
                .findFirst()
                .orElse(null);
        if (videoUrl == null) {
            videoUrl = servicio.getImagenUrl();
        }
        List<MicroServicioDto> tratamientos = servicio.getMicroservicios().stream()
                .filter(MicroServicio::isActivo)
                .sorted(Comparator.comparingInt(MicroServicio::getOrden))
                .map(this::toMicroServicioDto)
                .toList();
        List<PublicacionDto> publicacionesDto = pubs.stream()
                .map(p -> new PublicacionDto(p.getId(), p.getTipo(), p.getUrl(), p.getDescripcion()))
                .toList();
        return new ServicioDetalleDto(
                servicio.getId(),
                servicio.getNombre(),
                servicio.getDescripcion(),
                servicio.getImagenUrl(),
                videoUrl,
                servicio.getPrecio(),
                tratamientos,
                publicacionesDto);
    }

    private MicroServicioDto toMicroServicioDto(MicroServicio m) {
        return new MicroServicioDto(m.getId(), m.getNombre(), m.getDescripcion(), m.getVideoUrl(), m.getOrden());
    }
}
