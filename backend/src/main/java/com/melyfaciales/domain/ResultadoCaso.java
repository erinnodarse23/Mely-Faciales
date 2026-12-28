package com.melyfaciales.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "resultado_casos")
public class ResultadoCaso {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "titulo", length = 120)
    private String titulo;

    @Column(name = "comentario_antes", columnDefinition = "TEXT", nullable = false)
    private String comentarioAntes;

    @Column(name = "foto_antes_url", columnDefinition = "TEXT", nullable = false)
    private String fotoAntesUrl;

    @Column(name = "orden", nullable = false)
    private int orden;

    @Column(name = "activo", nullable = false)
    private boolean activo;

    @OneToMany(mappedBy = "caso", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("orden ASC")
    private List<ResultadoSesion> sesiones = new ArrayList<>();

    protected ResultadoCaso() {
    }

    public ResultadoCaso(String titulo, String comentarioAntes, String fotoAntesUrl, int orden, boolean activo) {
        validar(comentarioAntes, fotoAntesUrl, orden);
        this.titulo = titulo;
        this.comentarioAntes = comentarioAntes;
        this.fotoAntesUrl = fotoAntesUrl;
        this.orden = orden;
        this.activo = activo;
    }

    public void actualizar(String titulo, String comentarioAntes, String fotoAntesUrl, int orden, boolean activo) {
        validar(comentarioAntes, fotoAntesUrl, orden);
        this.titulo = titulo;
        this.comentarioAntes = comentarioAntes;
        this.fotoAntesUrl = fotoAntesUrl;
        this.orden = orden;
        this.activo = activo;
    }

    public void agregarSesion(ResultadoSesion sesion) {
        this.sesiones.add(sesion);
        sesion.setCaso(this);
    }

    public void quitarSesion(ResultadoSesion sesion) {
        this.sesiones.remove(sesion);
        sesion.setCaso(null);
    }

    public void desactivar() {
        this.activo = false;
    }

    private void validar(String comentarioAntes, String fotoAntesUrl, int orden) {
        if (comentarioAntes == null || comentarioAntes.isBlank()) {
            throw new IllegalArgumentException("El comentario de antes es obligatorio");
        }
        if (fotoAntesUrl == null || fotoAntesUrl.isBlank()) {
            throw new IllegalArgumentException("La foto de antes es obligatoria");
        }
        if (orden < 0) {
            throw new IllegalArgumentException("El orden del caso no puede ser negativo");
        }
    }

    public UUID getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getComentarioAntes() {
        return comentarioAntes;
    }

    public String getFotoAntesUrl() {
        return fotoAntesUrl;
    }

    public int getOrden() {
        return orden;
    }

    public boolean isActivo() {
        return activo;
    }

    public List<ResultadoSesion> getSesiones() {
        return sesiones;
    }

    public List<ResultadoSesion> getSesionesOrdenadas() {
        return sesiones.stream()
                .sorted(Comparator.comparingInt(ResultadoSesion::getOrden))
                .toList();
    }
}
