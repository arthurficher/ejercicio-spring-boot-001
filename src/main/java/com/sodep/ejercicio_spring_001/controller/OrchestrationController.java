package com.sodep.ejercicio_spring_001.controller;

import com.sodep.ejercicio_spring_001.dto.FullInspectionResponse;
import com.sodep.ejercicio_spring_001.service.OrchestrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

/**
 * Controlador que expone el endpoint de orquestación completa.
 * Combina REST + SOAP + Base de Datos en un solo flujo.
 */
@RestController
@RequestMapping("/api/orchestration")
@Tag(name = "Orchestration", description = "Orquestación completa de las tres fuentes de datos")
public class OrchestrationController {
    
    private static final Logger log = LoggerFactory.getLogger(OrchestrationController.class);
    private final OrchestrationService orchestrationService;
    
    public OrchestrationController(OrchestrationService orchestrationService) {
        this.orchestrationService = orchestrationService;
    }
    
    /**
     * Endpoint principal de orquestación que combina:
     * 1. Usuarios desde API REST (Reqres)
     * 2. Países desde servicio SOAP
     * 3. Evaluación de riesgo desde Oracle
     * 
     * @return Mono con la respuesta completa orquestada
     */
    @GetMapping("/full-inspection")
    @Operation(
        summary = "Inspección completa orquestada",
        description = "Orquesta las tres fuentes de datos (REST + SOAP + BD) en un flujo secuencial. " +
                     "Selecciona un usuario aleatorio, un país compuesto aleatorio y calcula el riesgo."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200", 
            description = "Orquestación completada exitosamente"
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "Error de validación en alguna de las capas",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class))
        ),
        @ApiResponse(
            responseCode = "500", 
            description = "Error interno del servidor",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class))
        ),
        @ApiResponse(
            responseCode = "503", 
            description = "Servicio no disponible (BD, REST o SOAP)",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class))
        )
    })
    public Mono<FullInspectionResponse> performFullInspection() {
        log.info("Solicitud recibida para inspección completa orquestada");
        return orchestrationService.orchestrateFullInspection();
    }
}