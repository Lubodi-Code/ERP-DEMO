# Spreen Demo — ERP Lite demostrativo

Versión **simplificada y mono-módulo** del proyecto ERP Lite del curso. Cubre los mismos
temas (DDD, bases de datos, cache, mensajería, S3, RestClient, token mail, API-first,
batch, OAuth 2.1 e IA) pero en un solo módulo Gradle, pensado para demostración.

> ⚠️ Proyecto demostrativo: credenciales y configuración hardcodeadas a propósito.

## Stack

- Java 26 · Spring Boot 4.0.6 · Gradle 9.4.1 (wrapper incluido)
- H2 (default) / PostgreSQL 17 · MongoDB 8 · Redis 7 · RabbitMQ 3.13 · LocalStack S3

## Cómo ejecutar

### Modo demo (sin infraestructura, recomendado)

```bash
./gradlew bootRun
```

Todo funciona en memoria: H2, cache simple, eventos logueados, imágenes en `./uploads`,
mail logueado. Datos de ejemplo precargados (`data.sql`).

### Modo docker (infraestructura completa)

```bash
docker compose up -d
./gradlew bootRun --args='--spring.profiles.active=docker'
```

Activa PostgreSQL, MongoDB (catálogos CQRS), Redis (cache), RabbitMQ (eventos de dominio)
y LocalStack S3 (imágenes). UI de RabbitMQ: http://localhost:15672 (demo/secret).

### Perfiles adicionales (combinables)

| Perfil   | Efecto                                                                  |
|----------|-------------------------------------------------------------------------|
| `secure` | OAuth 2.1 resource server (JWT). Requiere `issuer-uri` configurado.     |
| `ollama` | Descripciones IA con Ollama local (`llama3.2` en `localhost:11434`).    |
| `gemini` | Descripciones IA con Gemini (`GEMINI_API_KEY` como variable de entorno).|

## Arquitectura (hexagonal-lite en un módulo)

```
src/main/java/com/spreen/demo/
├── domain/            # Java puro + Lombok. Sin Spring.
│   ├── common/        # AggregateRoot, DomainEvent
│   ├── shared/        # Money, AuditInfo, Email (records con validación)
│   └── product/       # Product (AR), VOs (SKU, Stock...), events/
├── application/
│   ├── commands/      # CreateProductCommand, UpdateStockCommand (Jakarta Validation)
│   ├── queries/       # ProductView (read model CQRS)
│   ├── ports/         # ProductRepository, EventBus, ImageStorage, CustomerClient,
│   │                  # MailService, AiDescriptionService (puertos de salida)
│   └── services/      # ProductService (casos de uso), VerificationTokenService
├── infrastructure/
│   ├── persistence/   # JPA: ProductEntity + adapter (H2/PostgreSQL)
│   ├── readmodel/     # CatalogDocument en MongoDB (CQRS read side)
│   ├── cache/         # Nombres de cache (simple/Redis vía configuración)
│   ├── messaging/     # LoggingEventBus (default) / RabbitEventBus (docker)
│   ├── storage/       # LocalImageStorage (default) / S3ImageStorage (docker)
│   ├── rest/          # RestClient → JSONPlaceholder (clientes externos)
│   ├── mail/          # LoggingMailService (token mail demo)
│   ├── ai/            # Fake (default) / Ollama / Gemini
│   ├── batch/         # LowStockReportJob (@Scheduled, reporte de stock bajo)
│   └── security/      # permitAll (default) / OAuth 2.1 JWT (perfil secure)
└── api/               # REST controllers + ProblemDetail error handling
```

Definición OpenAPI (API-first): http://localhost:8080/openapi.yaml
Consola H2 (modo demo): http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:erp_demo_db`, user `sa`)

## Endpoints de prueba

```bash
# Productos (CRUD + stock + imagen)
curl http://localhost:8080/api/products
curl http://localhost:8080/api/products/sku/LAPTOP-001
curl -X POST http://localhost:8080/api/products -H "Content-Type: application/json" -d '{
  "sku":"PHONE-001","name":"Telefono X","description":"Gama alta",
  "price":599.99,"currency":"USD","stock":50,"categoryId":"cat-electronics","createdBy":"admin"}'
curl -X PATCH http://localhost:8080/api/products/11111111-1111-1111-1111-111111111111/stock \
  -H "Content-Type: application/json" -d '{"quantity":-5,"reason":"SALE"}'

# Cliente externo vía RestClient (JSONPlaceholder)
curl http://localhost:8080/api/customers/1

# Token mail (el "correo" se imprime en los logs)
curl -X POST http://localhost:8080/api/auth/tokens -H "Content-Type: application/json" -d '{"email":"user@example.com"}'
curl "http://localhost:8080/api/auth/tokens/verify?token=<TOKEN>"

# IA (fake por defecto; usa perfiles ollama/gemini para modelos reales)
curl "http://localhost:8080/api/ai/description?name=Laptop%20Pro&category=electronica"

# Catálogos CQRS (requiere perfil docker / MongoDB)
curl http://localhost:8080/api/catalogs/PRODUCT_CATEGORIES
```

El batch de stock bajo corre cada 60s y avisa en logs de productos con stock < 5
(la silla CHAIR-001 del seed dispara la alerta).

## Diferencias vs el proyecto del curso

- Un solo módulo Gradle en lugar de 5 (`erp-common`...`erp-api`); los paquetes
  conservan la separación domain/application/infrastructure/api.
- Solo el agregado **Product** (sin Order) para mantener el dominio corto.
- Todos los adaptadores externos tienen un fallback en memoria/log para correr sin Docker.
- Spring Batch real reemplazado por `@Scheduled` simple.
