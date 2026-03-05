package com.portfolio.gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.function.Function;

// JwtService maneja toda la lógica relacionada con tokens JWT
// JWT = JSON Web Token - es un estándar para transmitir información de forma segura
// Un JWT tiene 3 partes: Header.Payload.Signature
// Ejemplo: eyJhbGc...eyJ1c2Vy...SflKxw
@Slf4j
@Service
public class JwtService {

    // La clave secreta se lee desde application.yml
    // NUNCA hardcodees la clave en el código
    @Value("${jwt.secret}")
    private String secretKey;

    // Tiempo de expiración del access token en milisegundos
    // 900000ms = 15 minutos
    @Value("${jwt.expiration:900000}")
    private long jwtExpiration;

    // Tiempo de expiración del refresh token en milisegundos
    // 604800000ms = 7 días
    @Value("${jwt.refresh-expiration:604800000}")
    private long refreshExpiration;

    // Genera un access token JWT para el usuario
    public String generateAccessToken(String username, List<String> roles) {
        return buildToken(username, roles, jwtExpiration);
    }

    // Genera un refresh token JWT para el usuario
    public String generateRefreshToken(String username) {
        return buildToken(username, List.of(), refreshExpiration);
    }

    // Construye el token JWT con los datos del usuario
    private String buildToken(String username, List<String> roles, long expiration) {
        return Jwts.builder()
                // Subject = quien es el dueño del token
                .subject(username)
                // Claim personalizado para guardar los roles
                .claim("roles", roles)
                // Cuándo se emitió el token
                .issuedAt(new Date())
                // Cuándo expira el token
                .expiration(new Date(System.currentTimeMillis() + expiration))
                // Firma el token con la clave secreta
                // Sin la firma, cualquiera podría falsificar tokens
                .signWith(getSigningKey())
                .compact();
    }

    // Extrae el username del token JWT
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Extrae los roles del token JWT
    @SuppressWarnings("unchecked")
    public List<String> extractRoles(String token) {
        return extractClaim(token, claims ->
                claims.get("roles", List.class));
    }

    // Valida que el token sea válido y no haya expirado
    public boolean isTokenValid(String token) {
        try {
            // Si el token es inválido o expiró, Jwts lanza una excepción
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            log.warn("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }

    // Método genérico para extraer cualquier claim del token
    // Function<Claims, T> permite extraer cualquier campo del payload
    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claimsResolver.apply(claims);
    }

    // Convierte la clave secreta String en un objeto SecretKey
    // HMAC-SHA256 es el algoritmo de firma más común para JWT
    private SecretKey getSigningKey() {
        byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}