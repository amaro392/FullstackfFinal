# API Gateway - Donaton

API Gateway centralizado para el ecosistema de microservicios Donaton. Implementa autenticación JWT, enrutamiento dinámico y circuit breaker.

## Puerto
`8090`

## Tecnologías
- Spring Cloud Gateway
- Spring Security WebFlux
- JWT (jjwt 0.11.5)
- Netflix Eureka Client

## Rutas configuradas

| Ruta entrante | Servicio destino | Puerto |
|---|---|---|
| `/api/bff/**` | bff-service | 8080 |
| `/api/donations/**` | donation-service | 8082 |
| `/api/logistics/**` | logistics-service | 8083 |

## Autenticación

Todas las rutas requieren header:
```
Authorization: Bearer <token_jwt>
```

**Rutas públicas** (sin autenticación):
- `POST /api/auth/login`
- `GET /actuator/health`

## Ejecutar

```bash
mvn spring-boot:run
```

## Ejecutar tests

```bash
mvn test
# El reporte de cobertura queda en: target/site/jacoco/index.html
```
