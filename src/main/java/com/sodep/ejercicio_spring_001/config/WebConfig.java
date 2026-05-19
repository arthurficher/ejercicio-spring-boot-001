package com.sodep.ejercicio_spring_001.config;

import com.sodep.ejercicio_spring_001.interceptor.TraceabilityInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuración de Spring MVC.
 * Aquí se registran interceptores, CORS, formatters, etc.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    private final TraceabilityInterceptor traceabilityInterceptor;
    
    // Inyección del interceptor vía constructor
    public WebConfig(TraceabilityInterceptor traceabilityInterceptor) {
        this.traceabilityInterceptor = traceabilityInterceptor;
    }
    
    /**
     * Registra los interceptores que se van a usar.
     * 
     * @param registry Registro donde se añaden los interceptores
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(traceabilityInterceptor)
            .addPathPatterns("/api/**")      // Aplicar a todas las rutas que empiecen con /api/
            .excludePathPatterns(            // EXCLUIR estas rutas
                "/api-docs/**",              // Swagger API docs
                "/swagger-ui/**",            // Swagger UI
                "/swagger-ui.html"           // Swagger UI HTML
            );
    }
}