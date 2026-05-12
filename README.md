# Ejercicio Spring Boot - 001: Integrador de Servicios Híbridos (REST & SOAP)

## Descripción del Proyecto

Este proyecto es una aplicación Spring Boot que integra servicios REST y SOAP, implementando las mejores prácticas de Java 21 incluyendo Virtual Threads, Records, Streams modernos y documentación OpenAPI.

---

## Implementación Completa

### **Parte A: Integración REST con WebClient** ✅

**Objetivo:** Consumir la API de usuarios de https://reqres.in/api/users con manejo avanzado de errores.

**Características implementadas:**
- WebClient configurado con URL base externa (`api.reqres.base-url`)
- Envío de header `x-api-key` en cada petición
- Manejo de errores 400, 401 y 403 con extracción del campo `hint`
- Propagación de errores mediante `ApiException` personalizada
- `GlobalExceptionHandler` para formatear respuestas de error
- Logs detallados con SLF4J
- Uso de Java 21 Switch Expressions

**Archivos clave:**
- [`ReqresService.java`](src/main/java/com/sodep/ejercicio_spring_001/service/ReqresService.java)
- [`UserController.java`](src/main/java/com/sodep/ejercicio_spring_001/controller/UserController.java)
- [`ApiException.java`](src/main/java/com/sodep/ejercicio_spring_001/exception/ApiException.java)
- [`GlobalExceptionHandler.java`](src/main/java/com/sodep/ejercicio_spring_001/exception/GlobalExceptionHandler.java)

---

### **Parte B: Integración SOAP con wsdl2java**

**Objetivo:** Consumir el servicio SOAP de información de países usando clases generadas automáticamente.

**Características implementadas:**
- Plugin Gradle `wsdl2java` v2.0.2 (equivalente a wsimport)
- WSDL descargado en `src/main/resources/wsdl/`
- Generación automática de clases Java desde WSDL
- Clases generadas en `build/generated/sources/wsdl2java/java/`
- Consumo del WSDL: `http://webservices.oorsprong.org/websamples.countryinfo/CountryInfoService.wso?wsdl`
- URL del endpoint externalizada (`api.soap.country-info.wsdl`)
- Integración con Jakarta namespace (Spring Boot 3.x)

**Archivos clave:**
- [`CountryInfoService.java`](src/main/java/com/sodep/ejercicio_spring_001/service/CountryInfoService.java)
- [`build.gradle`](build.gradle) (configuración del plugin wsdl2java)
- `src/main/resources/wsdl/CountryInfoService.wsdl`
- Clases generadas: `CountryInfoServiceSoapType`, `ArrayOftCountryCodeAndName`, `TCountryCodeAndName`

**Nota:** Se utiliza el plugin `wsdl2java` que funciona como wsimport moderno, compatible con Java 21 y Jakarta EE.

---

### **Parte C: Lógica de Negocio y Java 21**

**Objetivo:** Endpoint orquestador que combina REST + SOAP con procesamiento moderno de Java 21.

**Características implementadas:**
- Endpoint `/api/inspection` que orquesta ambas fuentes
- Filtrado de países usando Streams de Java 21 (`.toList()`)
- Selección aleatoria de país compuesto
- Combinación asíncrona de datos usando Project Reactor
- **Todos los DTOs son Java Records** (inmutabilidad)
- Documentación completa con OpenAPI/Swagger

**Archivos clave:**
- [`InspectionController.java`](src/main/java/com/sodep/ejercicio_spring_001/controller/InspectionController.java)
- [`InspectionService.java`](src/main/java/com/sodep/ejercicio_spring_001/service/InspectionService.java)
- [`InspectionResponse.java`](src/main/java/com/sodep/ejercicio_spring_001/dto/InspectionResponse.java) (Record)
- [`UserInfo.java`](src/main/java/com/sodep/ejercicio_spring_001/dto/UserInfo.java) (Record)
- [`ReqresUsersResponse.java`](src/main/java/com/sodep/ejercicio_spring_001/dto/ReqresUsersResponse.java) (Record)

---

## Criterios Adicionales Implementados

### 1. Virtual Threads (Java 21)
```properties
spring.threads.virtual.enabled=true
```
Configurado en `application.properties` para utilizar Virtual Threads de Java 21 en todas las peticiones HTTP.

### 2. Inmutabilidad con Records
Todos los DTOs están implementados como **Java Records**:
- `ApiErrorResponse`
- `InspectionResponse`
- `UserInfo`
- `ReqresUsersResponse`

### 3. Externalización de URLs
Todas las URLs están en `application.properties`:
```properties
api.reqres.base-url=https://reqres.in/api
api.soap.country-info.endpoint=http://webservices.oorsprong.org/websamples.countryinfo/CountryInfoService.wso
```

