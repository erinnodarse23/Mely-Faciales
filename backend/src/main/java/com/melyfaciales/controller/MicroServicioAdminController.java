package com.melyfaciales.controller;

import com.melyfaciales.dto.request.MicroServicioRequest;
import com.melyfaciales.dto.response.MicroServicioResponse;
import com.melyfaciales.service.GestionServicios;
import jakarta.validation.Valid;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class MicroServicioAdminController {

    private final GestionServicios servicios;

    public MicroServicioAdminController(GestionServicios servicios) {
        this.servicios = servicios;
    }

    @GetMapping("/admin/microservicios")
    public List<MicroServicioResponse> listar() {
        return servicios.listarMicroserviciosAdmin();
    }

    @GetMapping("/admin/microservicios/{id}")
    public MicroServicioResponse obtener(@PathVariable UUID id) {
        return servicios.obtenerMicroservicio(id);
    }

    @PostMapping(value = "/microservicios", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MicroServicioResponse> crear(
            @RequestPart("datos") @Valid MicroServicioRequest datos,
            @RequestPart("video") MultipartFile video) throws IOException {
        MicroServicioResponse creado = servicios.crearMicroservicio(datos, video.getBytes(), video.getOriginalFilename());
        return ResponseEntity.created(URI.create("/api/admin/microservicios/" + creado.id())).body(creado);
    }

    @PutMapping(value = "/microservicios/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MicroServicioResponse actualizar(
            @PathVariable UUID id,
            @RequestPart("datos") @Valid MicroServicioRequest datos,
            @RequestPart(value = "video", required = false) MultipartFile video) throws IOException {
        byte[] contenido = video == null ? null : video.getBytes();
        String nombre = video == null ? null : video.getOriginalFilename();
        return servicios.actualizarMicroservicio(id, datos, contenido, nombre);
    }

    @DeleteMapping("/microservicios/{id}")
    public ResponseEntity<Void> desactivar(@PathVariable UUID id) {
        servicios.desactivarMicroservicio(id);
        return ResponseEntity.noContent().build();
    }
}
