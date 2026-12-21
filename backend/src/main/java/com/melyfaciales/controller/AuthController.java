package com.melyfaciales.controller;

import com.melyfaciales.infrastructure.security.DestinoVolver;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final String usuarioFijo;

    public AuthController(@Value("${mely.auth.usuario:mely}") String usuarioFijo) {
        this.usuarioFijo = usuarioFijo;
    }

    @GetMapping("/acceso")
    public String acceso(@RequestParam(name = "error", required = false) String error,
            @RequestParam(name = "salir", required = false) String salir,
            @RequestParam(name = "volver", required = false) String volver,
            HttpServletRequest request,
            Model model) {
        String volverSeguro = volver != null
                ? destinoSeguro(volver, request.getContextPath())
                : DestinoVolver.desdeReferer(request.getHeader(HttpHeaders.REFERER), request.getContextPath());
        model.addAttribute("usuario", usuarioFijo);
        model.addAttribute("error", error != null);
        model.addAttribute("salir", salir != null);
        model.addAttribute("volver", volverSeguro);
        return "acceso";
    }

    private String destinoSeguro(String valor, String contextPath) {
        return DestinoVolver.desdeParametro(valor, contextPath);
    }

    @GetMapping("/panel")
    public String panel(Authentication authentication, Model model) {
        model.addAttribute("nombre", authentication.getName());
        return "panel";
    }
}