### 4. Clean Code
- Toda comunicación externa vía WebClient (REST) y clases generadas SOAP
- Separación de responsabilidades: Controllers, Services, DTOs, Exceptions
- Inyección de dependencias por constructor
- Logs estructurados

### 5. Documentación OpenAPI Completa
Accesible en: `http://localhost:8080/swagger-ui.html`

- Endpoints documentados con `@Operation`, `@ApiResponses`
- Schemas automáticos desde Java Records
- Respuestas de error documentadas (401, 403, 500) con `ApiErrorResponse`
- Tags organizados: "Users" e "Inspection"
- Especificación disponible en `/api-docs` (JSON) y `/api-docs.yaml`

---

## Cómo Ejecutar el Proyecto

### Prerrequisitos
- Java 21 (via SDKMAN: `21.0.9-tem`)
- Gradle 9.2.1 (via SDKMAN)

### Activar el Entorno
```bash
cd /home/sysadmin/Documentos/cursos/spring/ejercicio-spring-001
source $HOME/.sdkman/bin/sdkman-init.sh
sdk env
```

Deberías ver:
```
Using java version 21.0.9-tem in this shell.
Using gradle version 9.2.1 in this shell.
```

### Compilar
```bash
./gradlew clean build
```

**Nota:** Este comando también ejecuta automáticamente el plugin `wsdl2java` que:
1. Lee el WSDL de `src/main/resources/wsdl/CountryInfoService.wsdl`
2. Genera clases Java en `build/generated/sources/wsdl2java/java/`
3. Las incluye en el classpath para compilación

### Ejecutar
```bash
./gradlew bootRun
```

La aplicación iniciará en: `http://localhost:8080`

---

## Endpoints Disponibles

### 1. **GET /api/users** - Obtener usuarios desde Reqres
```bash
# Sin header (genera error con hint)
curl -v http://localhost:8080/api/users

# Con header
curl -v -H "x-api-key: mi-clave" http://localhost:8080/api/users
```

**Respuesta de error (con hint extraído):**
```json
{
  "error": "Error 403: Acceso prohibido - API key inválida o revocada",
  "hint": "Check that your API key is correct and not expired."
}
```

---

### 2. **GET /api/inspection** - Endpoint Orquestador (REST + SOAP)

Este es el endpoint principal que combina ambas fuentes de datos.

```bash
curl http://localhost:8080/api/inspection
```

**Respuesta:**
```json
{
  "users": [
    {
      "id": 1,
      "email": "george.bluth@reqres.in",
      "firstName": "George",
      "lastName": "Bluth",
      "avatar": "https://reqres.in/img/faces/1-image.jpg"
    },
    ...
  ],
  "randomCountry": "United States",
  "totalUsers": 6,
  "totalCompositeCountries": 42
}
```

**Descripción:**
- Obtiene usuarios desde la API REST de Reqres
- Obtiene todos los países desde el servicio SOAP
- Filtra países con nombres compuestos (más de una palabra)
- Devuelve un país aleatorio de los compuestos junto con los usuarios

---

### 3. **Documentación OpenAPI/Swagger**

Accede a la documentación interactiva:
```
http://localhost:8080/swagger-ui.html
```

Puedes probar todos los endpoints directamente desde la interfaz de Swagger.

---

## Estructura del Proyecto

```
ejercicio-spring-001/
├── .sdkmanrc                                    # Versiones de Java y Gradle
├── build.gradle                                 # Configuración de Gradle + dependencias
├── src/main/
│   ├── java/com/sodep/ejercicio_spring_001/
│   │   ├── EjercicioSpring001Application.java # Clase principal
│   │   ├── controller/
│   │   │   ├── UserController.java            # Endpoint REST /api/users
│   │   │   └── InspectionController.java      # Endpoint orquestador /api/inspection
│   │   ├── service/
│   │   │   ├── ReqresService.java             # Cliente REST para Reqres
│   │   │   ├── CountryInfoService.java        # Cliente SOAP para países
│   │   │   └── InspectionService.java         # Lógica de orquestación
│   │   ├── dto/
│   │   │   ├── ApiErrorResponse.java          # Record para errores (con hint)
│   │   │   ├── InspectionResponse.java        # Record para respuesta combinada
│   │   │   ├── UserInfo.java                  # Record para usuarios
│   │   │   └── ReqresUsersResponse.java       # Record para respuesta de Reqres
│   │   └── exception/
│   │       ├── ApiException.java              # Excepción personalizada
│   │       └── GlobalExceptionHandler.java    # Manejo global de errores
│   └── resources/
│       └── application.properties             # Configuración (Virtual Threads, URLs)
└── TESTING.md                                 # Guía de pruebas anterior
```

