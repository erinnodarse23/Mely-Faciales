package com.melyfaciales.controller;

import com.melyfaciales.dto.request.CrearResenaRequest;
import com.melyfaciales.dto.request.EditarResenaRequest;
import com.melyfaciales.dto.response.ResenaCreadaResponse;
import com.melyfaciales.dto.response.ResenaResponse;
import com.melyfaciales.service.GestionResenas;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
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
    public ResponseEntity<ResenaCreadaResponse> publicar(
            @RequestPart("datos") @Valid CrearResenaRequest datos,
            @RequestPart(value = "fotos", required = false) List<MultipartFile> fotos,
            HttpServletRequest request) throws IOException {
        List<byte[]> contenidos = new ArrayList<>();
        List<String> nombres = new ArrayList<>();
        extraerFotos(fotos, contenidos, nombres);
        ResenaCreadaResponse creada = resenas.publicar(datos, contenidos, nombres, request.getRemoteAddr());
        return ResponseEntity.created(URI.create("/api/resenas/" + creada.id())).body(creada);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResenaResponse editar(
            @PathVariable UUID id,
            @RequestPart("datos") @Valid EditarResenaRequest datos,
            @RequestPart(value = "fotos", required = false) List<MultipartFile> fotos) throws IOException {
        List<byte[]> contenidos = new ArrayList<>();
        List<String> nombres = new ArrayList<>();
        extraerFotos(fotos, contenidos, nombres);
        return resenas.editar(id, datos, contenidos, nombres);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        resenas.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private void extraerFotos(List<MultipartFile> fotos, List<byte[]> contenidos, List<String> nombres)
            throws IOException {
        if (fotos == null) {
            return;
        }
        for (MultipartFile foto : fotos) {
            if (foto == null) {
                continue;
            }
            contenidos.add(foto.getBytes());
            nombres.add(foto.getOriginalFilename());
        }
    }
}
