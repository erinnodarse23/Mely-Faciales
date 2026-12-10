package com.melyfaciales.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.melyfaciales.domain.EstadoResena;
import com.melyfaciales.domain.MicroServicio;
import com.melyfaciales.domain.Resena;
import com.melyfaciales.domain.Servicio;
import com.melyfaciales.domain.SobreMi;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class CatalogoRepositorioTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private ServicioRepository servicios;

    @Autowired
    private MicroServicioRepository microservicios;

    @Autowired
    private SobreMiRepository sobreMi;

    @Autowired
    private ResenaRepository resenas;

    @Test
    void listaMicroserviciosActivosPorOrden() {
        em.persistAndFlush(new MicroServicio("B", "d", "v", 2, true));
        em.persistAndFlush(new MicroServicio("A", "d", "v", 1, true));
        em.persistAndFlush(new MicroServicio("X", "d", "v", 0, false));

        List<MicroServicio> activos = microservicios.findByActivoTrueOrderByOrdenAsc();

        assertEquals(List.of("A", "B"), activos.stream().map(MicroServicio::getNombre).toList());
    }

    @Test
    void servicioCargaMicroserviciosPorRelacionNMA() {
        MicroServicio m = em.persistAndFlush(new MicroServicio("Limpieza", "d", "v", 1, true));
        Servicio s = new Servicio("Facial", "desc", null, new BigDecimal("10.00"), true);
        s.getMicroservicios().add(m);
        em.persistAndFlush(s);
        em.clear();

        Servicio encontrado = servicios.findById(s.getId()).orElseThrow();
        assertEquals(1, encontrado.getMicroservicios().size());
    }

    @Test
    void obtieneSobreMiYPrecioServicio() {
        em.persistAndFlush(new SobreMi("Dir", "Frase", null));
        Servicio s = em.persistAndFlush(new Servicio("Facial", "d", null, new BigDecimal("30.00"), true));
        em.clear();

        assertTrue(sobreMi.findFirstByOrderByIdAsc().isPresent());
        assertEquals(new BigDecimal("30.00"), servicios.findById(s.getId()).orElseThrow().getPrecio());
    }

    @Test
    void listaResenasPublicadasPorFechaDesc() {
        Servicio s = em.persistAndFlush(new Servicio("Facial", "d", null, null, true));
        Resena vieja = new Resena(s, "A", 5, "c", null, EstadoResena.PUBLICADA);
        Resena nueva = new Resena(s, "B", 4, "c", null, EstadoResena.PUBLICADA);
        setFecha(vieja, Instant.parse("2026-12-01T10:00:00Z"));
        setFecha(nueva, Instant.parse("2026-12-02T10:00:00Z"));
        em.persist(vieja);
        em.persist(nueva);
        em.flush();
        em.clear();

        List<Resena> list = resenas.findByEstadoOrderByFechaDescIdDesc(EstadoResena.PUBLICADA);
        assertEquals(List.of("B", "A"), list.stream().map(Resena::getNombreClienta).toList());
    }

    @Test
    void sobreMiVacioYPrecioNuloSonValidos() {
        Servicio s = em.persistAndFlush(new Servicio("Facial", "d", null, null, true));
        em.clear();

        assertTrue(sobreMi.findFirstByOrderByIdAsc().isEmpty());
        assertNull(servicios.findById(s.getId()).orElseThrow().getPrecio());
    }

    private void setFecha(Resena resena, Instant fecha) {
        try {
            java.lang.reflect.Field f = Resena.class.getDeclaredField("fecha");
            f.setAccessible(true);
            f.set(resena, fecha);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
