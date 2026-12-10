package com.melyfaciales.controller;

import com.melyfaciales.dto.ResenaDto;
import com.melyfaciales.service.GestionResenas;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/resenas")
public class ResenaController {

    private final GestionResenas resenas;

    public ResenaController(GestionResenas resenas) {
        this.resenas = resenas;
    }

    @GetMapping
    public List<ResenaDto> listarPublicadas() {
        return resenas.listarPublicadas();
    }
}
