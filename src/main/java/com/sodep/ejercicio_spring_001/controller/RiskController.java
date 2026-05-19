package com.sodep.ejercicio_spring_001.controller;

import com.sodep.ejercicio_spring_001.dto.RiskEvaluationResult;
import com.sodep.ejercicio_spring_001.service.RiskEvaluationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador para evaluar el riesgo de usuarios consultando Oracle.
 */
@RestController
@RequestMapping("/api/risk")
@Tag(name = "Risk Evaluation", description = "Evaluación de riesgo mediante procedimientos almacenados")
public class RiskController {
    
    private static final Logger log = LoggerFactory.getLogger(RiskController.class);
    private final RiskEvaluationService riskEvaluationService;
    
    public RiskController(RiskEvaluationService riskEvaluationService) {
        this.riskEvaluationService = riskEvaluationService;
    }
    
    /**
     * Calcula el riesgo de un usuario para un país específico.
     * 
     * @param userId ID del usuario (debe ser > 0)
     * @param countryCode Código del país (ej: "US", "BR", "AR")
     * @return Resultado con score de riesgo y estado de validación
     */
    @GetMapping("/evaluate")
    @Operation(
        summary = "Evaluar riesgo de usuario",
        description = "Consulta el procedimiento almacenado PKG_EVALUACION.SP_CALCULAR_RIESGO " +
                     "para calcular el score de riesgo de un usuario en un país específico."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Riesgo calculado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Parámetros inválidos o error de negocio"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public RiskEvaluationResult evaluateRisk(
        @Parameter(description = "ID del usuario a evaluar", required = true, example = "1")
        @RequestParam Long userId,
        
        @Parameter(description = "Código ISO del país", required = true, example = "US")
        @RequestParam String countryCode
    ) {
        log.info("Solicitud de evaluación de riesgo - Usuario: {}, País: {}", userId, countryCode);
        
        RiskEvaluationResult result = riskEvaluationService.calcularRiesgo(userId, countryCode);
        
        log.info("Evaluación completada - Score: {}, Estado: {}", 
            result.scoreRiesgo(), result.estadoValidacion());
        
        return result;
    }
}
