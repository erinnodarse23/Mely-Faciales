package com.melyfaciales.domain;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class ResenaOpcionId implements Serializable {

    private UUID resena;
    private UUID opcion;

    public ResenaOpcionId() {
    }

    public ResenaOpcionId(UUID resena, UUID opcion) {
        this.resena = resena;
        this.opcion = opcion;
    }

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (!(objeto instanceof ResenaOpcionId otro)) {
            return false;
        }
        return Objects.equals(resena, otro.resena) && Objects.equals(opcion, otro.opcion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(resena, opcion);
    }
}
