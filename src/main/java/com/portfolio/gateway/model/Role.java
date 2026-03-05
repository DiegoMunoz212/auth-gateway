package com.portfolio.gateway.model;

// Enum que define los roles disponibles en el sistema
// Spring Security usa estos roles para controlar el acceso
public enum Role {

    // Usuario normal - puede crear órdenes y ver productos
    ROLE_USER,

    // Administrador - puede crear/editar/eliminar productos
    ROLE_ADMIN
}