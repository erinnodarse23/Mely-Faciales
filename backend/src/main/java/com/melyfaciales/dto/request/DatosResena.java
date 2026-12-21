package com.melyfaciales.dto.request;

import java.util.List;
import java.util.UUID;

public interface DatosResena {

    String nombreClienta();

    String apellidoCliente();

    List<UUID> servicioIds();

    List<UUID> opcionIds();

    int valoracion();

    String comentario();
}
