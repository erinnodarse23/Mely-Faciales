package com.melyfaciales.infrastructure.security;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.LockedException;

class IntentosAccesoTest {

    @Test
    void permiteIntentosBajoElLimite() {
        IntentosAcceso intentos = new IntentosAcceso(3, 15, Clock.systemUTC());

        intentos.registrarFallo("ip-1");
        intentos.registrarFallo("ip-1");

        assertDoesNotThrow(() -> intentos.comprobar("ip-1"));
    }

    @Test
    void bloqueaAlAlcanzarElMaximo() {
        IntentosAcceso intentos = new IntentosAcceso(3, 15, Clock.systemUTC());

        intentos.registrarFallo("ip-2");
        intentos.registrarFallo("ip-2");

        assertThrows(LockedException.class, () -> intentos.registrarFallo("ip-2"));
        assertThrows(LockedException.class, () -> intentos.comprobar("ip-2"));
    }

    @Test
    void reiniciaElBloqueoAlVencerLaVentana() {
        RelojMutable reloj = new RelojMutable(Instant.parse("2026-12-10T10:00:00Z"));
        IntentosAcceso intentos = new IntentosAcceso(3, 15, reloj);

        intentos.registrarFallo("ip-3");
        intentos.registrarFallo("ip-3");
        assertThrows(LockedException.class, () -> intentos.registrarFallo("ip-3"));

        reloj.adelantarMinutos(16);

        assertDoesNotThrow(() -> intentos.comprobar("ip-3"));
        assertDoesNotThrow(() -> intentos.registrarFallo("ip-3"));
    }

    @Test
    void ventanaExpiraFallosSinBloqueo() {
        RelojMutable reloj = new RelojMutable(Instant.parse("2026-12-10T10:00:00Z"));
        IntentosAcceso intentos = new IntentosAcceso(3, 15, reloj);

        intentos.registrarFallo("ip-4");
        intentos.registrarFallo("ip-4");

        reloj.adelantarMinutos(16);

        assertDoesNotThrow(() -> intentos.comprobar("ip-4"));
        assertDoesNotThrow(() -> intentos.registrarFallo("ip-4"));
    }

    private static final class RelojMutable extends Clock {
        private Instant actual;

        private RelojMutable(Instant inicial) {
            this.actual = inicial;
        }

        void adelantarMinutos(long minutos) {
            this.actual = this.actual.plusSeconds(minutos * 60);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return actual;
        }
    }
}
