package com.melyfaciales.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "resultado_sesiones")
public class ResultadoSesion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "caso_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_resultado_sesiones_caso"))
    private ResultadoCaso caso;

    @Column(name = "descripcion", columnDefinition = "TEXT", nullable = false)
    private String descripcion;

    @Column(name = "foto_url", columnDefinition = "TEXT", nullable = false)
    private String fotoUrl;

    @Column(name = "orden", nullable = false)
    private int orden;

    protected ResultadoSesion() {
    }

    public ResultadoSesion(String descripcion, String fotoUrl, int orden) {
        validar(descripcion, fotoUrl, orden);
        this.descripcion = descripcion;
        this.fotoUrl = fotoUrl;
        this.orden = orden;
    }

    public void actualizar(String descripcion, String fotoUrl, int orden) {
        validar(descripcion, fotoUrl, orden);
        this.descripcion = descripcion;
        this.fotoUrl = fotoUrl;
        this.orden = orden;
    }

    private void validar(String descripcion, String fotoUrl, int orden) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción de la sesión es obligatoria");
        }
        if (fotoUrl == null || fotoUrl.isBlank()) {
            throw new IllegalArgumentException("La foto de la sesión es obligatoria");
        }
        if (orden < 0) {
            throw new IllegalArgumentException("El orden de la sesión no puede ser negativo");
        }
    }

    void setCaso(ResultadoCaso caso) {
        this.caso = caso;
    }

    public UUID getId() {
        return id;
    }

    public ResultadoCaso getCaso() {
        return caso;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getFotoUrl() {
        return fotoUrl;
    }

    public int getOrden() {
        return orden;
    }
}
