package com.melyfaciales.controller;

import com.melyfaciales.dto.request.OpcionRequest;
import com.melyfaciales.dto.request.ServicioRequest;
import com.melyfaciales.dto.response.ServicioDetalleResponse;
import com.melyfaciales.dto.response.ServicioResumenResponse;
import com.melyfaciales.service.GestionServicios;
import com.melyfaciales.service.OpcionMedia;
import jakarta.validation.Valid;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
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
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.server.ResponseStatusException;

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
            @RequestPart(value = "video", required = false) MultipartFile video,
            @RequestPart(value = "fotos", required = false) List<MultipartFile> fotos,
            MultipartHttpServletRequest request) throws IOException {
        MedioGeneral medio = medioGeneral(datos, imagen, video, fotos);
        ServicioDetalleResponse creado = servicios.crearServicio(datos,
                medio.imagen(), medio.nombreImagen(),
                medio.video(), medio.nombreVideo(),
                medio.fotos(), medio.nombresFotos(),
                opcionesMedia(datos, request));
        return ResponseEntity.created(URI.create("/api/servicios/" + creado.id())).body(creado);
    }

    @PutMapping(value = "/servicios/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ServicioDetalleResponse actualizar(
            @PathVariable UUID id,
            @RequestPart("datos") @Valid ServicioRequest datos,
            @RequestPart(value = "imagen", required = false) MultipartFile imagen,
            @RequestPart(value = "video", required = false) MultipartFile video,
            @RequestPart(value = "fotos", required = false) List<MultipartFile> fotos,
            MultipartHttpServletRequest request) throws IOException {
        MedioGeneral medio = medioGeneral(datos, imagen, video, fotos);
        boolean reemplazar = "true".equalsIgnoreCase(request.getParameter("reemplazar"));
        return servicios.actualizarServicio(id, datos,
                medio.imagen(), medio.nombreImagen(),
                medio.video(), medio.nombreVideo(),
                medio.fotos(), medio.nombresFotos(),
                opcionesMedia(datos, request), reemplazar);
    }

    @DeleteMapping("/servicios/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        servicios.eliminarServicio(id);
        return ResponseEntity.noContent().build();
    }

    private record MedioGeneral(byte[] imagen, String nombreImagen, byte[] video, String nombreVideo,
                                List<byte[]> fotos, List<String> nombresFotos) {
    }

    private boolean hayOpcionActiva(List<OpcionRequest> opciones) {
        return opciones != null && opciones.stream()
                .anyMatch(o -> o != null && (o.activo() == null || o.activo()));
    }

    private MedioGeneral medioGeneral(ServicioRequest datos, MultipartFile imagen, MultipartFile video,
                                      List<MultipartFile> fotos) throws IOException {
        if (hayOpcionActiva(datos.opciones())) {
            return new MedioGeneral(null, null, null, null, List.of(), List.of());
        }
        List<MultipartFile> fotosEfectivas = fotosEfectivas(fotos, imagen);
        validarFotos(fotosEfectivas, video);
        MultipartFile imagenParaServicio = fotosEfectivas.isEmpty() ? imagen : null;
        return new MedioGeneral(
                bytes(imagenParaServicio), nombre(imagenParaServicio),
                bytes(video), nombre(video),
                bytesFotos(fotosEfectivas), nombresFotos(fotosEfectivas));
    }

    private List<OpcionMedia> opcionesMedia(ServicioRequest datos, MultipartHttpServletRequest request)
            throws IOException {
        List<OpcionRequest> opciones = datos.opciones();
        if (!hayOpcionActiva(opciones)) {
            return List.of();
        }
        List<OpcionMedia> resultado = new ArrayList<>();
        for (int i = 0; i < opciones.size(); i++) {
            String prefijo = "opcion-" + i + "-";
            List<OpcionMedia.Archivo> fotos = new ArrayList<>();
            for (MultipartFile foto : request.getFiles(prefijo + "fotos")) {
                if (!foto.isEmpty()) {
                    fotos.add(new OpcionMedia.Archivo(foto.getBytes(), foto.getOriginalFilename()));
                }
            }
            MultipartFile video = request.getFile(prefijo + "video");
            OpcionMedia.Archivo videoArchivo = video != null && !video.isEmpty()
                    ? new OpcionMedia.Archivo(video.getBytes(), video.getOriginalFilename())
                    : null;
            boolean reemplazar = "true".equalsIgnoreCase(request.getParameter(prefijo + "reemplazar"));
            resultado.add(new OpcionMedia(fotos, videoArchivo, reemplazar));
        }
        return resultado;
    }

    private List<MultipartFile> fotosEfectivas(List<MultipartFile> fotos, MultipartFile imagen) {
        if (fotos != null && !fotos.isEmpty()) {
            return fotos;
        }
        if (imagen != null && !imagen.isEmpty()) {
            return List.of(imagen);
        }
        return List.of();
    }

    private void validarFotos(List<MultipartFile> fotos, MultipartFile video) {
        long total = fotos.stream().filter(foto -> !foto.isEmpty()).count();
        if (total > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Máximo 10 fotos por servicio");
        }
        if (total > 0 && video != null && !video.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El servicio puede tener video o fotos, no ambos");
        }
    }

    private List<byte[]> bytesFotos(List<MultipartFile> fotos) throws IOException {
        List<byte[]> resultado = new ArrayList<>();
        for (MultipartFile foto : fotos) {
            if (!foto.isEmpty()) {
                resultado.add(foto.getBytes());
            }
        }
        return resultado;
    }

    private List<String> nombresFotos(List<MultipartFile> fotos) {
        List<String> resultado = new ArrayList<>();
        for (MultipartFile foto : fotos) {
            if (!foto.isEmpty()) {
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
