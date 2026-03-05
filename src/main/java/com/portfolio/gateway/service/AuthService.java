package com.portfolio.gateway.service;

import com.portfolio.gateway.dto.AuthResponse;
import com.portfolio.gateway.dto.LoginRequest;
import com.portfolio.gateway.dto.RegisterRequest;
import com.portfolio.gateway.model.User;
import com.portfolio.gateway.repository.UserRepository;
import com.portfolio.gateway.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;

    // PasswordEncoder encripta contraseñas con BCrypt
    // BCrypt es un algoritmo de hash seguro para contraseñas
    private final PasswordEncoder passwordEncoder;

    // Registra un nuevo usuario
    // Retorna Mono<AuthResponse> porque es reactivo
    public Mono<AuthResponse> register(RegisterRequest request) {
        log.info("Registering new user: {}", request.getUsername());

        // Verificamos que el username no exista
        return userRepository.existsByUsername(request.getUsername())
                .flatMap(usernameExists -> {
                    if (usernameExists) {
                        // Mono.error lanza una excepción en el flujo reactivo
                        return Mono.error(new RuntimeException(
                                "Username already exists: " + request.getUsername()));
                    }

                    // Verificamos que el email no exista
                    return userRepository.existsByEmail(request.getEmail());
                })
                .flatMap(emailExists -> {
                    if (emailExists) {
                        return Mono.error(new RuntimeException(
                                "Email already exists: " + request.getEmail()));
                    }

                    // Construimos el usuario nuevo
                    User user = User.builder()
                            .username(request.getUsername())
                            .email(request.getEmail())
                            // Encriptamos la contraseña antes de guardar
                            .password(passwordEncoder.encode(request.getPassword()))
                            // Por defecto todos los usuarios tienen rol USER
                            .roles(List.of("ROLE_USER"))
                            .enabled(true)
                            .createdAt(LocalDateTime.now())
                            .updatedAt(LocalDateTime.now())
                            .build();

                    // Guardamos en MongoDB
                    return userRepository.save(user);
                })
                .map(savedUser -> {
                    // Generamos los tokens JWT
                    String accessToken = jwtService.generateAccessToken(
                            savedUser.getUsername(), savedUser.getRoles());
                    String refreshToken = jwtService.generateRefreshToken(
                            savedUser.getUsername());

                    log.info("User registered successfully: {}", savedUser.getUsername());

                    return AuthResponse.builder()
                            .accessToken(accessToken)
                            .refreshToken(refreshToken)
                            .tokenType("Bearer")
                            .username(savedUser.getUsername())
                            .roles(savedUser.getRoles())
                            .build();
                });
    }

    // Autentica un usuario existente
    public Mono<AuthResponse> login(LoginRequest request) {
        log.info("Login attempt for user: {}", request.getUsername());

        // Buscamos el usuario por username
        return userRepository.findByUsername(request.getUsername())
                .switchIfEmpty(Mono.error(new RuntimeException(
                        "User not found: " + request.getUsername())))
                .flatMap(user -> {
                    // Verificamos que el usuario esté activo
                    if (!user.isEnabled()) {
                        return Mono.error(new RuntimeException(
                                "User account is disabled"));
                    }

                    // Comparamos la contraseña ingresada con el hash guardado
                    // passwordEncoder.matches() hace la comparación segura
                    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                        return Mono.error(new RuntimeException(
                                "Invalid password"));
                    }

                    // Generamos los tokens JWT
                    String accessToken = jwtService.generateAccessToken(
                            user.getUsername(), user.getRoles());
                    String refreshToken = jwtService.generateRefreshToken(
                            user.getUsername());

                    log.info("User logged in successfully: {}", user.getUsername());

                    return Mono.just(AuthResponse.builder()
                            .accessToken(accessToken)
                            .refreshToken(refreshToken)
                            .tokenType("Bearer")
                            .username(user.getUsername())
                            .roles(user.getRoles())
                            .build());
                });
    }

    // Valida un token JWT
    public Mono<Boolean> validateToken(String token) {
        return Mono.just(jwtService.isTokenValid(token));
    }
}