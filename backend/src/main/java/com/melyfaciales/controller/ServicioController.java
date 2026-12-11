package com.melyfaciales.controller;

import com.melyfaciales.dto.response.CatalogoResponse;
import com.melyfaciales.dto.response.ServicioDetalleResponse;
import com.melyfaciales.service.GestionServicios;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/servicios")
public class ServicioController {

    private final GestionServicios servicios;

    public ServicioController(GestionServicios servicios) {
        this.servicios = servicios;
    }

    @GetMapping
    public CatalogoResponse listarCatalogo() {
        return new CatalogoResponse(servicios.listarSobreMi(), servicios.listarActivos(), servicios.listarTratamientosActivos());
    }

    @GetMapping("/{id}")
    public ServicioDetalleResponse obtenerDetalle(@PathVariable UUID id) {
        return servicios.obtenerDetalle(id);
    }
}
