package com.melyfaciales.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "microservicios")
public class MicroServicio {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "nombre", length = 120, nullable = false)
    private String nombre;

    @Column(name = "descripcion", length = 255, nullable = false)
    private String descripcion;

    @Column(name = "video_url", columnDefinition = "TEXT", nullable = false)
    private String videoUrl;

    @Column(name = "orden", nullable = false)
    private int orden;

    @Column(name = "activo", nullable = false)
    private boolean activo;

    protected MicroServicio() {
    }

    public MicroServicio(String nombre, String descripcion, String videoUrl, int orden, boolean activo) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.videoUrl = videoUrl;
        this.orden = orden;
        this.activo = activo;
    }

    public void actualizar(String nombre, String descripcion, String videoUrl, int orden, boolean activo) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.videoUrl = videoUrl;
        this.orden = orden;
        this.activo = activo;
    }

    public void desactivar() {
        this.activo = false;
    }

    public UUID getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public int getOrden() {
        return orden;
    }

    public boolean isActivo() {
        return activo;
    }
}
