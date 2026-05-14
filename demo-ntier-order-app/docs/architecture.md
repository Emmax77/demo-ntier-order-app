# N-Tier Architecture — Demo

Este proyecto acompaña el blog sobre **N-Tier Architecture**. La idea no
es atacar el estilo, sino mostrarlo con honestidad: fue una evolución
lógica, útil e importante, pero distribuir piezas no garantiza un mejor
diseño.

## Tiers

```
 ┌──────────────────────┐
 │  Presentation tier   │   OrderController (REST, DTOs)
 │  HTTP / JSON         │
 └──────────┬───────────┘
            │   in-process (mismo JAR)
            ▼
 ┌──────────────────────┐
 │  Business tier       │   OrderApplicationService
 │  Caso de uso         │   OrderDomainService
 └──────────┬───────────┘
            │   JDBC / red
            ▼
 ┌──────────────────────┐
 │  Persistence tier    │   OrderRepository (JPA)
 │  (lib en el mismo JAR│   OrderEntity
 │   que habla a la DB) │
 └──────────┬───────────┘
            │   TCP
            ▼
 ┌──────────────────────┐
 │  Data tier           │   PostgreSQL en otro host
 │  (otra máquina /     │
 │   container)         │
 └──────────────────────┘
```

## Qué demuestra

- **Distribución por responsabilidades**: cada paquete (`presentation`,
  `business`, `persistence`) tiene un rol claro.
- **Separación física parcial**: la base de datos vive en otro host
  (otro container), conectada por red. Eso es lo que N-Tier promete.
- **Acoplamiento que sobrevive**: `OrderApplicationService` instancia y
  manipula directamente `OrderEntity` (JPA) y depende de
  `OrderRepository`. La capa de negocio sabe demasiado de la persistencia.
- **Distribuir ≠ desacoplar**: cambiar la base de datos (de PostgreSQL a
  otro motor) o sustituir JPA por algo distinto obligaría a reescribir
  la capa de negocio. La frontera física no protegió la frontera lógica.

## Cómo correrlo

### Local (H2 en memoria)

```bash
mvn spring-boot:run
```

API disponible en http://localhost:8080/api/orders.
Consola H2 en http://localhost:8080/h2-console (jdbc:h2:mem:ordersdb).

### Con PostgreSQL separado (docker-compose)

```bash
docker compose up --build
```

Levanta dos containers: la app Spring Boot y PostgreSQL. La data tier
está físicamente separada — ese es el punto del estilo arquitectónico.

## Ejemplos de uso

Crear una orden:

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"customerName":"Acme","product":"Forklift","quantity":2,"unitPrice":1500.00}'
```

Listar:

```bash
curl http://localhost:8080/api/orders
```
