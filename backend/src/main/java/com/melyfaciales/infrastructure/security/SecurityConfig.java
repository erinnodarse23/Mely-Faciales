package com.melyfaciales.infrastructure.security;

import java.time.Clock;
import org.springframework.http.HttpMethod;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/panel").hasRole("ADMIN")
                        .requestMatchers("/", "/acceso", "/error", "/css/**", "/js/**", "/images/**", "/webjars/**", "/favicon.ico").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/servicios", "/api/servicios/*", "/api/resenas").permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/acceso")
                        .loginProcessingUrl("/acceso")
                        .usernameParameter("usuario")
                        .passwordParameter("clave")
                        .defaultSuccessUrl("/panel", true)
                        .failureUrl("/acceso?error"))
                .logout(logout -> logout
                        .logoutUrl("/salir")
                        .logoutSuccessUrl("/acceso?salir"));
        // Nota: POST /api/resenas y CRUD admin requerirán regla explícita + decisión de CSRF/CORS.
        return http.build();
    }

    @Bean
    Clock reloj() {
        return Clock.systemUTC();
    }
}
