package com.portfolio.gateway.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.LocalDateTime;
import java.util.List;

// @Document indica que esta clase es una colección en MongoDB
// Guardamos los usuarios en MongoDB igual que las órdenes
@Document(collection = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    // ID generado automáticamente por MongoDB
    @Id
    private String id;

    // @Indexed(unique = true) crea un índice único en MongoDB
    // Garantiza que no haya dos usuarios con el mismo username
    // Es equivalente a UNIQUE en SQL
    @Indexed(unique = true)
    private String username;

    @Indexed(unique = true)
    private String email;

    // La contraseña se guarda encriptada con BCrypt
    // NUNCA se guarda en texto plano
    private String password;

    // Roles del usuario - lista porque puede tener varios
    // Ejemplos: ["ROLE_USER"], ["ROLE_USER", "ROLE_ADMIN"]
    private List<String> roles;

    // Si el usuario está activo o fue deshabilitado
    private boolean enabled;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}