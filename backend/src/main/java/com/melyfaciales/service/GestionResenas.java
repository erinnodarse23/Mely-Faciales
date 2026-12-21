package com.melyfaciales.service;

import com.melyfaciales.dto.request.CrearResenaRequest;
import com.melyfaciales.dto.request.EditarResenaRequest;
import com.melyfaciales.dto.response.ResenaCreadaResponse;
import com.melyfaciales.dto.response.ResenaResponse;
import java.util.List;
import java.util.UUID;

public interface GestionResenas {

    List<ResenaResponse> listarPublicadas();

    ResenaResponse obtenerPublicada(UUID id);

    ResenaCreadaResponse publicar(CrearResenaRequest datos, List<byte[]> fotos, List<String> nombresArchivo, String ipEnvio);

    ResenaResponse editar(UUID id, EditarResenaRequest datos, List<byte[]> fotos, List<String> nombresArchivo);

    void eliminar(UUID id);
}
