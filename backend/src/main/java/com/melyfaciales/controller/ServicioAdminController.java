package com.melyfaciales.controller;

import com.melyfaciales.dto.request.ServicioRequest;
import com.melyfaciales.dto.response.ServicioDetalleResponse;
import com.melyfaciales.dto.response.ServicioResumenResponse;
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
public class ServicioAdminController {

    private final GestionServicios servicios;

    public ServicioAdminController(GestionServicios servicios) {
        this.servicios = servicios;
    }

    @GetMapping("/admin/servicios")
    public List<ServicioResumenResponse> listarServicios() {
        return servicios.listarServiciosAdmin();
    }

    @GetMapping("/admin/servicios/{id}")
    public ServicioDetalleResponse obtenerServicio(@PathVariable UUID id) {
        return servicios.obtenerDetalleAdmin(id);
    }

    @PostMapping(value = "/servicios", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ServicioDetalleResponse> crear(
            @RequestPart("datos") @Valid ServicioRequest datos,
            @RequestPart(value = "imagen", required = false) MultipartFile imagen,
            @RequestPart(value = "video", required = false) MultipartFile video) throws IOException {
        ServicioDetalleResponse creado = servicios.crearServicio(datos, bytes(imagen), nombre(imagen),
                bytes(video), nombre(video));
        return ResponseEntity.created(URI.create("/api/servicios/" + creado.id())).body(creado);
    }

    @PutMapping(value = "/servicios/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ServicioDetalleResponse actualizar(
            @PathVariable UUID id,
            @RequestPart("datos") @Valid ServicioRequest datos,
            @RequestPart(value = "imagen", required = false) MultipartFile imagen,
            @RequestPart(value = "video", required = false) MultipartFile video) throws IOException {
        return servicios.actualizarServicio(id, datos, bytes(imagen), nombre(imagen),
                bytes(video), nombre(video));
    }

    @DeleteMapping("/servicios/{id}")
    public ResponseEntity<Void> desactivar(@PathVariable UUID id) {
        servicios.desactivarServicio(id);
        return ResponseEntity.noContent().build();
    }

    private byte[] bytes(MultipartFile archivo) throws IOException {
        return archivo == null ? null : archivo.getBytes();
    }

    private String nombre(MultipartFile archivo) {
        return archivo == null ? null : archivo.getOriginalFilename();
    }
}
