package com.melyfaciales.controller;

import com.melyfaciales.dto.request.SobreMiRequest;
import com.melyfaciales.dto.response.SobreMiResponse;
import com.melyfaciales.service.GestionServicios;
import jakarta.validation.Valid;
import java.io.IOException;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class SobreMiAdminController {

    private final GestionServicios servicios;

    public SobreMiAdminController(GestionServicios servicios) {
        this.servicios = servicios;
    }

    @GetMapping("/admin/sobre-mi")
    public SobreMiResponse obtener() {
        return servicios.obtenerSobreMiAdmin();
    }

    @PutMapping(value = "/sobre-mi", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public SobreMiResponse guardar(
            @RequestPart("datos") @Valid SobreMiRequest datos,
            @RequestPart(value = "foto", required = false) MultipartFile foto) throws IOException {
        byte[] contenido = foto == null ? null : foto.getBytes();
        String nombre = foto == null ? null : foto.getOriginalFilename();
        return servicios.guardarSobreMi(datos, contenido, nombre);
    }
}
