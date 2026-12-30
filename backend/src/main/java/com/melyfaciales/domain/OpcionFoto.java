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
@Table(name = "opcion_fotos")
public class OpcionFoto {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "opcion_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_opcion_fotos_opcion"))
    private ServicioOpcion opcion;

    @Column(name = "url", columnDefinition = "TEXT", nullable = false)
    private String url;

    @Column(name = "orden", nullable = false)
    private int orden;

    protected OpcionFoto() {
    }

    public OpcionFoto(String url, int orden) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("La URL de la foto es obligatoria");
        }
        if (orden < 0) {
            throw new IllegalArgumentException("El orden de la foto no puede ser negativo");
        }
        this.url = url;
        this.orden = orden;
    }

    void setOpcion(ServicioOpcion opcion) {
        this.opcion = opcion;
    }

    public UUID getId() {
        return id;
    }

    public ServicioOpcion getOpcion() {
        return opcion;
    }

    public String getUrl() {
        return url;
    }

    public int getOrden() {
        return orden;
    }
}
