# ShopSphere — Java Microservices Portfolio Project

ShopSphere is a small but end-to-end e-commerce backend built to demonstrate practical microservice design with Java, Spring Boot, PostgreSQL, and **Apache Kafka**. It is a multi-module Maven repository containing four separately deployable Spring Boot services.

> Messaging uses Kafka only. There is no RabbitMQ dependency, broker, configuration, or compose service in this repository.

## What it demonstrates

- Service boundaries: catalog, inventory, order orchestration, and notifications.
- Independent persistence: each service owns a separate PostgreSQL database (`catalog_db`, `inventory_db`, `order_db`, `notification_db`). The databases share one PostgreSQL container for this local demo.
- Synchronous service-to-service REST calls for product lookup and inventory reservation.
- Kafka event-driven communication: `order-service` publishes `OrderCreated`; `notification-service` consumes it.
- Transactional outbox: the order and its Kafka event are saved in one database transaction. A scheduled publisher retries unpublished events.
- Saga-style compensation: if an order cannot be completed after reserving stock, the order service releases previously reserved stock.
- Idempotent stock reservations keyed by order ID and SKU, plus idempotent notification handling keyed by event ID.
- Request validation, consistent JSON errors, health endpoints, Dockerfiles, Docker Compose, and unit tests.

This is a portfolio/demo application. The Compose setup uses a single-node Kafka broker with ephemeral broker storage and plaintext local networking; production deployments should use a replicated Kafka cluster, TLS/SASL, secrets management, database migrations, distributed tracing, and stronger authorization.

## Architecture

```mermaid
flowchart LR
    Client[REST client]
    Catalog[Catalog Service\n:8081]
    Inventory[Inventory Service\n:8082]
    Orders[Order Service\n:8083]
    Notifications[Notification Service\n:8084]
    Kafka[(Apache Kafka\norders.created.v1)]
    DB1[(catalog_db)]
    DB2[(inventory_db)]
    DB3[(order_db + outbox)]
    DB4[(notification_db)]

    Client --> Catalog
    Client --> Inventory
    Client --> Orders
    Client --> Notifications
    Orders -->|REST product lookup| Catalog
    Orders -->|REST reserve / release| Inventory
    Orders --> DB3
    Catalog --> DB1
    Inventory --> DB2
    Orders -.->|Outbox publisher| Kafka
    Kafka -.->|OrderCreated| Notifications
    Notifications --> DB4
```

### Order flow

1. The client submits an order with SKUs and quantities. The client cannot set prices.
2. `order-service` loads active product details and authoritative prices from `catalog-service`.
3. It reserves each SKU through `inventory-service`.
4. If any reservation fails, it compensates by releasing the reservations already made and returns an error.
5. If reservations succeed, it persists the order and an `OrderCreated` outbox row in the same local database transaction.
6. The outbox publisher sends the event to Kafka. If Kafka is temporarily unavailable, the row remains pending and is retried.
7. `notification-service` consumes the event and stores a notification record. A unique event ID prevents duplicate records when Kafka redelivers a message.

The outbox is at-least-once: a process can publish an event and crash before marking the outbox row as published. The notification consumer is therefore idempotent. This demo does not send real email; it persists a notification record that can be handed to an email provider later.

## Technology stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Application framework | Spring Boot 3.5.16 |
| Build | Maven multi-module |
| API | Spring MVC REST + Jakarta Bean Validation |
| Persistence | Spring Data JPA + PostgreSQL 17 |
| Messaging | Apache Kafka 4.4.0 + Spring for Apache Kafka |
| Serialization | JSON event contracts shared through the `contracts` module |
| Packaging | Docker + Docker Compose |
| Operations | Spring Boot Actuator |
| Tests | JUnit 5 + Mockito |

## Run the complete application (recommended)

### Prerequisites

- Docker Engine and Docker Compose v2
- `curl` and Python 3 (for `scripts/demo.sh`)
- At least 4–6 GB RAM available to Docker for the local broker and application containers

### Start all services

From the repository root:

```bash
docker compose up --build -d
```

The first build downloads Maven dependencies and creates the four service images. Wait until the containers are healthy:

```bash
docker compose ps
```

Service endpoints:

