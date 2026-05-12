package com.sodep.ejercicio_spring_001.service;

import com.sodep.ejercicio_spring_001.dto.InspectionResponse;
import com.sodep.ejercicio_spring_001.dto.ReqresUsersResponse;
import com.sodep.ejercicio_spring_001.dto.UserInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Random;

/**
 * Servicio orquestador que combina datos de fuentes REST y SOAP.
 * Implementa la lógica de negocio usando Streams de Java 21.
 */
@Service
public class InspectionService {

    private static final Logger log = LoggerFactory.getLogger(InspectionService.class);
    
    private final ReqresService reqresService;
    private final CountryInfoService countryInfoService;
    private final Random random = new Random();

    public InspectionService(ReqresService reqresService, CountryInfoService countryInfoService) {
        this.reqresService = reqresService;
        this.countryInfoService = countryInfoService;
    }

    /**
     * Obtiene datos combinados de usuarios (REST) y países (SOAP).
     * Filtra países con nombres compuestos (más de una palabra) usando Streams.
     * @return Mono con la respuesta combinada
     */
    public Mono<InspectionResponse> inspectData() {
        log.info("Iniciando inspección de datos desde fuentes REST y SOAP");
        
        // Obtener usuarios de forma asíncrona
        Mono<ReqresUsersResponse> usersMono = reqresService.getUsersTyped();
        
        // Obtener países de forma síncrona (el servicio SOAP es bloqueante)
        // En un escenario real, esto se ejecutaría en un hilo separado
        List<String> allCountries = countryInfoService.getAllCountryNames();
        
        // Filtrar países compuestos usando Streams de Java 21
        List<String> compositeCountries = allCountries.stream()
                .filter(country -> country.contains(" "))  // Nombres con espacios (compuestos)
                .toList();
        
        log.info("Países compuestos encontrados: {} de {}", compositeCountries.size(), allCountries.size());
        
        // Seleccionar un país aleatorio de los compuestos
        String randomCountry = compositeCountries.isEmpty() 
                ? "No hay países compuestos" 
                : compositeCountries.get(random.nextInt(compositeCountries.size()));
        
        // Combinar con los usuarios de forma reactiva
        return usersMono.map(usersResponse -> {
            List<UserInfo> users = usersResponse.data().stream()
                    .map(userData -> new UserInfo(
                            userData.id(),
                            userData.email(),
                            userData.first_name(),
                            userData.last_name(),
                            userData.avatar()
                    ))
                    .toList();
            
            return new InspectionResponse(
                    users,
                    randomCountry,
                    users.size(),
                    compositeCountries.size()
            );
        });
    }
}
