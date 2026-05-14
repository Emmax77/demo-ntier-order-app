# demo-ntier-order-app

Aplicación de ejemplo para el blog **N-Tier Architecture: en Java aprendimos que distribuir una app no es lo mismo que desacoplarla**.

Una API REST sencilla de órdenes (`/api/orders`) construida con Spring
Boot y dividida en tres tiers lógicos en el mismo JAR, más una **data
tier separada físicamente** (PostgreSQL en otro container):

- **Presentation** — `com.oraclemax.demo.ntier.presentation`
  (`OrderController`, DTOs).
- **Business** — `com.oraclemax.demo.ntier.business`
  (`OrderApplicationService`, `OrderDomainService`, modelo `Order`).
- **Persistence** — `com.oraclemax.demo.ntier.persistence`
  (`OrderRepository`, `OrderEntity`).
- **Data tier** — PostgreSQL (container aparte vía `docker-compose`).

## Qué intenta mostrar

1. Cómo una app Java puede distribuirse por responsabilidades.
2. Cómo mejora el despliegue y la escalabilidad operativa (la BD vive
   en otro host).
3. Cómo, **a pesar de eso**, la lógica de negocio puede seguir acoplada
   a la persistencia: `OrderApplicationService` construye y manipula
   directamente `OrderEntity` y depende de `OrderRepository`.
4. Por qué distribuir **no es lo mismo que** desacoplar.

Más detalle y el diagrama en [docs/architecture.md](docs/architecture.md).

## Correrlo

### Local (H2)

```bash
mvn spring-boot:run
```

### Con PostgreSQL separado

```bash
docker compose up --build
```

## Endpoints

| Método | Path              | Descripción              |
|--------|-------------------|--------------------------|
| POST   | `/api/orders`     | Crea una orden           |
| GET    | `/api/orders/{id}`| Obtiene una orden        |
| GET    | `/api/orders`     | Lista todas las órdenes  |

### POST `/api/orders` — crear una orden

Request body:

```json
{
  "customerName": "Acme",
  "product": "Forklift",
  "quantity": 2,
  "unitPrice": 1500.00
}
```

Reglas de validación (`CreateOrderRequest` + `OrderDomainService`):

- `customerName` — string, no vacío.
- `product` — string, no vacío.
- `quantity` — entero positivo (`> 0`).
- `unitPrice` — número positivo (`> 0`).
- `quantity * unitPrice` no puede superar `100000` (límite del dominio).

Ejemplo con curl:

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Acme",
    "product": "Forklift",
    "quantity": 2,
    "unitPrice": 1500.00
  }'
```

Response (`200 OK`):

```json
{
  "id": 1,
  "customerName": "Acme",
  "product": "Forklift",
  "quantity": 2,
  "unitPrice": 1500.00,
  "total": 3000.00,
  "status": "CREATED",
  "createdAt": "2026-05-14T10:15:30"
}
```

### GET `/api/orders/{id}` — obtener una orden

```bash
curl http://localhost:8080/api/orders/1
```

Response (`200 OK`): mismo formato que la respuesta del POST.

### GET `/api/orders` — listar todas las órdenes

```bash
curl http://localhost:8080/api/orders
```

Response (`200 OK`):

```json
[
  {
    "id": 1,
    "customerName": "Acme",
    "product": "Forklift",
    "quantity": 2,
    "unitPrice": 1500.00,
    "total": 3000.00,
    "status": "CREATED",
    "createdAt": "2026-05-14T10:15:30"
  },
  {
    "id": 2,
    "customerName": "Globex",
    "product": "Pallet Jack",
    "quantity": 5,
    "unitPrice": 250.00,
    "total": 1250.00,
    "status": "CREATED",
    "createdAt": "2026-05-14T10:18:42"
  }
]
```

## Tests

```bash
mvn test
```
