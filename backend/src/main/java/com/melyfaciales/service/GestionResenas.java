package com.melyfaciales.service;

import com.melyfaciales.dto.request.CrearResenaRequest;
import com.melyfaciales.dto.response.ResenaResponse;
import java.util.List;
import java.util.UUID;

public interface GestionResenas {

    List<ResenaResponse> listarPublicadas();

    ResenaResponse obtenerPublicada(UUID id);

    ResenaResponse publicar(CrearResenaRequest datos, List<byte[]> fotos, List<String> nombresArchivo, String ipEnvio);

    void eliminar(UUID id);
}
