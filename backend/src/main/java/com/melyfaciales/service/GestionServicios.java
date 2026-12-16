package com.melyfaciales.service;

import com.melyfaciales.dto.request.MicroServicioRequest;
import com.melyfaciales.dto.request.ServicioRequest;
import com.melyfaciales.dto.request.SobreMiRequest;
import com.melyfaciales.dto.response.MicroServicioResponse;
import com.melyfaciales.dto.response.ServicioDetalleResponse;
import com.melyfaciales.dto.response.ServicioResumenResponse;
import com.melyfaciales.dto.response.SobreMiResponse;
import java.util.List;
import java.util.UUID;

public interface GestionServicios {

    SobreMiResponse listarSobreMi();

    List<ServicioResumenResponse> listarActivos();

    List<MicroServicioResponse> listarTratamientosActivos();

    ServicioDetalleResponse obtenerDetalle(UUID id);

    ServicioDetalleResponse obtenerDetalleAdmin(UUID id);

    List<ServicioResumenResponse> listarServiciosAdmin();

    ServicioDetalleResponse crearServicio(ServicioRequest datos, byte[] imagen, String nombreImagen);

    ServicioDetalleResponse actualizarServicio(UUID id, ServicioRequest datos, byte[] imagen, String nombreImagen);

    void desactivarServicio(UUID id);

    List<MicroServicioResponse> listarMicroserviciosAdmin();

    MicroServicioResponse obtenerMicroservicio(UUID id);

    MicroServicioResponse crearMicroservicio(MicroServicioRequest datos, byte[] video, String nombreVideo);

    MicroServicioResponse actualizarMicroservicio(UUID id, MicroServicioRequest datos, byte[] video, String nombreVideo);

    void desactivarMicroservicio(UUID id);

    SobreMiResponse obtenerSobreMiAdmin();

    SobreMiResponse guardarSobreMi(SobreMiRequest datos, byte[] foto, String nombreFoto);
}
