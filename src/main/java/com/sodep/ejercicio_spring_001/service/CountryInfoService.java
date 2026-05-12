package com.sodep.ejercicio_spring_001.service;

import com.sodep.ejercicio_spring_001.soap.generated.ArrayOftCountryCodeAndName;
import com.sodep.ejercicio_spring_001.soap.generated.CountryInfoServiceSoapType;
import com.sodep.ejercicio_spring_001.soap.generated.TCountryCodeAndName;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Servicio para consumir el SOAP Web Service de información de países.
 * Utiliza las clases generadas por wsdl2java (wsimport equivalente).
 */
@Component
public class CountryInfoService {

    private static final Logger log = LoggerFactory.getLogger(CountryInfoService.class);
    
    @Value("${api.soap.country-info.wsdl}")
    private String wsdlUrl;

    /**
     * Obtiene la lista de nombres de todos los países desde el servicio SOAP.
     * Utiliza las clases generadas automáticamente desde el WSDL.
     * @return Lista de nombres de países
     */
    public List<String> getAllCountryNames() {
        try {
            log.info("Llamando al servicio SOAP de CountryInfo usando clases generadas");
            
            // Crea el servicio usando las clases generadas por wsdl2java
            URL wsdl = new URL(wsdlUrl);
            com.sodep.ejercicio_spring_001.soap.generated.CountryInfoService service = 
                new com.sodep.ejercicio_spring_001.soap.generated.CountryInfoService(wsdl);
            
            // Obtiene el port (endpoint)
            CountryInfoServiceSoapType port = service.getCountryInfoServiceSoap();
            
            // Llama al método del servicio - retorna ArrayOftCountryCodeAndName
            ArrayOftCountryCodeAndName response = port.listOfCountryNamesByName();
            
            // Extrae los nombres de países
            List<String> countryNames = new ArrayList<>();
            if (response != null && response.getTCountryCodeAndName() != null) {
                List<TCountryCodeAndName> countries = response.getTCountryCodeAndName();
                
                for (TCountryCodeAndName country : countries) {
                    if (country.getSName() != null && !country.getSName().isBlank()) {
                        countryNames.add(country.getSName());
                    }
                }
            }
            
            log.info("Se obtuvieron {} países desde el servicio SOAP", countryNames.size());
            return countryNames;
            
        } catch (MalformedURLException e) {
            log.error("URL del WSDL mal formada: {}", wsdlUrl, e);
            throw new RuntimeException("Error en la configuración del servicio SOAP", e);
        } catch (Exception e) {
            log.error("Error al llamar al servicio SOAP de CountryInfo", e);
            throw new RuntimeException("Error al obtener países desde el servicio SOAP", e);
        }
    }
}
