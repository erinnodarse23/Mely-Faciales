package com.melyfaciales.controller;

import com.melyfaciales.dto.request.CrearResenaRequest;
import com.melyfaciales.dto.response.ResenaResponse;
import com.melyfaciales.service.GestionResenas;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/resenas")
public class ResenaController {

    private final GestionResenas resenas;

    public ResenaController(GestionResenas resenas) {
        this.resenas = resenas;
    }

    @GetMapping
    public List<ResenaResponse> listarPublicadas() {
        return resenas.listarPublicadas();
    }

    @GetMapping("/{id}")
    public ResenaResponse obtener(@PathVariable UUID id) {
        return resenas.obtenerPublicada(id);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResenaResponse> publicar(
            @RequestPart("datos") @Valid CrearResenaRequest datos,
            @RequestPart("foto") MultipartFile foto) throws IOException {
        byte[] contenido = foto.getBytes();
        ResenaResponse creada = resenas.publicar(datos, contenido, foto.getOriginalFilename());
        return ResponseEntity.created(URI.create("/api/resenas/" + creada.id())).body(creada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        resenas.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
