package com.melyfaciales.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ResenaCreadaResponse(
        UUID id,
        String nombreClienta,
        String apellidoCliente,
        List<String> fotoUrls,
        int valoracion,
        String comentario,
        Instant fecha,
        String nombreServicio,
        List<String> servicios,
        List<String> opciones,
        String edicionToken,
        Instant editableHasta) {

    public static ResenaCreadaResponse de(ResenaResponse base, String edicionToken, Instant editableHasta) {
        return new ResenaCreadaResponse(
                base.id(),
                base.nombreClienta(),
                base.apellidoCliente(),
                base.fotoUrls(),
                base.valoracion(),
                base.comentario(),
                base.fecha(),
                base.nombreServicio(),
                base.servicios(),
                base.opciones(),
                edicionToken,
                editableHasta);
    }
}
