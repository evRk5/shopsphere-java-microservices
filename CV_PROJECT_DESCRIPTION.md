# CV / Résumé Project Entry

**ShopSphere — Event-Driven E-Commerce Microservices**  
*Java 21, Spring Boot 3.5, Spring Data JPA, PostgreSQL, Apache Kafka, Docker Compose, JUnit 5*

- Designed and implemented four independently deployable REST microservices for product catalog, inventory, order orchestration, and notifications.
- Implemented asynchronous `OrderCreated` messaging with Apache Kafka, a transactional outbox, retryable publishing, and an idempotent consumer.
- Built a Saga-style stock reservation workflow with compensating release operations when order creation fails.
- Isolated persistence by service using separate PostgreSQL databases; added request validation, Actuator health checks, unit tests, and Docker Compose deployment.


