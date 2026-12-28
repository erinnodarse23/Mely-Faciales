package com.melyfaciales.service;

import com.melyfaciales.dto.request.ResultadoCasoRequest;
import com.melyfaciales.dto.response.ResultadoCasoResponse;
import java.util.List;
import java.util.UUID;

public interface GestionResultados {

    List<ResultadoCasoResponse> listarActivos();

    ResultadoCasoResponse obtenerActivo(UUID id);

    List<ResultadoCasoResponse> listarAdmin();

    ResultadoCasoResponse obtenerAdmin(UUID id);

    ResultadoCasoResponse crear(ResultadoCasoRequest datos,
                                byte[] fotoAntes, String nombreFotoAntes,
                                List<byte[]> fotosSesiones, List<String> nombresFotosSesiones);

    ResultadoCasoResponse actualizar(UUID id, ResultadoCasoRequest datos,
                                     byte[] fotoAntes, String nombreFotoAntes,
                                     List<byte[]> fotosSesiones, List<String> nombresFotosSesiones);

    void desactivar(UUID id);
}
