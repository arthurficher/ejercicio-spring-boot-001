package com.sodep.ejercicio_spring_001.dto;

import java.util.List;

/**
 * Record para mapear la respuesta de la API Reqres (/users).
 * Utiliza Java 21 Records para inmutabilidad.
 */
public record ReqresUsersResponse(
    int page,
    int per_page,
    int total,
    int total_pages,
    List<UserData> data
) {
    
    public record UserData(
        Long id,
        String email,
        String first_name,
        String last_name,
        String avatar
    ) {
    }
}
