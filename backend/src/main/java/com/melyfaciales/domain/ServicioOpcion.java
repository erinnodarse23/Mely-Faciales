package com.melyfaciales.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "servicio_opciones")
public class ServicioOpcion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "servicio_id", nullable = false)
    private Servicio servicio;

    @Column(name = "nombre", length = 120, nullable = false)
    private String nombre;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "incluye", columnDefinition = "TEXT")
    private String incluye;

    @Column(name = "orden", nullable = false)
    private int orden;

    @Column(name = "activo", nullable = false)
    private boolean activo;

    protected ServicioOpcion() {
    }

    public ServicioOpcion(String nombre, String descripcion, String incluye, int orden, boolean activo) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.incluye = incluye;
        this.orden = orden;
        this.activo = activo;
    }

    void setServicio(Servicio servicio) {
        this.servicio = servicio;
    }

    public void actualizar(String nombre, String descripcion, String incluye, int orden, boolean activo) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.incluye = incluye;
        this.orden = orden;
        this.activo = activo;
    }

    public UUID getId() {
        return id;
    }

    public Servicio getServicio() {
        return servicio;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getIncluye() {
        return incluye;
    }

    public int getOrden() {
        return orden;
    }

    public boolean isActivo() {
        return activo;
    }
}