---

## Tecnologías Utilizadas

- **Java 21** (Virtual Threads, Records, Switch Expressions, Streams)
- **Spring Boot 3.5.10**
- **Spring WebFlux** (WebClient reactor para REST)
- **JAX-WS 4.0.2 + Jakarta XML WS API** (Cliente SOAP)
- **wsdl2java Gradle Plugin 2.0.2** (Generación de clases desde WSDL)
- **Apache CXF 4.0.2** (Implementación JAX-WS)
- **Project Reactor** (Programación reactiva)
- **SpringDoc OpenAPI 2.8.17** (Documentación automática)
- **SLF4J** (Logging)
- **Gradle 9.2.1** (Build Tool)

---

## Conceptos Aplicados

### 1. **Java 21 Features**
```java
// Switch Expressions
String message = switch (status) {
    case 401 -> "No autorizado";
    case 403 -> "Prohibido";
    default -> "Error";
};

// Records (inmutabilidad automática)
public record UserInfo(Long id, String email, String firstName, String lastName, String avatar) {}

// Streams con toList()
List<String> composite = countries.stream()
    .filter(c -> c.contains(" "))
    .toList();
```

### 2. **Programación Reactiva**
```java
public Mono<InspectionResponse> inspectData() {
    Mono<ReqresUsersResponse> usersMono = reqresService.getUsersTyped();
    
    return usersMono.map(users -> {
        // Procesar de forma reactiva
        return new InspectionResponse(...);
    });
}
```

### 3. **Manejo Avanzado de Errores**
- Extracción del campo `hint` desde respuestas de error
- Propagación mediante excepciones tipadas
- Handler global con respuestas formateadas

### 4. **SOAP con wsdl2java**
Generación automática de clases desde WSDL usando el plugin `wsdl2java`, compatible con Java 21 y Jakarta EE. El plugin se ejecuta automáticamente durante `./gradlew build` y genera todas las clases necesarias en `build/generated/`.

---

## Notas Importantes

### Sobre la API Reqres
**IMPORTANTE:** La API pública de Reqres (https://reqres.in) **NO requiere autenticación real**. 

**Comportamiento actual:**
- Sin header `x-api-key`: Devuelve los datos exitosamente (200 OK)
- Con header inválido: Devuelve error 403 con hint (simulado por la API)

El código está correctamente implementado para extraer el `hint` cuando la API devuelve errores 400/401/403.

### Sobre Virtual Threads
Los Virtual Threads se activan automáticamente en Spring Boot 3.x con la propiedad:
```properties
spring.threads.virtual.enabled=true
```

---

## Pruebas

### Prueba Completa del Flujo
```bash
# 1. Verificar entorno
sdk env

# 2. Compilar
./gradlew clean build

# 3. Ejecutar
./gradlew bootRun

# 4. En otra terminal, probar endpoints
curl http://localhost:8080/api/inspection | jq .
```

### Verificar Virtual Threads
Los logs mostrarán threads con nombres como `virtual-thread-1`, `virtual-thread-2`, etc.

---

## Entrega

### Pasos para compartir el repositorio:

1. Inicializar Git (si no está inicializado):
```bash
git init
git add .
git commit -m "Ejercicio Spring Boot 001 - Completado"
```

2. Crear repositorio en GitHub/GitLab (privado)

3. Agregar remote y push:
```bash
git remote add origin <URL_DEL_REPOSITORIO>
git branch -M main
git push -u origin main
```

4. Compartir con el usuario `alefq`

---

## Checklist Final

- [x] Java 21 con SDKMAN (.sdkmanrc)
- [x] Spring Boot 3.5.10
- [x] Gradle 9.2.1
- [x] WebClient para REST
- [x] Header x-api-key implementado
- [x] Extracción del campo hint en errores 400/401/403
- [x] Plugin wsdl2java configurado para generación automática
- [x] Cliente SOAP usando clases generadas desde WSDL
- [x] Endpoint orquestador `/api/inspection`
- [x] Filtrado de países compuestos con Streams Java 21
- [x] Todos los DTOs son Records
- [x] Virtual Threads habilitados
- [x] URLs externalizadas en properties
- [x] Documentación OpenAPI/Swagger
- [x] Clean Code y separación de capas
- [x] Manejo de excepciones personalizado

---

## Autor
Ejercicio completado siguiendo las especificaciones del "Ejercicio Spring Boot - 001".

---

## Recursos Adicionales

- [Documentación Spring Boot 3.x](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Java 21 Virtual Threads](https://openjdk.org/jeps/444)
- [Java Records](https://openjdk.org/jeps/395)
- [Project Reactor](https://projectreactor.io/)
- [SpringDoc OpenAPI](https://springdoc.org/)
