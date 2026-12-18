package com.melyfaciales.domain;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class ResenaServicioId implements Serializable {

    private UUID resena;
    private UUID servicio;

    public ResenaServicioId() {
    }

    public ResenaServicioId(UUID resena, UUID servicio) {
        this.resena = resena;
        this.servicio = servicio;
    }

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (!(objeto instanceof ResenaServicioId otro)) {
            return false;
        }
        return Objects.equals(resena, otro.resena) && Objects.equals(servicio, otro.servicio);
    }

    @Override
    public int hashCode() {
        return Objects.hash(resena, servicio);
    }
}
