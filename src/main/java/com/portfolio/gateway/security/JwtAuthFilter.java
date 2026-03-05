package com.portfolio.gateway.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.List;

// WebFilter es el equivalente reactivo de OncePerRequestFilter en Spring MVC
// Se ejecuta en cada petición HTTP antes de llegar al controller
// Aquí validamos el token JWT y establecemos la autenticación
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthFilter implements WebFilter {

    private final JwtService jwtService;

    // Rutas públicas que no requieren autenticación
    private static final List<String> PUBLIC_PATHS = List.of(
            "/auth/register",
            "/auth/login",
            "/actuator/health"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();

        // Log temporal para debug
        log.info("➡️ Request path: {}", path);
        log.info("➡️ Auth header: {}", request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION));

        // Si la ruta es pública, dejamos pasar sin validar token
        if (isPublicPath(path)) {
            return chain.filter(exchange);
        }

        // Extraemos el token del header Authorization
        // El formato es: "Bearer eyJhbGc..."
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        // Si no hay header Authorization o no empieza con "Bearer ", rechazamos
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return onUnauthorized(exchange, "Missing or invalid Authorization header");
        }

        // Extraemos solo el token sin el prefijo "Bearer "
        String token = authHeader.substring(7);

        // Validamos el token
        if (!jwtService.isTokenValid(token)) {
            return onUnauthorized(exchange, "Invalid or expired JWT token");
        }

        // Extraemos username y roles del token
        String username = jwtService.extractUsername(token);
        List<String> roles = jwtService.extractRoles(token);

        // Convertimos los roles a GrantedAuthority que entiende Spring Security
        List<SimpleGrantedAuthority> authorities = roles.stream()
                .map(SimpleGrantedAuthority::new)
                .toList();

        // Creamos el objeto de autenticación
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(username, null, authorities);

        log.debug("Authenticated user: {} with roles: {}", username, roles);

        // Continuamos la cadena de filtros con el contexto de seguridad establecido
        return chain.filter(exchange)
                .contextWrite(ReactiveSecurityContextHolder
                        .withAuthentication(authentication));
    }

    // Verifica si la ruta es pública
    private boolean isPublicPath(String path) {
        return PUBLIC_PATHS.stream()
                .anyMatch(path::startsWith);
    }

    // Devuelve una respuesta 401 Unauthorized
    private Mono<Void> onUnauthorized(ServerWebExchange exchange, String message) {
        log.warn("Unauthorized request to {}: {}",
                exchange.getRequest().getPath(), message);
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        return response.setComplete();
    }
}