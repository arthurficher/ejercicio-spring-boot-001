package com.sodep.ejercicio_spring_001.dto;

import java.util.List;

/**
 * Record que representa la respuesta completa de la inspección orquestada.
 * Combina datos de REST (usuarios), SOAP (países) y Base de Datos (riesgo).
 */
public record FullInspectionResponse(
    UserInfo user,
    String selectedCountry,
    RiskEvaluationResult riskEvaluation,
    List<String> allCompositeCountries,
    int totalCompositeCountries
) {
    /**
     * Crea una respuesta indicando que el análisis de riesgo fue rechazado.
     */
    public static FullInspectionResponse rejected(UserInfo user, String country, RiskEvaluationResult risk) {
        return new FullInspectionResponse(user, country, risk, List.of(), 0);
    }
    
    /**
     * Indica si la evaluación fue aprobada.
     */
    public boolean isApproved() {
        return riskEvaluation != null && riskEvaluation.isApproved();
    }
}