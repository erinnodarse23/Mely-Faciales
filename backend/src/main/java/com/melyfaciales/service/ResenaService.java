package com.melyfaciales.service;

import com.melyfaciales.domain.EstadoResena;
import com.melyfaciales.dto.response.ResenaResponse;
import com.melyfaciales.repository.ResenaRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResenaService implements GestionResenas {

    private final ResenaRepository resenas;

    public ResenaService(ResenaRepository resenas) {
        this.resenas = resenas;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResenaResponse> listarPublicadas() {
        return resenas.findByEstadoOrderByFechaDescIdDesc(EstadoResena.PUBLICADA).stream()
                .map(r -> new ResenaResponse(
                        r.getId(),
                        r.getNombreClienta(),
                        r.getValoracion(),
                        r.getComentario(),
                        r.getFotoUrl(),
                        r.getFecha(),
                        r.getServicio().getNombre()))
                .toList();
    }
}
