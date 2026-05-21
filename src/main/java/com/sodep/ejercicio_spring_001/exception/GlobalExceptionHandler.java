package com.sodep.ejercicio_spring_001.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.Instant;

/**
 * Manejador global de excepciones usando RFC 7807 (Problem Details for HTTP APIs).
 * Intercepta excepciones de todas las capas: REST, SOAP y Base de Datos.
 * Incluye el traceId en los detalles del error para facilitar el soporte técnico.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Maneja excepciones de la API REST (WebClient errors).
     */
    @ExceptionHandler(ApiException.class)
    public ProblemDetail handleApiException(ApiException ex, HttpServletRequest request) {
        String traceId = getTraceId(request);
        log.error("[{}] ApiException capturada: {} - Hint: {}", traceId, ex.getMessage(), ex.getHint());
        
        // Crear ProblemDetail según RFC 7807
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST,
            ex.getMessage()
        );
        
        // Configurar campos estándar
        problemDetail.setTitle("Error en API Externa");
        problemDetail.setType(URI.create("https://api.example.com/errors/external-api-error"));
        problemDetail.setInstance(URI.create(request.getRequestURI()));
        
        // Añadir propiedades personalizadas
        problemDetail.setProperty("traceId", traceId);
        problemDetail.setProperty("hint", ex.getHint());
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setProperty("source", "REST API");
        
        return problemDetail;
    }

    /**
     * Maneja excepciones de cálculo de riesgo (Base de Datos).
     */
    @ExceptionHandler(RiskCalculationException.class)
    public ProblemDetail handleRiskCalculationException(
        RiskCalculationException ex, 
        HttpServletRequest request
    ) {
        String traceId = getTraceId(request);
        log.error("[{}] RiskCalculationException: {} - ErrorCode: {} - Details: {}", 
            traceId, ex.getMessage(), ex.getErrorCode(), ex.getTechnicalDetails());
        
        // Determinar el status HTTP según el código de error
        HttpStatus status = switch (ex.getErrorCode()) {
            case "INVALID_USER_ID", "INVALID_COUNTRY_CODE" -> HttpStatus.BAD_REQUEST;
            case "DB_ACCESS_ERROR", "SQL_ERROR" -> HttpStatus.SERVICE_UNAVAILABLE;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
        
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, ex.getMessage());
        
        problemDetail.setTitle("Error en Evaluación de Riesgo");
        problemDetail.setType(URI.create("https://api.example.com/errors/risk-calculation-error"));
        problemDetail.setInstance(URI.create(request.getRequestURI()));
        
        // Propiedades personalizadas
        problemDetail.setProperty("traceId", traceId);
        problemDetail.setProperty("errorCode", ex.getErrorCode());
        problemDetail.setProperty("technicalDetails", 
            ex.getTechnicalDetails() != null ? ex.getTechnicalDetails() : "Sin detalles adicionales");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setProperty("source", "Oracle Database");
        
        return problemDetail;
    }

    /**
     * Maneja excepciones generales no capturadas específicamente.
     * Incluye errores de SOAP y cualquier otra excepción inesperada.
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneralException(Exception ex, HttpServletRequest request) {
        String traceId = getTraceId(request);
        log.error("[{}] Excepción no manejada: {}", traceId, ex.getMessage(), ex);
        
        // Determinar si es un error SOAP
        String source = ex.getMessage() != null && ex.getMessage().contains("SOAP") 
            ? "SOAP Service" 
            : "Application";
        
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Error interno del servidor"
        );
        
        problemDetail.setTitle("Error Interno");
        problemDetail.setType(URI.create("https://api.example.com/errors/internal-error"));
        problemDetail.setInstance(URI.create(request.getRequestURI()));
        
        // Propiedades personalizadas
        problemDetail.setProperty("traceId", traceId);
        problemDetail.setProperty("message", ex.getMessage());
        problemDetail.setProperty("exceptionType", ex.getClass().getSimpleName());
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setProperty("source", source);
        
        return problemDetail;
    }
    
    /**
     * Extrae el traceId del request (generado por TraceabilityInterceptor).
     * Si no existe, genera uno temporal.
     */
    private String getTraceId(HttpServletRequest request) {
        Object traceId = request.getAttribute("traceId");
        return traceId != null ? traceId.toString() : "UNKNOWN-" + System.currentTimeMillis();
    }
}