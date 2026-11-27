# Inventory Service

A Spring Boot Kafka consumer that reduces available stock when Order Service publishes an `ORDER_CREATED` event.

## Architecture

- Order Service publishes to `order-created`.
- Notification Service consumes with `notification-service-group`.
- Inventory Service consumes independently with `inventory-service-group`.
- Both consumer groups receive the same event independently.

## Technology

- Java 17
- Spring Boot 3.5.4
- Spring Kafka
- MongoDB
- Maven

## Event contract

This service expects these JSON fields:

`eventId`, `eventType`, `orderId`, `username`, `productId`, `productName`, `quantity`, `totalPrice`.

See `ORDER-SERVICE-CHANGES.md` for the required changes to Order Service and Notification Service.

## Configuration

- HTTP port: 8085
- MongoDB database: `inventory_db`
- Kafka broker: `localhost:9092`
- Topic: `order-created`
- Consumer group: `inventory-service-group`

The localhost Kafka address assumes the Spring Boot app runs on Windows while Kafka runs in Docker. When running in Docker Compose, use the Kafka service hostname and internal listener port.

## Run

Import as an existing Maven project in Eclipse, then run `InventoryServiceApplication`.

Or:

```powershell
mvn spring-boot:run
```

Start MongoDB and Kafka first.

## Initialize stock

Use the actual product ID from Product Service.

```http
POST http://localhost:8085/inventory
Content-Type: application/json
```

```json
{
  "productId": "YOUR_PRODUCT_ID",
  "productName": "Laptop",
  "availableQuantity": 10
}
```

Check stock:

```http
GET http://localhost:8085/inventory/YOUR_PRODUCT_ID
```

Example response:

```json
{
  "productId": "YOUR_PRODUCT_ID",
  "productName": "Laptop",
  "availableQuantity": 10
}
```

## End-to-end test

1. Start Kafka and MongoDB.
2. Start Order Service, Notification Service and Inventory Service.
3. Initialize stock using `POST /inventory`.
4. Place an order through your currently working gateway route:

```http
POST http://localhost:8080/order-service/orders
Authorization: Bearer YOUR_ACCESS_TOKEN
Content-Type: application/json
```

```json
{
  "productId": "YOUR_PRODUCT_ID",
  "quantity": 2
}
```

5. Check `GET /inventory/YOUR_PRODUCT_ID`. Stock should change from 10 to 8.
6. Check Notification Service logs. It should independently receive the same event.

## Idempotency in this learning implementation

The producer generates a unique `eventId`. Inventory Service uses one conditional MongoDB document update:

- Product ID must match.
- Available quantity must be sufficient.
- Event ID must not already exist in `processedEventIds`.

The stock decrement and adding the event ID occur in the same atomic single-document update. Redelivery of the same event therefore does not decrement stock twice.

This is a learning implementation. The embedded `processedEventIds` set grows over time. A production system needs a deliberate deduplication retention strategy. A separate processed-events collection with a unique event ID and a transaction is another option; MongoDB multi-document transactions generally require a replica set or sharded cluster.

## Important limitation

This milestone demonstrates consuming an order event and updating stock. It is not yet a complete stock-reservation workflow. In production, insufficient stock must trigger an explicit business outcome, such as rejecting the order and publishing a compensation event.

The listener propagates processing exceptions. Configure and test bounded retries and a dead-letter topic in the next milestone before treating this as production-ready.

## Next steps

1. Configure retries and a dead-letter topic.
2. Study consumer groups, committed offsets and rebalancing.
3. Add stock reservation and order compensation.
4. Run services with Docker Compose.
