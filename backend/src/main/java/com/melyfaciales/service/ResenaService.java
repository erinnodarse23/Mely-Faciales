package com.melyfaciales.service;

import com.melyfaciales.domain.EstadoResena;
import com.melyfaciales.domain.Resena;
import com.melyfaciales.domain.ResenaFoto;
import com.melyfaciales.domain.Servicio;
import com.melyfaciales.dto.request.CrearResenaRequest;
import com.melyfaciales.dto.response.ResenaResponse;
import com.melyfaciales.infrastructure.MediaStorage;
import com.melyfaciales.repository.ResenaRepository;
import com.melyfaciales.repository.ServicioRepository;
import java.util.ArrayList;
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

    private static final int MAX_FOTOS = 3;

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
    public ResenaResponse publicar(CrearResenaRequest datos, List<byte[]> fotos, List<String> nombresArchivo) {
        if (datos.honeypot() != null && !datos.honeypot().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solicitud inválida");
        }
        if (fotos == null || nombresArchivo == null || fotos.size() != nombresArchivo.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datos de fotos inválidos");
        }
        if (fotos.size() > MAX_FOTOS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Máximo 3 fotos por reseña");
        }
        Servicio servicio = servicios.findById(datos.servicioId())
                .filter(Servicio::isActivo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no disponible"));

        List<String> urlsGuardadas = new ArrayList<>();
        try {
            for (int i = 0; i < fotos.size(); i++) {
                urlsGuardadas.add(media.guardarFoto(fotos.get(i), nombresArchivo.get(i)));
            }
            Resena resena = new Resena(
                    servicio,
                    datos.nombreClienta().trim(),
                    datos.apellidoCliente().trim(),
                    datos.valoracion(),
                    datos.comentario().trim(),
                    EstadoResena.PUBLICADA);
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
        return new ResenaResponse(
                r.getId(),
                r.getNombreClienta(),
                r.getApellidoCliente(),
                r.getFotoUrls(),
                r.getValoracion(),
                r.getComentario(),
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
