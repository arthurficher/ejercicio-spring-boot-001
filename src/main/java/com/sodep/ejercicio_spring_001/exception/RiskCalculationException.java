package com.sodep.ejercicio_spring_001.exception;

/**
 * Excepción de negocio que se lanza cuando hay problemas al calcular el riesgo
 * a través del procedimiento almacenado de Oracle.
 */
public class RiskCalculationException extends RuntimeException {
    
    private final String errorCode;
    private final String technicalDetails;
    
    public RiskCalculationException(String message) {
        super(message);
        this.errorCode = "RISK_CALC_ERROR";
        this.technicalDetails = null;
    }
    
    public RiskCalculationException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
        this.technicalDetails = null;
    }
    
    public RiskCalculationException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "RISK_CALC_ERROR";
        this.technicalDetails = cause != null ? cause.getMessage() : null;
    }
    
    public RiskCalculationException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.technicalDetails = cause != null ? cause.getMessage() : null;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    public String getTechnicalDetails() {
        return technicalDetails;
    }
}
