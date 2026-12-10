package com.melyfaciales.controller;

import org.springframework.beans.factory.annotation.Value;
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
            Model model) {
        model.addAttribute("usuario", usuarioFijo);
        model.addAttribute("error", error != null);
        model.addAttribute("salir", salir != null);
        return "acceso";
    }

    @GetMapping("/panel")
    public String panel(Authentication authentication, Model model) {
        model.addAttribute("nombre", authentication.getName());
        return "panel";
    }
}
