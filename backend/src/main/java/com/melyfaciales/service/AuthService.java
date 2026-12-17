package com.melyfaciales.service;

import com.melyfaciales.domain.Administradora;
import com.melyfaciales.domain.Rol;
import com.melyfaciales.repository.AdministradoraRepository;
import com.melyfaciales.service.exception.CredencialesInvalidasException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AuthService implements GestionIdentidad {

    private final AdministradoraRepository repositorio;
    private final String claveAdmin;

    public AuthService(AdministradoraRepository repositorio,
            @Value("${mely.auth.clave:}") String claveAdmin) {
        this.repositorio = repositorio;
        this.claveAdmin = claveAdmin == null ? "" : claveAdmin;
    }

    @Override
    public Sesion autenticar(String usuario, String clave) {
        if (estaEnBlanco(usuario) || estaEnBlanco(clave)) {
            throw new CredencialesInvalidasException();
        }
        if (claveAdmin.isBlank()) {
            throw new CredencialesInvalidasException();
        }
        if (!MessageDigest.isEqual(clave.getBytes(StandardCharsets.UTF_8),
                claveAdmin.getBytes(StandardCharsets.UTF_8))) {
            throw new CredencialesInvalidasException();
        }

        String usuarioNormalizado = usuario.strip();
        Administradora admin = repositorio.findByUsuario(usuarioNormalizado)
                .orElseThrow(CredencialesInvalidasException::new);
        if (admin.getRol() != Rol.ADMIN) {
            throw new CredencialesInvalidasException();
        }
        return new Sesion(admin.getUsuario(), admin.getRol());
    }

    private boolean estaEnBlanco(String valor) {
        return valor == null || valor.isBlank();
    }
}
