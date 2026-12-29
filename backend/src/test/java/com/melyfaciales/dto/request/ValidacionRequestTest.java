package com.melyfaciales.dto.request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ValidacionRequestTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void resenaNombreConNumerosEsInvalido() {
        CrearResenaRequest req = new CrearResenaRequest("Ana2", "Ruiz", List.of(UUID.randomUUID()), List.of(),
                5, "Excelente", "");
        assertTrue(tieneViolacion(req, "nombreClienta"));
    }

    @Test
    void resenaApellidosConSimbolosEsInvalido() {
        CrearResenaRequest req = new CrearResenaRequest("Ana", "Ruiz@", List.of(UUID.randomUUID()), List.of(),
                5, "Excelente", "");
        assertTrue(tieneViolacion(req, "apellidoCliente"));
    }

    @Test
    void resenaNombresConAcentosApostrofeYGuionSonValidos() {
        CrearResenaRequest req = new CrearResenaRequest("María-José", "O'Connor D'Ávila", List.of(UUID.randomUUID()), List.of(),
                5, "Excelente", "");
        assertFalse(tieneViolacion(req, "nombreClienta"));
        assertFalse(tieneViolacion(req, "apellidoCliente"));
    }

    @Test
    void resenaNombreMuyCortoEsInvalido() {
        CrearResenaRequest req = new CrearResenaRequest("A", "Ruiz", List.of(UUID.randomUUID()), List.of(),
                5, "Excelente", "");
        assertTrue(tieneViolacion(req, "nombreClienta"));
    }

    @Test
    void servicioNombreConNumerosEsInvalido() {
        ServicioRequest req = new ServicioRequest("Facial 2", "d", "i", new BigDecimal("10.00"), 0, true, List.of());
        assertTrue(tieneViolacion(req, "nombre"));
    }

    @Test
    void servicioNombreMuyCortoEsInvalido() {
        ServicioRequest req = new ServicioRequest("F", "d", "i", new BigDecimal("10.00"), 0, true, List.of());
        assertTrue(tieneViolacion(req, "nombre"));
    }

    @Test
    void servicioNombreConAcentosYApostrofeEsValido() {
        ServicioRequest req = new ServicioRequest("Limpieza facial María-José", "d", "i", new BigDecimal("10.00"), 0, true, List.of());
        assertFalse(tieneViolacion(req, "nombre"));
    }

    @Test
    void opcionNulaEnListaEsInvalida() {
        List<OpcionRequest> opciones = new ArrayList<>();
        opciones.add(null);
        ServicioRequest req = new ServicioRequest("Facial", "d", "i", new BigDecimal("10.00"), 0, true, opciones);
        assertTrue(validator.validate(req).stream().anyMatch(v -> v.getPropertyPath().toString().contains("opciones")));
    }

    @Test
    void demasiadasOpcionesEsInvalido() {
        List<OpcionRequest> opciones = new ArrayList<>();
        for (int i = 0; i < 51; i++) {
            opciones.add(new OpcionRequest(null, "Opcion " + i, "d", "i", i, true));
        }
        ServicioRequest req = new ServicioRequest("Facial", "d", "i", new BigDecimal("10.00"), 0, true, opciones);
        assertTrue(tieneViolacion(req, "opciones"));
    }

    @Test
    void precioNegativoEsInvalido() {
        ServicioRequest req = new ServicioRequest("Facial", "d", "i", new BigDecimal("-1.00"), 0, true, List.of());
        assertTrue(tieneViolacion(req, "precio"));
    }

    @Test
    void precioConDemasiadosDigitosEsInvalido() {
        ServicioRequest req = new ServicioRequest("Facial", "d", "i", new BigDecimal("123456789.00"), 0, true, List.of());
        assertTrue(tieneViolacion(req, "precio"));
    }

    @Test
    void ordenFueraDeRangoEsInvalido() {
        ServicioRequest req = new ServicioRequest("Facial", "d", "i", new BigDecimal("10.00"), 10000, true, List.of());
        assertTrue(tieneViolacion(req, "orden"));
    }

    @Test
    void opcionNombreConSimboloEsInvalido() {
        OpcionRequest req = new OpcionRequest(null, "Manual!", "d", "i", 0, true);
        assertTrue(tieneViolacion(req, "nombre"));
    }

    @Test
    void opcionNombreMuyCortoEsInvalido() {
        OpcionRequest req = new OpcionRequest(null, "M", "d", "i", 0, true);
        assertTrue(tieneViolacion(req, "nombre"));
    }

    @Test
    void opcionOrdenFueraDeRangoEsInvalido() {
        OpcionRequest req = new OpcionRequest(null, "Manual", "d", "i", -1, true);
        assertTrue(tieneViolacion(req, "orden"));
    }

    @Test
    void servicioConIncluyeYOpcionActivaEsInvalido() {
        ServicioRequest req = new ServicioRequest("Facial", "d", "Vapor",
                new BigDecimal("10.00"), 0, true,
                List.of(new OpcionRequest(null, "Manual", "d", "i", 0, true)));
        assertTrue(tieneViolacionConMensaje(req, "tipoExclusivo",
                "El servicio puede tener incluye o opciones, no ambos"));
    }

    @Test
    void servicioConIncluyeYOpcionConActivoNuloEsInvalido() {
        ServicioRequest req = new ServicioRequest("Facial", "d", "Vapor",
                new BigDecimal("10.00"), 0, true,
                List.of(new OpcionRequest(null, "Manual", "d", "i", 0, null)));
        assertTrue(tieneViolacionConMensaje(req, "tipoExclusivo",
                "El servicio puede tener incluye o opciones, no ambos"));
    }

    @Test
    void servicioConIncluyeYSoloOpcionesInactivasEsValido() {
        ServicioRequest req = new ServicioRequest("Facial", "d", "Vapor",
                new BigDecimal("10.00"), 0, true,
                List.of(new OpcionRequest(null, "Manual", "d", "i", 0, false)));
        assertTrue(validator.validate(req).isEmpty());
    }

    @Test
    void crearResenaConComentarioVacioMuestraSoloMensajeObligatorio() {
        CrearResenaRequest req = new CrearResenaRequest("Ana", "Ruiz", List.of(UUID.randomUUID()), List.of(),
                5, "", "");
        assertEquals("El comentario es obligatorio", mensajeViolacion(req, "comentario"));
    }

    @Test
    void editarResenaConComentarioVacioMuestraSoloMensajeObligatorio() {
        EditarResenaRequest req = new EditarResenaRequest("Ana", "Ruiz", List.of(UUID.randomUUID()), List.of(),
                5, "", "", "token", false);
        assertEquals("El comentario es obligatorio", mensajeViolacion(req, "comentario"));
    }

    private boolean tieneViolacionConMensaje(Object target, String propiedad, String mensaje) {
        return validator.validate(target).stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals(propiedad)
                        && v.getMessage().equals(mensaje));
    }

    private String mensajeViolacion(Object target, String propiedad) {
        return validator.validate(target).stream()
                .filter(v -> v.getPropertyPath().toString().equals(propiedad))
                .map(ConstraintViolation::getMessage)
                .findFirst()
                .orElse(null);
    }

    private boolean tieneViolacion(Object target, String propiedad) {
        return validator.validate(target).stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .anyMatch(p -> p.equals(propiedad) || p.startsWith(propiedad + ".") || p.startsWith(propiedad + "["));
    }
}
