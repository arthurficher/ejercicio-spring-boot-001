package com.sodep.ejercicio_spring_001.dto;

import java.util.List;

/**
 * Record para la respuesta combinada de usuarios y países.
 * Utiliza Java 21 Records para inmutabilidad.
 */
public record InspectionResponse(
    List<UserInfo> users,
    String randomCountry,
    int totalUsers,
    int totalCompositeCountries
) {
}
