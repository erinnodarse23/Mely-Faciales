package com.melyfaciales.infrastructure.security;

import java.net.URI;
import java.util.Locale;

public final class DestinoVolver {

    private DestinoVolver() {
    }

    public static String desdeParametro(String valor) {
        return desdeParametro(valor, "");
    }

    public static String desdeParametro(String valor, String contextPath) {
        if (valor == null || valor.isBlank() || !valor.startsWith("/") || valor.startsWith("//")) {
            return "/";
        }
        return desdeUri(valor, contextPath);
    }

    public static String desdeReferer(String valor) {
        return desdeReferer(valor, "");
    }

    public static String desdeReferer(String valor, String contextPath) {
        if (valor == null || valor.isBlank()) {
            return "/";
        }
        return desdeUri(valor, contextPath);
    }

    private static String desdeUri(String valor, String contextPath) {
        try {
            URI uri = URI.create(valor.trim());
            String ruta = uri.getRawPath();
            if (ruta == null || ruta.isBlank()) {
                return "/";
            }
            StringBuilder destino = new StringBuilder(ruta);
            if (uri.getRawQuery() != null && !uri.getRawQuery().isBlank()) {
                destino.append('?').append(uri.getRawQuery());
            }
            String candidato = sinContexto(destino.toString(), contextPath);
            if (!candidato.startsWith("/") || candidato.startsWith("//")) {
                return "/";
            }
            if (candidato.contains("\r") || candidato.contains("\n") || candidato.contains("\\")) {
                return "/";
            }
            String minusculas = candidato.toLowerCase(Locale.ROOT);
            if (minusculas.contains("%0d") || minusculas.contains("%0a") || minusculas.contains("%5c")) {
                return "/";
            }
            if (candidato.equals("/acceso") || candidato.startsWith("/acceso?") || candidato.equals("/salir")) {
                return "/";
            }
            return candidato;
        } catch (IllegalArgumentException e) {
            return "/";
        }
    }

    private static String sinContexto(String candidato, String contextPath) {
        if (contextPath == null || contextPath.isBlank() || "/".equals(contextPath)) {
            return candidato;
        }
        String prefijo = contextPath.startsWith("/") ? contextPath : "/" + contextPath;
        if (candidato.equals(prefijo)) {
            return "/";
        }
        if (candidato.startsWith(prefijo + "/")) {
            return candidato.substring(prefijo.length());
        }
        if (candidato.startsWith(prefijo + "?")) {
            return candidato.substring(prefijo.length());
        }
        return candidato;
    }
}
