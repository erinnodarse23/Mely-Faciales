package com.melyfaciales.repository;

import com.melyfaciales.domain.Administradora;
import com.melyfaciales.domain.EstadoResena;
import com.melyfaciales.domain.Publicacion;
import com.melyfaciales.domain.Resena;
import com.melyfaciales.domain.Rol;
import com.melyfaciales.domain.Servicio;
import com.melyfaciales.domain.TipoPublicacion;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class RepositoriosTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ServicioRepository servicios;

    @Autowired
    private PublicacionRepository publicaciones;

    @Autowired
    private ResenaRepository resenas;

    @Autowired
    private AdministradoraRepository administradoras;

    private Servicio servicio(String nombre, boolean activo) {
        return em.persistAndFlush(new Servicio(nombre, "Descripcion", null, null, activo));
    }

    private void setFecha(Resena resena, java.time.Instant fecha) {
        try {
            java.lang.reflect.Field f = Resena.class.getDeclaredField("fecha");
            f.setAccessible(true);
            f.set(resena, fecha);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void saveAndFindServicioGeneratesUuid() {
        Servicio guardado = servicio("Limpieza facial", true);
        em.clear();

        Optional<Servicio> encontrado = servicios.findById(guardado.getId());

        assertTrue(encontrado.isPresent());
        assertNotNull(encontrado.orElseThrow().getId());
        assertEquals("Limpieza facial", encontrado.orElseThrow().getNombre());
        assertTrue(encontrado.orElseThrow().isActivo());
    }

    @Test
    void findByActivoTrueReturnsOnlyActiveServicios() {
        servicio("Activo uno", true);
        servicio("Activo dos", true);
        servicio("Inactivo", false);
        em.flush();
        em.clear();

        List<Servicio> activos = servicios.findByActivoTrueOrderByOrdenAsc();

        assertEquals(2, activos.size());
        assertTrue(activos.stream().allMatch(Servicio::isActivo));
    }

    @Test
    void deletingServicioCascadesPublicaciones() {
        Servicio servicio = servicio("Facial", true);
        Publicacion publicacion = publicaciones.saveAndFlush(
                new Publicacion(servicio, TipoPublicacion.VIDEO, "videos/clip", "Detalle"));
        UUID idPublicacion = publicacion.getId();
        em.clear();

        servicios.deleteById(servicio.getId());
        servicios.flush();
        em.clear();

        assertTrue(publicaciones.findById(idPublicacion).isEmpty());
    }

    @Test
    void findByServicioIdReturnsOnlyThatServicio() {
        Servicio uno = servicio("Uno", true);
        Servicio dos = servicio("Dos", true);
        publicaciones.saveAndFlush(new Publicacion(uno, TipoPublicacion.FOTO, "fotos/uno.jpg", "Uno"));
        publicaciones.saveAndFlush(new Publicacion(dos, TipoPublicacion.FOTO, "fotos/dos.jpg", "Dos"));
        em.clear();

        List<Publicacion> deUno = publicaciones.findByServicioIdOrderByIdAsc(uno.getId());

        assertEquals(1, deUno.size());
        assertEquals("fotos/uno.jpg", deUno.get(0).getUrl());
    }

    @Test
    void deletingServicioWithResenasIsRejected() {
        Servicio conResenas = servicio("Con resenas", true);
        resenas.saveAndFlush(new Resena(conResenas, "Clienta", "Ruiz", 4,
                "Comentario", EstadoResena.PUBLICADA));
        em.clear();

        assertThrows(DataIntegrityViolationException.class, () -> {
            servicios.deleteById(conResenas.getId());
            servicios.flush();
        });
    }

    @Test
    void valoracionOneAndFiveAreAccepted() {
        Servicio servicio = servicio("Facial", true);

        Resena unaEstrella = resenas.saveAndFlush(
                new Resena(servicio, "Clienta A", "Ruiz", 1, "Comentario", EstadoResena.PUBLICADA));
        Resena cincoEstrellas = resenas.saveAndFlush(
                new Resena(servicio, "Clienta B", "Ruiz", 5, "Comentario", EstadoResena.PUBLICADA));

        assertEquals(1, unaEstrella.getValoracion());
        assertEquals(5, cincoEstrellas.getValoracion());
    }

    @Test
    void valoracionZeroIsRejected() {
        Servicio servicio = servicio("Facial", true);
        Resena resena = new Resena(servicio, "Clienta", "Ruiz", 0, "Comentario", EstadoResena.PUBLICADA);

        assertThrows(DataIntegrityViolationException.class, () -> resenas.saveAndFlush(resena));
    }

    @Test
    void valoracionSixIsRejected() {
        Servicio servicio = servicio("Facial", true);
        Resena resena = new Resena(servicio, "Clienta", "Ruiz", 6, "Comentario", EstadoResena.PUBLICADA);

        assertThrows(DataIntegrityViolationException.class, () -> resenas.saveAndFlush(resena));
    }

    @Test
    void estadoDifferentFromPublicadaIsRejected() {
        Servicio servicio = servicio("Facial", true);

        assertThrows(DataIntegrityViolationException.class, () -> jdbcTemplate.update(
                "insert into resenas (id, servicio_id, nombre_clienta, apellido_clienta, valoracion, comentario, estado) "
                        + "values (?, ?, 'Clienta', 'Ruiz', 4, 'Comentario', 'PENDIENTE')",
                UUID.randomUUID(), servicio.getId()));
    }

    @Test
    void resenaWithMissingServicioIsRejected() {
        assertThrows(DataIntegrityViolationException.class, () -> jdbcTemplate.update(
                "insert into resenas (id, servicio_id, nombre_clienta, apellido_clienta, valoracion, comentario, estado) "
                        + "values (?, ?, 'Clienta', 'Ruiz', 4, 'Comentario', 'PUBLICADA')",
                UUID.randomUUID(), UUID.randomUUID()));
    }

    @Test
    void duplicateUsuarioIsRejected() {
        administradoras.saveAndFlush(new Administradora("mely", "Mely", Rol.ADMIN));
        Administradora repetida = new Administradora("mely", "Otra", Rol.ADMIN);

        assertThrows(DataIntegrityViolationException.class, () -> administradoras.saveAndFlush(repetida));
    }

    @Test
    void findByUsuarioAndFindResenasPublicadasOrdenadasPorFecha() {
        Servicio servicio = servicio("Facial", true);
        Resena a = new Resena(servicio, "A", "Uno", 3, "c", EstadoResena.PUBLICADA);
        Resena b = new Resena(servicio, "B", "Dos", 4, "c", EstadoResena.PUBLICADA);
        Resena c = new Resena(servicio, "C", "Tres", 5, "c", EstadoResena.PUBLICADA);
        setFecha(a, java.time.Instant.parse("2026-12-01T10:00:00Z"));
        setFecha(b, java.time.Instant.parse("2026-12-03T10:00:00Z"));
        setFecha(c, java.time.Instant.parse("2026-12-02T10:00:00Z"));
        resenas.saveAndFlush(a);
        resenas.saveAndFlush(b);
        resenas.saveAndFlush(c);
        administradoras.saveAndFlush(new Administradora("mely", "Mely", Rol.ADMIN));
        em.flush();
        em.clear();

        assertTrue(administradoras.findByUsuario("mely").isPresent());
        assertEquals("Mely", administradoras.findByUsuario("mely").orElseThrow().getNombre());
        assertTrue(administradoras.findByUsuario("inexistente").isEmpty());

        List<String> nombres = resenas.findByEstadoOrderByFechaDescIdDesc(EstadoResena.PUBLICADA).stream()
                .map(Resena::getNombreClienta)
                .toList();

        assertEquals(List.of("B", "C", "A"), nombres);
    }
}
