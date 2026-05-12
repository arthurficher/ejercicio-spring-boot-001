package com.sodep.ejercicio_spring_001.service;

import com.sodep.ejercicio_spring_001.dto.ApiErrorResponse;
import com.sodep.ejercicio_spring_001.dto.ReqresUsersResponse;
import com.sodep.ejercicio_spring_001.exception.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Service
public class ReqresService {

    private static final Logger log = LoggerFactory.getLogger(ReqresService.class);
    private final WebClient webClient;

    public ReqresService(WebClient.Builder webClientBuilder,
                         @Value("${api.reqres.base-url}") String baseUrl) {
        // Configura la URL base desde properties
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
    }

    public Mono<String> getUsers(String apiKey) {
        log.info("Llamando a Reqres API con x-api-key: {}", apiKey.isEmpty() ? "[vacío]" : "[presente]");
        
        return this.webClient.get()
                .uri("/users")
                .header("x-api-key", apiKey) // header requerido
                .retrieve()
                // Captura errores 400 (Bad Request), 401 (Unauthorized) y 403 (Forbidden)
                .onStatus(
                    status -> status.value() == 400 || status.value() == 401 || status.value() == 403,
                    response -> response.bodyToMono(ApiErrorResponse.class)
                    .map(errorBody -> {
                        String hint = (errorBody != null && errorBody.hint() != null)
                            ? errorBody.hint()
                            : "No se proporcionó información adicional";
                        String message = String.format(
                            "Error %d: %s",
                            response.statusCode().value(),
                            switch (response.statusCode().value()) {
                                case 401 -> "No autorizado - verifica el x-api-key";
                                case 403 -> "Acceso prohibido - API key inválida o revocada";
                                default -> "Solicitud incorrecta";
                            }
                        );
                        log.error("Error de API: {} - Hint: {}", message, hint);
                        return new ApiException(message, hint);
                    })
                    .defaultIfEmpty(new ApiException(
                        String.format("Error %d: %s",
                            response.statusCode().value(),
                            switch (response.statusCode().value()) {
                                case 401 -> "No autorizado - verifica el x-api-key";
                                case 403 -> "Acceso prohibido - API key inválida o revocada";
                                default -> "Solicitud incorrecta";
                            }
                        ),
                        "No se pudo extraer el hint"
                    ))
                    .flatMap(Mono::error)
                )
                .bodyToMono(String.class)
                .doOnSuccess(response -> log.info("Respuesta exitosa de Reqres API"))
                .doOnError(error -> {
                    if (!(error instanceof ApiException)) {
                        log.error("Error inesperado al llamar Reqres API", error);
                    }
                })
                .onErrorResume(e -> {
                    // Si no es nuestra ApiException, lo convierte
                    if (e instanceof ApiException) {
                        return Mono.error(e);
                    }
                    if (e instanceof WebClientResponseException) {
                        WebClientResponseException wcre = (WebClientResponseException) e;
                        log.error("Error HTTP {}: {}", wcre.getStatusCode(), wcre.getResponseBodyAsString());
                        return Mono.error(new ApiException(
                                "Error en la comunicación con Reqres API",
                                "Código de estado: " + wcre.getStatusCode()
                        ));
                    }
                    log.error("Error general al consumir API", e);
                    return Mono.error(new ApiException(
                            "Error al comunicarse con Reqres API",
                            e.getMessage() != null ? e.getMessage() : "Error desconocido"
                    ));
                });
    }
    
    /**
     * Obtiene los usuarios desde Reqres devolviendo el objeto tipado.
     * No requiere API key, la API real no valida autenticación.
     * Si falla, devuelve datos de ejemplo para demostración.
     */
    public Mono<ReqresUsersResponse> getUsersTyped() {
        log.info("Obteniendo usuarios desde Reqres API");
        
        return this.webClient.get()
                .uri("/users")
                .retrieve()
                .bodyToMono(ReqresUsersResponse.class)
                .doOnSuccess(response -> log.info("Obtenidos {} usuarios desde Reqres", response.data().size()))
                .doOnError(error -> log.error("Error al obtener usuarios desde Reqres: {}", error.getMessage()))
                .onErrorResume(e -> {
                    log.warn("Reqres no disponible ({}), usando datos de ejemplo", e.getMessage());
                    // Devuelve datos de ejemplo para demostración
                    return Mono.just(createMockUsersResponse());
                });
    }
    
    /**
     * Crea una respuesta mock con usuarios de ejemplo.
     * Se usa cuando la API de Reqres no está disponible.
     */
    private ReqresUsersResponse createMockUsersResponse() {
        var users = java.util.List.of(
            new ReqresUsersResponse.UserData(1L, "george.bluth@reqres.in", "George", "Bluth", 
                "https://reqres.in/img/faces/1-image.jpg"),
            new ReqresUsersResponse.UserData(2L, "janet.weaver@reqres.in", "Janet", "Weaver",
                "https://reqres.in/img/faces/2-image.jpg"),
            new ReqresUsersResponse.UserData(3L, "emma.wong@reqres.in", "Emma", "Wong",
                "https://reqres.in/img/faces/3-image.jpg"),
            new ReqresUsersResponse.UserData(4L, "eve.holt@reqres.in", "Eve", "Holt",
                "https://reqres.in/img/faces/4-image.jpg"),
            new ReqresUsersResponse.UserData(5L, "charles.morris@reqres.in", "Charles", "Morris",
                "https://reqres.in/img/faces/5-image.jpg"),
            new ReqresUsersResponse.UserData(6L, "tracey.ramos@reqres.in", "Tracey", "Ramos",
                "https://reqres.in/img/faces/6-image.jpg")
        );
        
        log.info("Devolviendo {} usuarios mock", users.size());
        return new ReqresUsersResponse(1, 6, 12, 2, users);
    }
}