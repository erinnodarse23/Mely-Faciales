package com.melyfaciales.infrastructure.security;

import com.melyfaciales.service.AuthService;
import com.melyfaciales.service.CredencialesInvalidasException;
import com.melyfaciales.service.Sesion;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class AutenticacionMely implements AuthenticationProvider {

    private final AuthService authService;
    private final IntentosAcceso intentosAcceso;
    private final String usuarioFijo;

    public AutenticacionMely(AuthService authService,
            IntentosAcceso intentosAcceso,
            @Value("${mely.auth.usuario:mely}") String usuarioFijo) {
        this.authService = authService;
        this.intentosAcceso = intentosAcceso;
        this.usuarioFijo = usuarioFijo;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String clave = authentication.getCredentials() == null ? "" : authentication.getCredentials().toString();
        String claveIntento = ipCliente();
        try {
            intentosAcceso.comprobar(claveIntento);
            Sesion sesion = authService.autenticar(usuarioFijo, clave);
            intentosAcceso.registrarExito(claveIntento);
            return UsernamePasswordAuthenticationToken.authenticated(
                    sesion.usuario(),
                    null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + sesion.rol().name())));
        } catch (CredencialesInvalidasException e) {
            try {
                intentosAcceso.registrarFallo(claveIntento);
            } catch (LockedException bloqueo) {
                throw bloqueo;
            }
            throw new BadCredentialsException("Credenciales invalidas");
        } catch (LockedException e) {
            throw e;
        }
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }

    private String ipCliente() {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        if (attrs instanceof ServletRequestAttributes servletAttrs) {
            HttpServletRequest request = servletAttrs.getRequest();
            String forwarded = request.getHeader("X-Forwarded-For");
            if (forwarded != null && !forwarded.isBlank()) {
                return forwarded.split(",")[0].trim();
            }
            return request.getRemoteAddr();
        }
        return "desconocida";
    }
}