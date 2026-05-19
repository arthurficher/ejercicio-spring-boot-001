package com.sodep.ejercicio_spring_001.dto;

/**
 * Record que representa el resultado de la evaluación de riesgo.
 * Mapea los parámetros OUT del procedimiento almacenado PKG_EVALUACION.SP_CALCULAR_RIESGO.
 * 
 * @param scoreRiesgo Puntaje de riesgo calculado (0-100 para evaluaciones normales, 
 *                    valores especiales como 999 para rechazos automáticos)
 * @param estadoValidacion Estado de la validación (APROBADO, RECHAZADO, PENDIENTE, etc.)
 */
public record RiskEvaluationResult(
    Integer scoreRiesgo,
    String estadoValidacion
) {
    /**
     * Constructor compacto para validaciones.
     */
    public RiskEvaluationResult {
        if (scoreRiesgo != null && scoreRiesgo < 0) {
            throw new IllegalArgumentException("Score de riesgo no puede ser negativo");
        }
    }

    /**
     * Indica si el score es un valor normal (0-100) o un código especial.
     */
    public boolean isSpecialCode() {
        return scoreRiesgo != null && scoreRiesgo > 100;
    }
    
    /**
     * Indica si el riesgo fue aprobado según el estado de validación.
     */
    public boolean isApproved() {
        return estadoValidacion != null && 
               estadoValidacion.toUpperCase().contains("APROBADO");
    }
}
