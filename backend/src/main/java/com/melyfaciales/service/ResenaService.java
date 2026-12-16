package com.melyfaciales.service;

import com.melyfaciales.domain.EstadoResena;
import com.melyfaciales.domain.Resena;
import com.melyfaciales.domain.Servicio;
import com.melyfaciales.dto.request.CrearResenaRequest;
import com.melyfaciales.dto.response.ResenaResponse;
import com.melyfaciales.infrastructure.MediaStorage;
import com.melyfaciales.repository.ResenaRepository;
import com.melyfaciales.repository.ServicioRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ResenaService implements GestionResenas {

    private final ResenaRepository resenas;
    private final ServicioRepository servicios;
    private final MediaStorage media;

    public ResenaService(ResenaRepository resenas, ServicioRepository servicios, MediaStorage media) {
        this.resenas = resenas;
        this.servicios = servicios;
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
    public ResenaResponse publicar(CrearResenaRequest datos, byte[] foto, String nombreArchivo) {
        if (datos.honeypot() != null && !datos.honeypot().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solicitud inválida");
        }
        Servicio servicio = servicios.findById(datos.servicioId())
                .filter(Servicio::isActivo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no disponible"));

        String fotoUrl = media.guardarFoto(foto, nombreArchivo);
        try {
            Resena resena = new Resena(
                    servicio,
                    datos.nombreClienta().trim(),
                    datos.valoracion(),
                    datos.comentario().trim(),
                    fotoUrl,
                    EstadoResena.PUBLICADA);
            Resena guardada = resenas.save(resena);
            return toResponse(guardada);
        } catch (RuntimeException e) {
            eliminarArchivoBestEffort(fotoUrl);
            throw e;
        }
    }

    @Override
    @Transactional
    public void eliminar(UUID id) {
        Resena resena = resenas.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reseña no encontrada"));
        String fotoUrl = resena.getFotoUrl();
        resenas.delete(resena);
        if (fotoUrl != null && !fotoUrl.isBlank() && TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    eliminarArchivoBestEffort(fotoUrl);
                }
            });
        } else if (fotoUrl != null && !fotoUrl.isBlank()) {
            eliminarArchivoBestEffort(fotoUrl);
        }
    }

    private ResenaResponse toResponse(Resena r) {
        return new ResenaResponse(
                r.getId(),
                r.getNombreClienta(),
                r.getValoracion(),
                r.getComentario(),
                r.getFotoUrl(),
                r.getFecha(),
                r.getServicio().getNombre());
    }

    private void eliminarArchivoBestEffort(String ruta) {
        try {
            media.eliminar(ruta);
        } catch (RuntimeException ignored) {
            // best-effort: no bloquear la respuesta por una limpieza fallida
        }
    }
}
