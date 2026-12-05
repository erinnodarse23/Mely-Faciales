package com.melyfaciales.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.melyfaciales.domain.Administradora;
import com.melyfaciales.domain.Rol;
import com.melyfaciales.repository.AdministradoraRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuthServiceTest {

    private AdministradoraRepository repositorio;
    private AuthService service;

    @BeforeEach
    void setUp() {
        repositorio = mock(AdministradoraRepository.class);
        service = new AuthService(repositorio, "clave-de-prueba");
    }

    @Test
    void autenticaUsuarioAdminConCredencialesValidas() {
        when(repositorio.findByUsuario("mely"))
                .thenReturn(Optional.of(new Administradora("mely", "Mely", Rol.ADMIN)));

        Sesion sesion = service.autenticar("mely", "clave-de-prueba");

        assertEquals("mely", sesion.usuario());
        assertEquals(Rol.ADMIN, sesion.rol());
    }

    @Test
    void rechazaClaveIncorrectaAunqueElUsuarioExista() {
        when(repositorio.findByUsuario("mely"))
                .thenReturn(Optional.of(new Administradora("mely", "Mely", Rol.ADMIN)));

        assertThrows(CredencialesInvalidasException.class,
                () -> service.autenticar("mely", "clave-incorrecta"));
    }

    @Test
    void rechazaUsuarioInexistente() {
        when(repositorio.findByUsuario("desconocida")).thenReturn(Optional.empty());

        assertThrows(CredencialesInvalidasException.class,
                () -> service.autenticar("desconocida", "clave-de-prueba"));
    }

    @Test
    void rechazaClaveDeAdministracionNoConfigurada() {
        for (String claveAdmin : new String[] {null, "", "   "}) {
            AdministradoraRepository repo = mock(AdministradoraRepository.class);
            AuthService authSinClave = new AuthService(repo, claveAdmin);

            assertThrows(CredencialesInvalidasException.class,
                    () -> authSinClave.autenticar("mely", "clave-de-prueba"));
            verifyNoInteractions(repo);
        }
    }

    @Test
    void rechazaUsuarioEnBlancoONulo() {
        for (String usuario : new String[] {null, "", "   "}) {
            assertThrows(CredencialesInvalidasException.class,
                    () -> service.autenticar(usuario, "clave-de-prueba"));
            verifyNoInteractions(repositorio);
        }
    }

    @Test
    void rechazaClaveEnBlancoONula() {
        for (String clave : new String[] {null, "", "   "}) {
            assertThrows(CredencialesInvalidasException.class,
                    () -> service.autenticar("mely", clave));
            verifyNoInteractions(repositorio);
        }
    }

    @Test
    void rechazaAdministradoraConRolNulo() {
        when(repositorio.findByUsuario("mely"))
                .thenReturn(Optional.of(new Administradora("mely", "Mely", null)));

        assertThrows(CredencialesInvalidasException.class,
                () -> service.autenticar("mely", "clave-de-prueba"));
    }

    @Test
    void autenticaAunqueElUsuarioTengaEspaciosAlrededor() {
        when(repositorio.findByUsuario("mely"))
                .thenReturn(Optional.of(new Administradora("mely", "Mely", Rol.ADMIN)));

        Sesion sesion = service.autenticar("  mely  ", "clave-de-prueba");

        assertEquals("mely", sesion.usuario());
        assertEquals(Rol.ADMIN, sesion.rol());
    }
}
