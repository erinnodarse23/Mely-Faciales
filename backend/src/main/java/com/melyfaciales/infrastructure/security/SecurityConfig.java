package com.melyfaciales.infrastructure.security;

import java.time.Clock;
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
                        .requestMatchers("/", "/acceso", "/error", "/api/**", "/css/**", "/js/**", "/images/**", "/webjars/**", "/favicon.ico").permitAll()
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
        // Nota: POST /api/resenas (futuro) requerirá decisión explícita de CSRF/CORS si se consume cross-origin.
        return http.build();
    }

    @Bean
    Clock reloj() {
        return Clock.systemUTC();
    }
}