| Service | Base URL | Main API |
|---|---|---|
| Catalog | `http://localhost:8081` | `/api/products` |
| Inventory | `http://localhost:8082` | `/api/inventory` |
| Orders | `http://localhost:8083` | `/api/orders` |
| Notifications | `http://localhost:8084` | `/api/notifications` |
| Kafka (host access) | `localhost:29092` | Kafka protocol |
| PostgreSQL | `localhost:5432` | PostgreSQL protocol |

### Run the end-to-end demo

After the services are healthy:

```bash
./scripts/demo.sh
```

The script lists the seeded products, places a sample order, waits briefly for Kafka consumption, displays the notification record, and shows the updated inventory.

On Windows PowerShell, run the equivalent requests from `ShopSphere.http` in IntelliJ IDEA or use the cURL examples below.

### Create an order manually

```bash
curl -X POST http://localhost:8083/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerEmail": "demo@example.com",
    "items": [
      {"sku": "KB-1001", "quantity": 1},
      {"sku": "MS-2001", "quantity": 2}
    ]
  }'
```

The API returns `201 Created` with an order ID and calculated total. Prices are fetched from the catalog service, not accepted from the client.

Retrieve an order:

```bash
curl http://localhost:8083/api/orders/<ORDER_UUID>
```

Check the notification created asynchronously from Kafka:

```bash
curl "http://localhost:8084/api/notifications?orderId=<ORDER_UUID>"
```

Check inventory:

```bash
curl http://localhost:8082/api/inventory
```

Inspect the Kafka topic and its events directly from the broker container:

```bash
docker exec shopsphere-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --describe --topic orders.created.v1
docker exec shopsphere-kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic orders.created.v1 --from-beginning
```

## API overview

### Catalog service (`8081`)

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/products` | List active products |
| `GET` | `/api/products/{id}` | Get product by ID |
| `GET` | `/api/products/sku/{sku}` | Get product by SKU |
| `POST` | `/api/products` | Create a product |
| `PUT` | `/api/products/{id}` | Update product details and price |
| `DELETE` | `/api/products/{id}` | Deactivate a product |

### Inventory service (`8082`)

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/inventory` | List stock |
| `GET` | `/api/inventory/{sku}` | Get stock for one SKU |
| `PUT` | `/api/inventory/{sku}` | Set available quantity |
| `POST` | `/api/inventory/reservations` | Reserve stock for an order |
| `POST` | `/api/inventory/reservations/{orderId}/{sku}/release` | Release a reservation (saga compensation) |
| `GET` | `/api/inventory/reservations?orderId={uuid}` | List reservations for an order |

Reservation body:

```json
{
  "orderId": "4eae3d70-9086-4cc3-9e5d-2caf54ab1a3c",
  "sku": "KB-1001",
  "quantity": 2
}
```

### Order service (`8083`)

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/orders` | Create an order and publish `OrderCreated` via the outbox |
| `GET` | `/api/orders/{id}` | Retrieve an order with its line items |

### Notification service (`8084`)

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/notifications` | List notification records |
| `GET` | `/api/notifications?orderId={uuid}` | List records for an order |

Every service exposes an Actuator health endpoint at `/actuator/health`.

## Run tests and build JARs without Docker

Install JDK 21 and Maven 3.9+, then run:

```bash
mvn clean verify
```

This builds the shared `contracts` module and all four executable Spring Boot JARs. For local execution without Compose, start PostgreSQL with the four databases from `infra/postgres/init.sql`, start Kafka on `localhost:29092`, then launch the service JARs. The default local service URLs and ports are already configured in each `application.yml`.

## Useful commands

```bash
# Follow all logs
docker compose logs -f

# Follow only order + notification services
docker compose logs -f order-service notification-service

# Stop containers but retain PostgreSQL data
docker compose down

# Delete local PostgreSQL data, then re-create from seed data
docker compose down -v
```

## Project structure

```text
shopsphere/
├── contracts/                 # Shared Kafka event records
├── catalog-service/           # Product catalog API + database
├── inventory-service/         # Stock and reservation API + database
├── order-service/             # Order orchestration + saga + transactional outbox
├── notification-service/      # Kafka consumer + notification records
├── infra/postgres/init.sql    # Creates one database per service
├── scripts/demo.sh            # End-to-end smoke test
├── Dockerfile                 # Multi-stage build for each service
├── docker-compose.yml
└── ShopSphere.http             # Ready-to-run API requests
```

## License

MIT. See [LICENSE](LICENSE).
