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

    public void comprobar(String clave) {
        Intento intento = intentos.get(clave);
        if (intento == null) {
            return;
        }
        Instant ahora = reloj.instant();
        if (intento.bloqueadoHasta() != null && ahora.isBefore(intento.bloqueadoHasta())) {
            throw new LockedException("Acceso bloqueado temporalmente");
        }
        if (intento.bloqueadoHasta() != null) {
            intentos.remove(clave, intento);
        }
    }

    public void registrarFallo(String clave) {
        Instant ahora = reloj.instant();
        intentos.compute(clave, (k, actual) -> {
            Intento base = actual;
            if (base == null || (base.bloqueadoHasta() != null && !ahora.isBefore(base.bloqueadoHasta()))) {
                base = new Intento(0, null);
            }
            int fallos = base.fallos() + 1;
            Instant bloqueadoHasta = fallos >= maximo ? ahora.plus(ventana) : null;
            return new Intento(fallos, bloqueadoHasta);
        });
        Intento actual = intentos.get(clave);
        if (actual != null && actual.bloqueadoHasta() != null) {
            throw new LockedException("Acceso bloqueado temporalmente");
        }
    }

    public void registrarExito(String clave) {
        intentos.remove(clave);
    }

    public void limpiar() {
        intentos.clear();
    }

    private record Intento(int fallos, Instant bloqueadoHasta) {
    }
}