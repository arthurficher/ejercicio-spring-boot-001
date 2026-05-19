package com.sodep.ejercicio_spring_001.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.UUID;

/**
 * Interceptor para añadir trazabilidad básica a las peticiones HTTP.
 * Genera un traceId único por petición y mide el tiempo de respuesta.
 */
@Component
public class TraceabilityInterceptor implements HandlerInterceptor {
    
    private static final Logger log = LoggerFactory.getLogger(TraceabilityInterceptor.class);
    
    // Nombres de atributos que se usarán en el request
    private static final String TRACE_ID_ATTRIBUTE = "traceId";
    private static final String START_TIME_ATTRIBUTE = "startTime";
    
    // Nombre del header HTTP que se enviará al cliente
    private static final String TRACE_ID_HEADER = "X-Trace-Id";
    
    /**
     * Se ejecuta ANTES de que la petición llegue al controlador.
     * Aquí se genera el traceId y se guarda el tiempo de inicio.
     * 
     * @return true para continuar con la petición, false para detenerla
     */
    @Override
    public boolean preHandle(HttpServletRequest request, 
                            HttpServletResponse response, 
                            Object handler) throws Exception {
        
        // 1. Genera un UUID único para esta petición
        String traceId = UUID.randomUUID().toString();
        
        // 2. Guarda el tiempo de inicio (en milisegundos desde epoch)
        long startTime = System.currentTimeMillis();
        
        // 3. Guarda ambos valores como atributos del request
        //    Estos atributos están disponibles durante todo el ciclo de vida de la petición
        request.setAttribute(TRACE_ID_ATTRIBUTE, traceId);
        request.setAttribute(START_TIME_ATTRIBUTE, startTime);
        
        // 4. Añade el traceId como header de respuesta
        //    El cliente podrá ver este header y usarlo para seguimiento
        response.setHeader(TRACE_ID_HEADER, traceId);
        
        // 5. Log de inicio de petición
        log.info("[{}] Iniciando petición: {} {}", 
            traceId, 
            request.getMethod(),    // GET, POST, PUT, DELETE, etc.
            request.getRequestURI() // /api/users, /api/inspection, etc.
        );
        
        // 6. Retornar true para continuar con la petición
        return true;
    }
    
    /**
     * Se ejecuta DESPUÉS de que el controlador haya procesado la petición
     * y se haya enviado la respuesta al cliente.
     * Aquí se calcula el tiempo total y se loguea el resultado.
     */
    @Override
    public void afterCompletion(HttpServletRequest request, 
                               HttpServletResponse response, 
                               Object handler, 
                               Exception ex) throws Exception {
        
        // 1. Recupera los atributos que guardamos en preHandle
        String traceId = (String) request.getAttribute(TRACE_ID_ATTRIBUTE);
        Long startTime = (Long) request.getAttribute(START_TIME_ATTRIBUTE);
        
        // 2. Validación: por si acaso el preHandle no se ejecutó correctamente
        if (traceId == null || startTime == null) {
            log.warn("No se encontraron atributos de trazabilidad en la petición");
            return;
        }
        
        // 3. Calcula el tiempo total de ejecución
        long endTime = System.currentTimeMillis();
        long executionTime = endTime - startTime;
        
        // 4. Obtiene el código de estado HTTP de la respuesta
        int statusCode = response.getStatus();
        
        // 5. Log de finalización con todos los detalles
        log.info("[{}] Petición finalizada: {} {} - Status: {} - Tiempo: {} ms", 
            traceId,
            request.getMethod(),
            request.getRequestURI(),
            statusCode,             // 200, 404, 500, etc.
            executionTime
        );
        
        // 6. Si hubo una excepción, loguearla
        if (ex != null) {
            log.error("[{}] Excepción durante la petición: {}", 
                traceId, 
                ex.getMessage(), 
                ex
            );
        }
    }
}