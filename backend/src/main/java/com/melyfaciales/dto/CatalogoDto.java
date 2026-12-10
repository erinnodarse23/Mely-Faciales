package com.melyfaciales.dto;

import java.util.List;

public record CatalogoDto(SobreMiDto sobreMi, List<ServicioResumenDto> servicios, List<MicroServicioDto> tratamientos) {
}
