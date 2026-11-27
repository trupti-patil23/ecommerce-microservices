# Notification Service

A Spring Boot Kafka consumer that listens for `ORDER_CREATED` events published by the Order Service.

## 1. Project role

The Notification Service does not receive a direct HTTP request from the Order Service.

1. A customer places an order through the API Gateway.
2. Order Service retrieves product details and saves the order.
3. Order Service publishes an `OrderCreatedEvent` to Kafka topic `order-created`.
4. Kafka stores the event.
5. This service consumes the event using `@KafkaListener`.
6. The listener logs a simulated order-confirmation notification.

The first version logs the notification. An email/SMS provider can be integrated later.

## 2. Technology

- Java 17
- Spring Boot 3.5.4
- Spring Kafka
- Apache Kafka 4.x
- Maven

## 3. Prerequisites

- Kafka container named `kafka` is running and exposes host port `9092`.
- Topic `order-created` exists.
- Order Service publishes JSON with these fields:
  `eventType`, `orderId`, `username`, `productId`, `productName`, `quantity`, `totalPrice`.

Create the topic if it does not exist:

```powershell
docker exec -it kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --topic order-created --partitions 3 --replication-factor 1
```

If Kafka reports that the topic already exists, that is fine.

## 4. Run locally

This configuration assumes Kafka runs in Docker and Notification Service runs directly on your Windows machine.

From the project folder:

```powershell
mvn spring-boot:run
```

The service starts on port `8084`. It does not need an HTTP endpoint to consume Kafka messages.

## 5. End-to-end test

1. Start Kafka.
2. Start Order Service.
3. Start Notification Service.
4. Use Postman to create an order through your currently working Gateway route:

```http
POST http://localhost:8080/order-service/orders
Authorization: Bearer YOUR_ACCESS_TOKEN
Content-Type: application/json
```

Example body (replace the product ID with an actual ID from your Product Service):

```json
{
  "productId": "YOUR_PRODUCT_ID",
  "quantity": 2
}
```

5. Check the Notification Service console. You should see `Received Kafka event` and `ORDER CONFIRMATION`.

You can also observe the topic with Kafka's command-line consumer:

```powershell
docker exec -it kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic order-created --from-beginning
```

The command-line consumer is only a diagnostic tool. The Java `@KafkaListener` is the actual application consumer.

## 6. Important Kafka concepts

- **Topic:** A named stream of records. Here it is `order-created`.
- **Producer:** Order Service publishes records.
- **Consumer:** Notification Service reads records.
- **Consumer group:** `notification-service-group` tracks this service's reading progress.
- **Offset:** The position of a record within a partition. Committed offsets let a group resume after restart.
- **Retention:** Kafka keeps records according to topic/broker retention settings. Reading a record does not delete it.
- **JSON deserialization:** Converts the JSON record into this service's `OrderCreatedEvent` Java record.

## 7. Why is the event class duplicated?

Order Service and Notification Service are separate applications. Each application has its own Java classes and build.

Both sides therefore define a compatible event contract. The JSON field names and types must match. This project configures the consumer to ignore Java type headers from the producer and deserialize the JSON into this service's own event class.

For a larger system, event schemas should be versioned and managed deliberately (for example, with a schema registry).

## 8. Delivery and reliability notes

This is a learning implementation. It uses manual offset commits managed by the Spring Kafka listener container. A successful listener invocation can be committed by the container; a listener failure should be handled deliberately.

The current listener only logs a notification. If a real email provider is called, consider retries, a dead-letter topic, idempotency, and monitoring. A consumer can receive a record again if processing succeeds but its offset is not committed before a crash.

Also note that the current Order Service saves to MongoDB and then publishes to Kafka. A process failure between those operations can leave a saved order without an event. The Transactional Outbox Pattern is a later reliability improvement.

## 9. Suggested next improvements

1. Add structured notification status and delivery history.
2. Integrate an email provider.
3. Add retry and dead-letter handling.
4. Add idempotency so duplicate events do not send duplicate notifications.
5. Add Dockerfile and include the service in Docker Compose.
