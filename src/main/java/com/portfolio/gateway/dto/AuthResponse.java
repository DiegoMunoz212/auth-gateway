package com.portfolio.gateway.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

// Respuesta que devuelve la API después de login o registro exitoso
// Contiene los tokens JWT que el cliente debe guardar
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    // Token de acceso - el cliente lo envía en cada petición
    // Expira en 15 minutos (corta duración por seguridad)
    private String accessToken;

    // Token de renovación - solo se usa para obtener un nuevo accessToken
    // Expira en 7 días (larga duración)
    private String refreshToken;

    // Tipo de token - siempre "Bearer" en JWT
    // El cliente lo usa así: Authorization: Bearer <token>
    private String tokenType;

    // Información básica del usuario autenticado
    private String username;
    private List<String> roles;
}