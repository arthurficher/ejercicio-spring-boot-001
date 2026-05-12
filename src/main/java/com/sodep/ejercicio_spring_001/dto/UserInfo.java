package com.sodep.ejercicio_spring_001.dto;

/**
 * Record para información de usuario desde la API REST.
 * Utiliza Java 21 Records para inmutabilidad.
 */
public record UserInfo(
    Long id,
    String email,
    String firstName,
    String lastName,
    String avatar
) {
}
