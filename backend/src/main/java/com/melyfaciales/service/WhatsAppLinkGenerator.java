package com.melyfaciales.service;

import com.melyfaciales.domain.Servicio;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class WhatsAppLinkGenerator implements GeneradorEnlacesWhatsApp {

    private static final int MIN_DIGITOS = 8;
    private static final int MAX_DIGITOS = 15;

    private final String numero;

    public WhatsAppLinkGenerator(@Value("${mely.whatsapp.numero:}") String numero) {
        this.numero = normalizar(numero);
    }

    @Override
    public String construir(Servicio servicio) {
        if (servicio == null) {
            throw new IllegalArgumentException("El servicio es obligatorio");
        }
        String nombre = servicio.getNombre();
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del servicio es obligatorio");
        }
        if (numero.isBlank()) {
            throw new IllegalStateException("El número de WhatsApp no está configurado");
        }
        String mensaje = "Hola Mely, quiero información sobre " + nombre + ".";
        return "https://wa.me/" + numero + "?text=" + URLEncoder.encode(mensaje, StandardCharsets.UTF_8);
    }

    private static String normalizar(String numero) {
        if (numero == null) {
            return "";
        }
        String digitos = numero.replaceAll("\\D", "");
        if (digitos.startsWith("00")) {
            digitos = digitos.substring(2);
        }
        if (digitos.length() < MIN_DIGITOS || digitos.length() > MAX_DIGITOS) {
            return "";
        }
        return digitos;
    }
}
