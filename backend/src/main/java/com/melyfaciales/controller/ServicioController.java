package com.melyfaciales.controller;

import com.melyfaciales.dto.CatalogoDto;
import com.melyfaciales.dto.ServicioDetalleDto;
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
    public CatalogoDto listarCatalogo() {
        return new CatalogoDto(servicios.listarSobreMi(), servicios.listarActivos(), servicios.listarTratamientosActivos());
    }

    @GetMapping("/{id}")
    public ServicioDetalleDto obtenerDetalle(@PathVariable UUID id) {
        return servicios.obtenerDetalle(id);
    }
}
