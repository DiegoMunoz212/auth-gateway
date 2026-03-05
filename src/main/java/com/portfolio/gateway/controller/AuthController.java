package com.portfolio.gateway.controller;

import com.portfolio.gateway.dto.AuthResponse;
import com.portfolio.gateway.dto.LoginRequest;
import com.portfolio.gateway.dto.RegisterRequest;
import com.portfolio.gateway.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

// En WebFlux los controllers retornan Mono<T> en lugar de T
// Mono<ResponseEntity<T>> = respuesta HTTP reactiva con 0 o 1 resultado
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // POST /auth/register
    // Registra un nuevo usuario y devuelve los tokens JWT
    @PostMapping("/register")
    public Mono<ResponseEntity<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {
        return authService.register(request)
                // map convierte el AuthResponse en un ResponseEntity 201
                .map(response -> ResponseEntity
                        .status(HttpStatus.CREATED)
                        .body(response))
                // onErrorResume maneja errores y devuelve 400
                .onErrorResume(e -> {
                    log.error("Registration failed: {}", e.getMessage());
                    return Mono.just(ResponseEntity
                            .badRequest()
                            .build());
                });
    }

    // POST /auth/login
    // Autentica un usuario y devuelve los tokens JWT
    @PostMapping("/login")
    public Mono<ResponseEntity<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        return authService.login(request)
                .map(ResponseEntity::ok)
                .onErrorResume(e -> {
                    log.error("Login failed for user {}: {}",
                            request.getUsername(), e.getMessage());
                    // 401 Unauthorized cuando las credenciales son incorrectas
                    return Mono.just(ResponseEntity
                            .status(HttpStatus.UNAUTHORIZED)
                            .build());
                });
    }

    // GET /auth/validate?token=eyJhbGc...
    // Valida si un token JWT es válido
    // Útil para que otros servicios verifiquen tokens
    @GetMapping("/validate")
    public Mono<ResponseEntity<Boolean>> validateToken(
            @RequestParam String token) {
        return authService.validateToken(token)
                .map(ResponseEntity::ok);
    }
}