package com.melyfaciales.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ResenaResponse(
        UUID id,
        String nombreClienta,
        String apellidoCliente,
        List<String> fotoUrls,
        int valoracion,
        String comentario,
        Instant fecha,
        String nombreServicio,
        List<String> servicios,
        List<String> opciones) {
}
