package com.melyfaciales.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.melyfaciales.domain.EstadoResena;
import com.melyfaciales.domain.Resena;
import com.melyfaciales.domain.ResenaFoto;
import com.melyfaciales.domain.Servicio;
import com.melyfaciales.domain.ServicioOpcion;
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
    private SobreMiRepository sobreMi;

    @Autowired
    private ResenaRepository resenas;

    @Test
    void listaServiciosActivosPorOrden() {
        em.persistAndFlush(new Servicio("B", "d", null, null, null, null, 2, true));
        em.persistAndFlush(new Servicio("A", "d", null, null, null, null, 1, true));
        em.persistAndFlush(new Servicio("X", "d", null, null, null, null, 0, false));

        List<Servicio> activos = servicios.findByActivoTrueOrderByOrdenAsc();

        assertEquals(List.of("A", "B"), activos.stream().map(Servicio::getNombre).toList());
    }

    @Test
    void servicioCargaOpcionesPorRelacionUnoAMuchos() {
        Servicio s = new Servicio("Facial", "desc", null, null, null, null, 1, true);
        s.agregarOpcion(new ServicioOpcion("Limpieza", "d", "i", 1, true));
        em.persistAndFlush(s);
        em.clear();

        Servicio encontrado = servicios.findById(s.getId()).orElseThrow();
        assertEquals(1, encontrado.getOpciones().size());
        assertEquals("Limpieza", encontrado.getOpciones().getFirst().getNombre());
    }

    @Test
    void obtieneSobreMiYPrecioServicio() {
        em.persistAndFlush(new SobreMi("Dir", "Frase", null));
        Servicio s = em.persistAndFlush(new Servicio("Facial", "d", null, null, null, new BigDecimal("30.00"), 0, true));
        em.clear();

        assertTrue(sobreMi.findFirstByOrderByIdAsc().isPresent());
        assertEquals(new BigDecimal("30.00"), servicios.findById(s.getId()).orElseThrow().getPrecio());
    }

    @Test
    void listaResenasPublicadasPorFechaDesc() {
        Servicio s = em.persistAndFlush(new Servicio("Facial", "d", null, null, null, null, 0, true));
        Resena vieja = new Resena(s, "A", "Uno", 5, "c", EstadoResena.PUBLICADA);
        Resena nueva = new Resena(s, "B", "Dos", 4, "c", EstadoResena.PUBLICADA);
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
    void listaResenasConTresFotosYSinDuplicados() {
        Servicio facial = new Servicio("Facial", "d", null, null, null, null, 0, true);
        Servicio masajes = new Servicio("Masajes", "d", null, null, null, null, 1, true);
        ServicioOpcion opcion = new ServicioOpcion("Manual", null, null, 0, true);
        masajes.agregarOpcion(opcion);
        em.persist(facial);
        em.persist(masajes);
        em.flush();

        Resena resena = new Resena(masajes, "Ana", "Ruiz", 5, "Excelente", EstadoResena.PUBLICADA);
        resena.agregarServicio(facial);
        resena.agregarServicio(masajes);
        resena.agregarOpcion(opcion);
        resena.agregarFoto(new ResenaFoto("/media/fotos/1.png", 0));
        resena.agregarFoto(new ResenaFoto("/media/fotos/2.png", 1));
        resena.agregarFoto(new ResenaFoto("/media/fotos/3.png", 2));
        em.persist(resena);
        em.flush();
        em.clear();

        List<Resena> list = resenas.findByEstadoOrderByFechaDescIdDesc(EstadoResena.PUBLICADA);

        assertEquals(1, list.size());
        Resena encontrada = list.getFirst();
        assertEquals(List.of("/media/fotos/1.png", "/media/fotos/2.png", "/media/fotos/3.png"),
                encontrada.getFotoUrls());
        assertEquals(List.of("Facial", "Masajes"), encontrada.getServicios());
        assertEquals(List.of("Manual"), encontrada.getOpciones());
    }

    @Test
    void sobreMiVacioYPrecioNuloSonValidos() {
        Servicio s = em.persistAndFlush(new Servicio("Facial", "d", null, null, null, null, 0, true));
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
