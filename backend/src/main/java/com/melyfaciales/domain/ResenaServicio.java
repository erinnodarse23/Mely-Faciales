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
@Table(name = "resena_servicios")
@IdClass(ResenaServicioId.class)
public class ResenaServicio {

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resena_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_resena_servicios_resena"))
    private Resena resena;

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "servicio_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_resena_servicios_servicio"))
    private Servicio servicio;

    protected ResenaServicio() {
    }

    public ResenaServicio(Resena resena, Servicio servicio) {
        this.resena = resena;
        this.servicio = servicio;
    }

    public Resena getResena() {
        return resena;
    }

    public Servicio getServicio() {
        return servicio;
    }

    public UUID getServicioId() {
        return servicio.getId();
    }
}
