package com.melyfaciales.service;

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
}
