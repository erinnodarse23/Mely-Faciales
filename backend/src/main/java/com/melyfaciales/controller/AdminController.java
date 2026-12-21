package com.melyfaciales.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @GetMapping("/sesion")
    public Map<String, Boolean> sesion() {
        return Map.of("autenticada", true);
    }
}
