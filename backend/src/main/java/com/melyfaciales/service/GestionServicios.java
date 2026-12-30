package com.melyfaciales.service;

import com.melyfaciales.dto.request.ServicioRequest;
import com.melyfaciales.dto.response.ServicioDetalleResponse;
import com.melyfaciales.dto.response.ServicioResumenResponse;
import java.util.List;
import java.util.UUID;

public interface GestionServicios {

    List<ServicioResumenResponse> listarActivos();

    ServicioDetalleResponse obtenerDetalle(UUID id);

    ServicioDetalleResponse obtenerDetalleAdmin(UUID id);

    List<ServicioResumenResponse> listarServiciosAdmin();

    ServicioDetalleResponse crearServicio(ServicioRequest datos, byte[] imagen, String nombreImagen,
                                          byte[] video, String nombreVideo,
                                          List<byte[]> fotos, List<String> nombresFotos,
                                          List<OpcionMedia> opcionesMedia);

    ServicioDetalleResponse actualizarServicio(UUID id, ServicioRequest datos, byte[] imagen, String nombreImagen,
                                               byte[] video, String nombreVideo,
                                               List<byte[]> fotos, List<String> nombresFotos,
                                               List<OpcionMedia> opcionesMedia, boolean reemplazar);

    void eliminarServicio(UUID id);
}
