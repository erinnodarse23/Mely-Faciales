package com.melyfaciales.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "resena_opciones")
@IdClass(ResenaOpcionId.class)
public class ResenaOpcion {

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resena_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_resena_opciones_resena"))
    private Resena resena;

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "opcion_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_resena_opciones_opcion"))
    private ServicioOpcion opcion;

    protected ResenaOpcion() {
    }

    public ResenaOpcion(Resena resena, ServicioOpcion opcion) {
        this.resena = resena;
        this.opcion = opcion;
    }

    public Resena getResena() {
        return resena;
    }

    public ServicioOpcion getOpcion() {
        return opcion;
    }

    public UUID getOpcionId() {
        return opcion.getId();
    }
}
