package com.sodep.ejercicio_spring_001.service;

import com.sodep.ejercicio_spring_001.dto.RiskEvaluationResult;
import com.sodep.ejercicio_spring_001.exception.RiskCalculationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.util.Map;

/**
 * Servicio para evaluar el riesgo de usuarios mediante el procedimiento almacenado
 * PKG_EVALUACION.SP_CALCULAR_RIESGO en Oracle.
 */
@Service
public class RiskEvaluationService {
    
    private static final Logger log = LoggerFactory.getLogger(RiskEvaluationService.class);
    private final SimpleJdbcCall jdbcCall;
    
    /**
     * Constructor que configura el SimpleJdbcCall para invocar el stored procedure.
     * 
     * @param dataSource DataSource configurado por Spring Boot
     */
    public RiskEvaluationService(DataSource dataSource) {
        this.jdbcCall = new SimpleJdbcCall(dataSource)
            .withCatalogName("PKG_EVALUACION")         // Nombre del paquete
            .withProcedureName("SP_CALCULAR_RIESGO")   // Nombre del procedimiento
            .declareParameters(
                // Parámetros de entrada
                new org.springframework.jdbc.core.SqlParameter("p_id_usuario", java.sql.Types.NUMERIC),
                new org.springframework.jdbc.core.SqlParameter("p_codigo_pais", java.sql.Types.VARCHAR),
                // Parámetros de salida
                new org.springframework.jdbc.core.SqlOutParameter("p_score_riesgo", java.sql.Types.NUMERIC),
                new org.springframework.jdbc.core.SqlOutParameter("p_estado_validacion", java.sql.Types.VARCHAR)
            );
        
        log.info("RiskEvaluationService inicializado correctamente");
    }
    
    /**
     * Calcula el riesgo de un usuario para un país específico.
     * 
     * @param idUsuario ID del usuario a evaluar
     * @param codigoPais Código del país (ej: "US", "BR", "AR")
     * @return RiskEvaluationResult con el score y estado de validación
     * @throws RiskCalculationException si hay error en el cálculo
     */
    public RiskEvaluationResult calcularRiesgo(Long idUsuario, String codigoPais) {
        log.info("Iniciando cálculo de riesgo para usuario {} en país {}", idUsuario, codigoPais);
        
        // Validaciones de entrada
        if (idUsuario == null || idUsuario <= 0) {
            throw new RiskCalculationException(
                "ID de usuario inválido", 
                "INVALID_USER_ID"
            );
        }
        
        if (codigoPais == null || codigoPais.trim().isEmpty()) {
            throw new RiskCalculationException(
                "Código de país inválido", 
                "INVALID_COUNTRY_CODE"
            );
        }
        
        try {
            // Preparar parámetros de entrada
            Map<String, Object> inParams = Map.of(
                "p_id_usuario", idUsuario,
                "p_codigo_pais", codigoPais
            );
            
            // Ejecutar el procedimiento almacenado
            log.debug("Ejecutando SP con parámetros: {}", inParams);
            Map<String, Object> result = jdbcCall.execute(inParams);
            
            // Extraer parámetros de salida
            Integer scoreRiesgo = extractNumericValue(result, "p_score_riesgo");
            String estadoValidacion = extractStringValue(result, "p_estado_validacion");
            
            log.info("Riesgo calculado exitosamente - Score: {}, Estado: {}", 
                scoreRiesgo, estadoValidacion);
            
            return new RiskEvaluationResult(scoreRiesgo, estadoValidacion);
            
        } catch (DataAccessException e) {
            log.error("Error de acceso a datos al calcular riesgo", e);
            throw new RiskCalculationException(
                "Error al acceder a la base de datos para calcular riesgo",
                "DB_ACCESS_ERROR",
                e
            );
        } catch (Exception e) {
            log.error("Error inesperado al calcular riesgo", e);
            throw new RiskCalculationException(
                "Error inesperado al calcular riesgo",
                "UNEXPECTED_ERROR",
                e
            );
        }
    }
    
    /**
     * Extrae un valor numérico del Map de resultados de manera segura.
     */
    private Integer extractNumericValue(Map<String, Object> result, String paramName) {
        Object value = result.get(paramName);
        if (value == null) {
            log.warn("Parámetro {} es null", paramName);
            return null;
        }
        
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        
        log.warn("Parámetro {} no es numérico: {}", paramName, value.getClass());
        return null;
    }
    
    /**
     * Extrae un valor String del Map de resultados de manera segura.
     */
    private String extractStringValue(Map<String, Object> result, String paramName) {
        Object value = result.get(paramName);
        return value != null ? value.toString() : null;
    }
}
