package com.melyfaciales.controller;

import com.melyfaciales.dto.request.ResultadoCasoRequest;
import com.melyfaciales.dto.response.ResultadoCasoResponse;
import com.melyfaciales.service.GestionResultados;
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
@RequestMapping("/api")
public class ResultadoAdminController {

    private final GestionResultados resultados;

    public ResultadoAdminController(GestionResultados resultados) {
        this.resultados = resultados;
    }

    @GetMapping("/admin/resultados")
    public List<ResultadoCasoResponse> listarResultados() {
        return resultados.listarAdmin();
    }

    @GetMapping("/admin/resultados/{id}")
    public ResultadoCasoResponse obtenerResultado(@PathVariable UUID id) {
        return resultados.obtenerAdmin(id);
    }

    @PostMapping(value = "/resultados", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResultadoCasoResponse> crear(
            @RequestPart("datos") @Valid ResultadoCasoRequest datos,
            @RequestPart(value = "fotoAntes", required = false) MultipartFile fotoAntes,
            @RequestPart(value = "fotosSesiones", required = false) List<MultipartFile> fotosSesiones)
            throws IOException {
        ResultadoCasoResponse creado = resultados.crear(datos,
                bytes(fotoAntes), nombre(fotoAntes),
                bytesFotos(fotosSesiones), nombresFotos(fotosSesiones));
        return ResponseEntity.created(URI.create("/api/resultados/" + creado.id())).body(creado);
    }

    @PutMapping(value = "/resultados/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResultadoCasoResponse actualizar(
            @PathVariable UUID id,
            @RequestPart("datos") @Valid ResultadoCasoRequest datos,
            @RequestPart(value = "fotoAntes", required = false) MultipartFile fotoAntes,
            @RequestPart(value = "fotosSesiones", required = false) List<MultipartFile> fotosSesiones)
            throws IOException {
        return resultados.actualizar(id, datos,
                bytes(fotoAntes), nombre(fotoAntes),
                bytesFotos(fotosSesiones), nombresFotos(fotosSesiones));
    }

    @DeleteMapping("/resultados/{id}")
    public ResponseEntity<Void> desactivar(@PathVariable UUID id) {
        resultados.desactivar(id);
        return ResponseEntity.noContent().build();
    }

    private List<byte[]> bytesFotos(List<MultipartFile> fotos) throws IOException {
        List<byte[]> resultado = new ArrayList<>();
        if (fotos == null) {
            return resultado;
        }
        for (MultipartFile foto : fotos) {
            if (foto != null && !foto.isEmpty()) {
                resultado.add(foto.getBytes());
            }
        }
        return resultado;
    }

    private List<String> nombresFotos(List<MultipartFile> fotos) {
        List<String> resultado = new ArrayList<>();
        if (fotos == null) {
            return resultado;
        }
        for (MultipartFile foto : fotos) {
            if (foto != null && !foto.isEmpty()) {
                resultado.add(foto.getOriginalFilename());
            }
        }
        return resultado;
    }

    private byte[] bytes(MultipartFile archivo) throws IOException {
        return archivo == null ? null : archivo.getBytes();
    }

    private String nombre(MultipartFile archivo) {
        return archivo == null ? null : archivo.getOriginalFilename();
    }
}
