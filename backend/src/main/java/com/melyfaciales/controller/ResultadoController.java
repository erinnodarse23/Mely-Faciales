package com.melyfaciales.controller;

import com.melyfaciales.dto.response.ResultadoCasoResponse;
import com.melyfaciales.service.GestionResultados;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/resultados")
public class ResultadoController {

    private final GestionResultados resultados;

    public ResultadoController(GestionResultados resultados) {
        this.resultados = resultados;
    }

    @GetMapping
    public List<ResultadoCasoResponse> listarCatalogo() {
        return resultados.listarActivos();
    }

    @GetMapping("/{id}")
    public ResultadoCasoResponse obtenerDetalle(@PathVariable UUID id) {
        return resultados.obtenerActivo(id);
    }
}
