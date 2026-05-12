package com.sodep.ejercicio_spring_001.controller;

import com.sodep.ejercicio_spring_001.dto.ApiErrorResponse;
import com.sodep.ejercicio_spring_001.dto.InspectionResponse;
import com.sodep.ejercicio_spring_001.service.InspectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

/**
 * Controlador para el endpoint de inspección que orquesta datos REST y SOAP.
 * Documentado con OpenAPI/Swagger.
 */
@RestController
@RequestMapping("/api/inspection")
@Tag(name = "Inspection", description = "Endpoint de inspección que combina datos de servicios REST y SOAP")
public class InspectionController {

    private final InspectionService inspectionService;

    public InspectionController(InspectionService inspectionService) {
        this.inspectionService = inspectionService;
    }

    @GetMapping
    @Operation(
        summary = "Inspeccionar datos combinados",
        description = "Obtiene usuarios desde la API REST de Reqres y nombres de países desde el servicio SOAP. " +
                     "Filtra países con nombres compuestos (más de una palabra) y devuelve un país aleatorio junto con los usuarios."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Datos inspeccionados exitosamente",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = InspectionResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "500", 
            description = "Error al procesar la solicitud",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiErrorResponse.class)
            )
        )
    })
    public Mono<InspectionResponse> inspect() {
        return inspectionService.inspectData();
    }
}
