package com.sodep.ejercicio_spring_001.service;

import com.sodep.ejercicio_spring_001.dto.FullInspectionResponse;
import com.sodep.ejercicio_spring_001.dto.ReqresUsersResponse;
import com.sodep.ejercicio_spring_001.dto.RiskEvaluationResult;
import com.sodep.ejercicio_spring_001.dto.UserInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Random;

/**
 * Servicio orquestador que combina las tres fuentes de datos:
 * 1. REST - Usuarios desde Reqres API
 * 2. SOAP - Países desde servicio SOAP
 * 3. Base de Datos Oracle - Evaluación de riesgo
 * 
 * Implementa el flujo secuencial limpio.
 */
@Service
public class OrchestrationService {
    
    private static final Logger log = LoggerFactory.getLogger(OrchestrationService.class);
    
    private final ReqresService reqresService;
    private final CountryInfoService countryInfoService;
    private final RiskEvaluationService riskEvaluationService;
    private final Random random = new Random();
    
    public OrchestrationService(
        ReqresService reqresService,
        CountryInfoService countryInfoService,
        RiskEvaluationService riskEvaluationService
    ) {
        this.reqresService = reqresService;
        this.countryInfoService = countryInfoService;
        this.riskEvaluationService = riskEvaluationService;
    }
    
    /**
     * Orquesta las tres llamadas de manera secuencial:
     * 1. Obtiene usuarios desde REST
     * 2. Obtiene países desde SOAP
     * 3. Calcula riesgo desde BD Oracle
     * 
     * @return Mono con la respuesta completa orquestada
     */
    public Mono<FullInspectionResponse> orchestrateFullInspection() {
        log.info("=== INICIO ORQUESTACIÓN COMPLETA ===");
        
        // PASO 1: Consumir usuario (REST)
        log.info("[PASO 1/3] Consumiendo usuarios desde API REST");
        Mono<ReqresUsersResponse> usersMono = reqresService.getUsersTyped();
        
        return usersMono.flatMap(usersResponse -> {
            // Seleccionar un usuario aleatorio
            List<Integer> validIds = List.of(1, 2, 3);
            ReqresUsersResponse.UserData userData = usersResponse.data().stream()
                .filter(user -> validIds.contains(user.id().intValue()))
                .findAny()
                .orElse(usersResponse.data().get(0));
            
            if (userData == null) {
                log.error("No se obtuvieron usuarios desde la API REST");
                return Mono.error(new RuntimeException("No hay usuarios disponibles"));
            }
            
            UserInfo selectedUser = new UserInfo(
                userData.id(),
                userData.email(),
                userData.first_name(),
                userData.last_name(),
                userData.avatar()
            );
            
            log.info("[PASO 1/3] ✓ Usuario seleccionado: {} (ID: {})", 
                selectedUser.firstName() + " " + selectedUser.lastName(), 
                selectedUser.id());
            
            // PASO 2: Consumir país (SOAP)
            log.info("[PASO 2/3] Consumiendo países desde servicio SOAP");
            List<String> allCountries = countryInfoService.getAllCountryNames();
            
            // Filtrar países compuestos (más de una palabra)
            List<String> compositeCountries = allCountries.stream()
                .filter(country -> country.contains(" "))
                .toList();
            
            String selectedCountry = compositeCountries.isEmpty()
                ? "United States"  // Default fallback
                : compositeCountries.get(random.nextInt(compositeCountries.size()));
            
            log.info("[PASO 2/3] ✓ País seleccionado: {} (de {} países compuestos)", 
                selectedCountry, compositeCountries.size());
            
            // Extraer código de país (primeras 2 letras, simplificado)
            String countryCode = extractCountryCode(selectedCountry);
            
            // PASO 3: Calcular riesgo (Base de Datos)
            log.info("[PASO 3/3] Calculando riesgo desde BD Oracle - Usuario: {}, País: {}", 
                selectedUser.id(), countryCode);
            
            try {
                RiskEvaluationResult riskResult = riskEvaluationService.calcularRiesgo(
                    selectedUser.id(),
                    countryCode
                );
                
                log.info("[PASO 3/3] ✓ Riesgo calculado - Score: {}, Estado: {}", 
                    riskResult.scoreRiesgo(), riskResult.estadoValidacion());
                
                log.info("=== ORQUESTACIÓN COMPLETADA EXITOSAMENTE ===");
                
                return Mono.just(new FullInspectionResponse(
                    selectedUser,
                    selectedCountry,
                    riskResult,
                    compositeCountries,
                    compositeCountries.size()
                ));
                
            } catch (Exception e) {
                log.error("[PASO 3/3] ✗ Error al calcular riesgo: {}", e.getMessage());
                // Propagar la excepción para que sea manejada por @RestControllerAdvice
                return Mono.error(e);
            }
        });
    }
    
    /**
     * Extrae un código de país aproximado desde el nombre completo.
     * Simplificación para el ejercicio.
     */
    private String extractCountryCode(String countryName) {
        // Mapeo simple de ejemplos comunes
        return switch (countryName) {
            case "United States" -> "US";
            case "United Kingdom" -> "GB";
            case "South Africa" -> "ZA";
            case "New Zealand" -> "NZ";
            case "Saudi Arabia" -> "SA";
            case "Costa Rica" -> "CR";
            case "Puerto Rico" -> "PR";
            case "El Salvador" -> "SV";
            default -> countryName.substring(0, Math.min(2, countryName.length())).toUpperCase();
        };
    }
}