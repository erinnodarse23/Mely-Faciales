package com.melyfaciales.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "sobre_mi")
public class SobreMi {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "direccion", columnDefinition = "TEXT", nullable = false)
    private String direccion;

    @Column(name = "frase", columnDefinition = "TEXT", nullable = false)
    private String frase;

    @Column(name = "foto_url", columnDefinition = "TEXT")
    private String fotoUrl;

    protected SobreMi() {
    }

    public SobreMi(String direccion, String frase, String fotoUrl) {
        this.direccion = direccion;
        this.frase = frase;
        this.fotoUrl = fotoUrl;
    }

    public void actualizar(String direccion, String frase, String fotoUrl) {
        this.direccion = direccion;
        this.frase = frase;
        this.fotoUrl = fotoUrl;
    }

    public UUID getId() {
        return id;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getFrase() {
        return frase;
    }

    public String getFotoUrl() {
        return fotoUrl;
    }
}
