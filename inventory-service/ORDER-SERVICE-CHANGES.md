# Required changes in Order Service

Inventory Service expects a unique `eventId` in the event JSON.

## 1. Update OrderCreatedEvent.java

Add `eventId` as the first field. Keep the remaining fields and types compatible with Notification Service.

```java
public record OrderCreatedEvent(
        String eventId,
        String eventType,
        String orderId,
        String username,
        String productId,
        String productName,
        int quantity,
        BigDecimal totalPrice
) {
}
```

## 2. Generate an ID when creating the event

Add this import to OrderService.java:

```java
import java.util.UUID;
```

Construct the event:

```java
OrderCreatedEvent event = new OrderCreatedEvent(
        UUID.randomUUID().toString(),
        "ORDER_CREATED",
        savedOrder.getId(),
        savedOrder.getUsername(),
        savedOrder.getProductId(),
        savedOrder.getProductName(),
        savedOrder.getQuantity(),
        savedOrder.getTotalPrice()
);
```

The event ID identifies this particular event. The order ID identifies the business order; they are not necessarily the same thing.

## 3. Keep the producer message key

```java
kafkaTemplate.send("order-created", event.orderId(), event);
```

## 4. Update Notification Service's event class

Add the same `eventId` field to its local `OrderCreatedEvent` record. JSON field names and types must match across all consumers.

Adapt getter names and constructor order if your current project differs.
