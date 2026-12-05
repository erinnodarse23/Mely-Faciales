package com.melyfaciales.service;

import com.melyfaciales.domain.Servicio;

/**
 * Genera el enlace deep link de WhatsApp con mensaje contextual por servicio.
 */
public interface GeneradorEnlacesWhatsApp {

    String construir(Servicio servicio);
}
