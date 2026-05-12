package com.sodep.ejercicio_spring_001.dto;

/**
 * Record para mapear respuestas de error de la API externa (ReqRes)
 * Utiliza Java 21 Records para inmutabilidad
 */
public record ApiErrorResponse(String hint) {
}