package com.melyfaciales.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "resena_huellas_bloqueadas")
public class ResenaHuellaBloqueada {

    @Id
    @Column(name = "huella_persona", length = 64)
    private String huellaPersona;

    @Column(name = "creado_en")
    private Instant creadoEn;

    protected ResenaHuellaBloqueada() {
    }

    public ResenaHuellaBloqueada(String huellaPersona, Instant creadoEn) {
        this.huellaPersona = huellaPersona;
        this.creadoEn = creadoEn;
    }

    public String getHuellaPersona() {
        return huellaPersona;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }
}
