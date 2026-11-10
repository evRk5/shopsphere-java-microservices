# Architecture Notes

## Service ownership

| Service | Owns | Public responsibility |
|---|---|---|
| catalog-service | `catalog_db` | Product data and authoritative prices |
| inventory-service | `inventory_db` | Available/reserved stock and reservation history |
| order-service | `order_db` | Order lifecycle and transactional outbox |
| notification-service | `notification_db` | Consumed event / notification history |

No service reads or writes another service's database. Cross-service communication is REST or Kafka.

## Kafka contract

- Topic: `orders.created.v1`
- Key: order UUID (preserves ordering for messages with the same order key within a partition)
- Value: JSON `OrderCreatedEvent` from the `contracts` module
- Consumer group: `notification-service`
- Contract fields: eventId, orderId, customerEmail, totalAmount, createdAt, items

The producer writes JSON payload to an outbox table inside the order transaction. A scheduled publisher sends pending rows and marks successful ones as published. On send failure it stores the attempt count and last error for a later retry. The consumer stores the event ID under a unique constraint to make repeated delivery safe.

## Failure cases

| Failure | Expected behavior |
|---|---|
| Unknown/inactive SKU | Order is rejected before reserving any stock |
| Insufficient stock | Order returns conflict; earlier SKU reservations are released |
| Order/outbox database transaction fails | The transaction rolls back; inventory reservations are released |
| Kafka is unavailable | Order remains committed; outbox row remains pending and is retried |
| Kafka redelivers an event | Notification service ignores an event ID already stored |
| Inventory release fails during compensation | Order service logs a `COMPENSATION REQUIRED` error for operator review |

## Intentional demo limitations

- One Kafka broker, one replica per topic, ephemeral broker storage, plaintext listener configuration.
- One PostgreSQL server hosting four physically separate databases.
- No API gateway, authentication, authorization, real SMTP integration, payment integration, or distributed tracing.
- `ddl-auto=update` for quick local setup. A production version should use versioned migrations (for example Flyway).
- The outbox polling loop is designed for a single order-service instance in this local project. A multi-replica deployment should claim rows with locking/leases or use a CDC-based outbox publisher.
