package com.melyfaciales.infrastructure.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.melyfaciales.domain.Rol;
import com.melyfaciales.service.AuthService;
import com.melyfaciales.service.CredencialesInvalidasException;
import com.melyfaciales.service.Sesion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

class AutenticacionMelyTest {

    private AuthService authService;
    private IntentosAcceso intentosAcceso;
    private AutenticacionMely provider;

    @BeforeEach
    void setUp() {
        authService = mock(AuthService.class);
        intentosAcceso = mock(IntentosAcceso.class);
        provider = new AutenticacionMely(authService, intentosAcceso, "mely");
    }

    @Test
    void autenticaYDevuelveTokenConRolAdmin() {
        when(authService.autenticar("mely", "clave-de-prueba"))
                .thenReturn(new Sesion("mely", Rol.ADMIN));

        Authentication resultado = provider.authenticate(
                new UsernamePasswordAuthenticationToken("cualquiera", "clave-de-prueba"));

        assertTrue(resultado.isAuthenticated());
        assertEquals("mely", resultado.getName());
        assertTrue(resultado.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void traduceCredencialesInvalidasABadCredentialsException() {
        when(authService.autenticar("mely", "mala"))
                .thenThrow(new CredencialesInvalidasException());

        assertThrows(BadCredentialsException.class,
                () -> provider.authenticate(new UsernamePasswordAuthenticationToken("mely", "mala")));
    }

    @Test
    void traduceBloqueoALockedException() {
        doThrow(new LockedException("bloqueado")).when(intentosAcceso).comprobar(org.mockito.ArgumentMatchers.anyString());

        assertThrows(LockedException.class,
                () -> provider.authenticate(new UsernamePasswordAuthenticationToken("mely", "clave-de-prueba")));
    }
}