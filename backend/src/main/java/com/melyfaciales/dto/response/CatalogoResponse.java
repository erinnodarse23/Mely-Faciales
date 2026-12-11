package com.melyfaciales.dto.response;

import java.util.List;

public record CatalogoResponse(SobreMiResponse sobreMi, List<ServicioResumenResponse> servicios, List<MicroServicioResponse> tratamientos) {
}