package com.portfolio.gateway.config;

import com.portfolio.gateway.security.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;

// @EnableWebFluxSecurity activa Spring Security para aplicaciones reactivas
// Es equivalente a @EnableWebSecurity pero para WebFlux
@Configuration
@EnableWebFluxSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        return http
                // Deshabilitamos CSRF porque usamos JWT stateless
                // CSRF protege contra ataques de formularios, no aplica en APIs REST
                .csrf(ServerHttpSecurity.CsrfSpec::disable)

                // Deshabilitamos autenticación básica HTTP
                // Solo usamos JWT
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)

                // Configuramos las rutas públicas y protegidas
                .authorizeExchange(exchanges -> exchanges
                        // Rutas públicas - no requieren autenticación
                        .pathMatchers("/auth/**").permitAll()
                        .pathMatchers("/actuator/health").permitAll()
                        // Rutas de admin - solo ROLE_ADMIN
                        .pathMatchers("/admin/**").hasRole("ADMIN")
                        // Todo lo demás requiere autenticación
                        .anyExchange().authenticated()
                )

                // Agregamos nuestro filtro JWT antes del filtro de autenticación
                // SecurityWebFiltersOrder.AUTHENTICATION = justo antes de autenticar
                .addFilterBefore(jwtAuthFilter,
                        SecurityWebFiltersOrder.AUTHENTICATION)

                .build();
    }

    // BCryptPasswordEncoder es el estándar para encriptar contraseñas
    // strength = 10 es el valor recomendado (balance entre seguridad y velocidad)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }
}