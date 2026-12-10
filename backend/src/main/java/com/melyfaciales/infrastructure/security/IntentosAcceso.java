package com.melyfaciales.infrastructure.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.LockedException;
import org.springframework.stereotype.Component;

@Component
public class IntentosAcceso {

    private final int maximo;
    private final Duration ventana;
    private final Clock reloj;
    private final Map<String, Intento> intentos = new ConcurrentHashMap<>();

    public IntentosAcceso(
            @Value("${mely.auth.intentos.maximo:5}") int maximo,
            @Value("${mely.auth.intentos.minutos:15}") long minutos,
            Clock reloj) {
        this.maximo = maximo;
        this.ventana = Duration.ofMinutes(minutos);
        this.reloj = reloj;
    }

    public void comprobar(String ip) {
        Intento intento = intentos.get(ip);
        if (intento == null) {
            return;
        }
        Instant ahora = reloj.instant();
        if (estaBloqueado(intento, ahora)) {
            throw new LockedException("Acceso bloqueado temporalmente");
        }
        if (intento.bloqueadoHasta() != null || ventanaExpirada(intento, ahora)) {
            intentos.remove(ip, intento);
        }
    }

    public void registrarFallo(String ip) {
        Instant ahora = reloj.instant();
        Intento actual = intentos.compute(ip, (k, existente) -> {
            Intento base = (existente == null || vencido(existente, ahora) || ventanaExpirada(existente, ahora))
                    ? new Intento(0, null, ahora)
                    : existente;
            int fallos = base.fallos() + 1;
            Instant bloqueadoHasta = fallos >= maximo ? ahora.plus(ventana) : null;
            return new Intento(fallos, bloqueadoHasta, ahora);
        });
        if (actual.bloqueadoHasta() != null) {
            throw new LockedException("Acceso bloqueado temporalmente");
        }
    }

    public void registrarExito(String ip) {
        intentos.remove(ip);
    }

    public void limpiar() {
        intentos.clear();
    }

    private static boolean estaBloqueado(Intento intento, Instant ahora) {
        return intento.bloqueadoHasta() != null && ahora.isBefore(intento.bloqueadoHasta());
    }

    private static boolean vencido(Intento intento, Instant ahora) {
        return intento.bloqueadoHasta() != null && !ahora.isBefore(intento.bloqueadoHasta());
    }

    private boolean ventanaExpirada(Intento intento, Instant ahora) {
        return intento.bloqueadoHasta() == null && intento.ultimoFallo() != null
                && intento.ultimoFallo().plus(ventana).isBefore(ahora);
    }

    private record Intento(int fallos, Instant bloqueadoHasta, Instant ultimoFallo) {
    }
}
