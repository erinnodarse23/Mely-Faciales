package com.melyfaciales.service;

import com.melyfaciales.dto.MicroServicioDto;
import com.melyfaciales.dto.ServicioDetalleDto;
import com.melyfaciales.dto.ServicioResumenDto;
import com.melyfaciales.dto.SobreMiDto;
import java.util.List;
import java.util.UUID;

public interface GestionServicios {

    SobreMiDto listarSobreMi();

    List<ServicioResumenDto> listarActivos();

    List<MicroServicioDto> listarTratamientosActivos();

    ServicioDetalleDto obtenerDetalle(UUID id);
}
