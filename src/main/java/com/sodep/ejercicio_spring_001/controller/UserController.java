package com.sodep.ejercicio_spring_001.controller;

import com.sodep.ejercicio_spring_001.dto.ApiErrorResponse;
import com.sodep.ejercicio_spring_001.dto.ReqresUsersResponse;
import com.sodep.ejercicio_spring_001.service.ReqresService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
@Tag(name = "Users", description = "API para obtener información de usuarios desde Reqres")
public class UserController {

    private final ReqresService reqresService;

    public UserController(ReqresService reqresService) {
        this.reqresService = reqresService;
    }

    /**
     * Endpoint para obtener usuarios de la API Reqres
     * @param apiKey - Header x-api-key requerido por la API externa (opcional para testing)
     * @return Mono con la lista de usuarios o error con hint
     */
    @GetMapping("/users")
    @Operation(
        summary = "Obtener usuarios",
        description = "Obtiene la lista de usuarios desde la API REST de Reqres. " +
                     "Requiere el header x-api-key (aunque Reqres no lo valida realmente)."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Usuarios obtenidos exitosamente",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ReqresUsersResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "No autorizado - x-api-key inválido o faltante",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Prohibido - acceso denegado",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Error interno del servidor",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiErrorResponse.class)
            )
        )
    })
    public Mono<String> getUsers(
            @Parameter(description = "API Key para autenticación (header)", required = false)
            @RequestHeader(value = "x-api-key", required = false, defaultValue = "") String apiKey) {
        return reqresService.getUsers(apiKey);
    }
}
