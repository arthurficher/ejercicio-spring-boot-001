package com.sodep.ejercicio_spring_001.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.Map;

@RestControllerAdvice // Maneja excepciones en todos los @RestController
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ApiException.class) // Captura ApiException
    public ResponseEntity<Map<String, String>> handleApiException(ApiException ex) {
        log.error("ApiException capturada: {} - Hint: {}", ex.getMessage(), ex.getHint());
        // Formatea la respuesta hacia el cliente final usando el hint
        return ResponseEntity.badRequest().body(Map.of(
                "error", ex.getMessage(),
                "hint", ex.getHint()
        ));
    }

    @ExceptionHandler(RiskCalculationException.class)
    public ResponseEntity<Map<String, String>> handleRiskCalculationException(RiskCalculationException ex) {
        log.error("RiskCalculationException: {} - ErrorCode: {} - Details: {}", 
            ex.getMessage(), ex.getErrorCode(), ex.getTechnicalDetails());
        
        // Determinar el código HTTP según el tipo de error
        HttpStatus status = switch (ex.getErrorCode()) {
            case "INVALID_USER_ID", "INVALID_COUNTRY_CODE" -> HttpStatus.BAD_REQUEST;
            case "DB_ACCESS_ERROR", "SQL_ERROR" -> HttpStatus.SERVICE_UNAVAILABLE;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
        
        return ResponseEntity.status(status).body(Map.of(
            "error", ex.getMessage(),
            "errorCode", ex.getErrorCode(),
            "details", ex.getTechnicalDetails() != null ? ex.getTechnicalDetails() : "Sin detalles adicionales"
        ));
    }

    @ExceptionHandler(Exception.class) // Captura excepciones generales
    public ResponseEntity<Map<String, String>> handleGeneralException(Exception ex) {
        log.error("Excepción no manejada: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "error", "Error interno del servidor",
                "hint", "Revisa los logs para más detalles: " + ex.getMessage()
        ));
    }
}