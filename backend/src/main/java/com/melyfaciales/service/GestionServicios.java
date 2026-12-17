package com.melyfaciales.service;

import com.melyfaciales.dto.request.ServicioRequest;
import com.melyfaciales.dto.request.SobreMiRequest;
import com.melyfaciales.dto.response.ServicioDetalleResponse;
import com.melyfaciales.dto.response.ServicioResumenResponse;
import com.melyfaciales.dto.response.SobreMiResponse;
import java.util.List;
import java.util.UUID;

public interface GestionServicios {

    SobreMiResponse listarSobreMi();

    List<ServicioResumenResponse> listarActivos();

    ServicioDetalleResponse obtenerDetalle(UUID id);

    ServicioDetalleResponse obtenerDetalleAdmin(UUID id);

    List<ServicioResumenResponse> listarServiciosAdmin();

    SobreMiResponse obtenerSobreMiAdmin();

    ServicioDetalleResponse crearServicio(ServicioRequest datos, byte[] imagen, String nombreImagen,
                                          byte[] video, String nombreVideo);

    ServicioDetalleResponse actualizarServicio(UUID id, ServicioRequest datos, byte[] imagen, String nombreImagen,
                                               byte[] video, String nombreVideo);

    void desactivarServicio(UUID id);

    SobreMiResponse guardarSobreMi(SobreMiRequest datos, byte[] foto, String nombreFoto);
}
