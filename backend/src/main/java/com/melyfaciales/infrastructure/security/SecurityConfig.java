package com.melyfaciales.infrastructure.security;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.Arrays;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.AnyRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
                                            CorsConfigurationSource corsConfigurationSource,
                                            ApiAuthenticationEntryPoint apiAuthenticationEntryPoint,
                                            ApiAccessDeniedHandler apiAccessDeniedHandler) throws Exception {
        CsrfTokenRequestAttributeHandler csrfHandler = new CsrfTokenRequestAttributeHandler();
        csrfHandler.setCsrfRequestAttributeName(null);

        VolverAuthenticationSuccessHandler loginExitoso = new VolverAuthenticationSuccessHandler();
        AuthenticationFailureHandler loginFallido = (request, response, exception) -> {
            String volver = DestinoVolver.desdeParametro(request.getParameter("volver"), request.getContextPath());
            String destino = "/acceso?error";
            if (!"/".equals(volver)) {
                destino += "&volver=" + URLEncoder.encode(volver, StandardCharsets.UTF_8);
            }
            response.setStatus(HttpServletResponse.SC_FOUND);
            response.setHeader(HttpHeaders.LOCATION, destino);
        };

        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                // El delegado evalúa los matchers en orden: /api/** responde JSON y el resto conserva el 302 del formLogin.
                .exceptionHandling(exceptions -> exceptions
                        .defaultAuthenticationEntryPointFor(apiAuthenticationEntryPoint, PathPatternRequestMatcher.pathPattern("/api/**"))
                        .defaultAuthenticationEntryPointFor(new LoginUrlAuthenticationEntryPoint("/acceso"), AnyRequestMatcher.INSTANCE)
                        .defaultAccessDeniedHandlerFor(apiAccessDeniedHandler, PathPatternRequestMatcher.pathPattern("/api/**"))
                        .defaultAccessDeniedHandlerFor(new AccessDeniedHandlerImpl(), AnyRequestMatcher.INSTANCE))
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(csrfHandler))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/panel").hasRole("ADMIN")
                        .requestMatchers("/", "/acceso", "/error", "/resenas", "/servicios", "/resultados", "/css/**", "/js/**", "/images/**", "/webjars/**", "/favicon.ico").permitAll()
                        .requestMatchers(HttpMethod.GET, "/media/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/servicios", "/api/servicios/*", "/api/resultados", "/api/resultados/*", "/api/resenas", "/api/resenas/*", "/api/csrf").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/resenas").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/resenas/*").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/servicios", "/api/resultados").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/servicios/*", "/api/resultados/*", "/api/sobre-mi").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/resenas/*", "/api/servicios/*", "/api/resultados/*").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/acceso")
                        .loginProcessingUrl("/acceso")
                        .usernameParameter("usuario")
                        .passwordParameter("clave")
                        .successHandler(loginExitoso)
                        .failureHandler(loginFallido))
                .logout(logout -> logout
                        .logoutUrl("/salir")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)));
        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(@Value("${mely.cors.origenes:}") String origenes) {
        CorsConfiguration config = new CorsConfiguration();
        List<String> permitidos = Arrays.stream(origenes.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        config.setAllowedOrigins(permitidos);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Content-Type", "X-XSRF-TOKEN", "X-Requested-With"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }

    @Bean
    Clock reloj() {
        return Clock.systemUTC();
    }
}
