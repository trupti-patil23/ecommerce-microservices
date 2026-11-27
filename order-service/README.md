# Order Service

Spring Boot microservice that creates and retrieves customer orders. It reuses the existing Product Service; it does not create or duplicate the product catalogue.

## Technology

- Java 17
- Spring Boot 3.5.4
- Spring Cloud 2025.0.3
- Spring Web, Spring Data MongoDB
- Eureka Discovery Client
- Spring Cloud OpenFeign + LoadBalancer
- Spring Security OAuth2 Resource Server (HS256 JWT)

## Responsibilities

1. Accept `productId` and `quantity` from the client.
2. Obtain product details from Product Service using `GET /products/{id}`.
3. Calculate `unitPrice * quantity` using `BigDecimal`.
4. Save an order snapshot in MongoDB's `orders` collection.
5. Allow an authenticated customer to view only their own orders.

The client cannot submit the product name or price. The Order Service reads those values from Product Service to avoid trusting client-supplied prices.

## Configuration

Set these environment variables if your local settings differ:

- `MONGO_URI`: MongoDB connection string, e.g. `mongodb://localhost:27017/order_db`
- `EUREKA_URL`: e.g. `http://localhost:8761/eureka/`
- `JWT_SECRET`: same HS256 secret used by Auth Service and Product Service

The fallback JWT secret in `application.properties` is for local development only. Use a securely managed secret in real deployments.

## Run

Start services in this order:

1. Eureka Server (`8761`)
2. Auth Service (`8082`)
3. Product Service (`8081`)
4. Order Service (`8083`)
5. API Gateway (`8080`)

Run this project:

```bash
mvn spring-boot:run
```

Eureka should list `ORDER-SERVICE`. Product Service must be registered as `PRODUCT-SERVICE` (its application name is `product-service`).

## API

All endpoints require a valid access JWT.

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/orders` | Place an order |
| GET | `/orders/{id}` | Get one of the current user's orders |
| GET | `/orders/my-orders` | List current user's orders |

### Place an order

`POST http://localhost:8080/orders`

```json
{
  "productId": "YOUR_EXISTING_PRODUCT_ID",
  "quantity": 2
}
```

Example response:

```json
{
  "id": "MongoDB-generated-order-id",
  "productId": "YOUR_EXISTING_PRODUCT_ID",
  "productName": "Laptop",
  "unitPrice": 1000.00,
  "quantity": 2,
  "totalPrice": 2000.00,
  "category": "Electronics",
  "status": "PLACED",
  "username": "testuser",
  "createdAt": "2026-10-30T20:00:00Z"
}
```

The response values above are illustrative; actual product values come from your Product Service.

## Service-to-service call and JWT forwarding

`ProductClient` uses the Eureka service ID `product-service`. OpenFeign resolves that service through Spring Cloud LoadBalancer.

The caller's JWT is forwarded by `FeignClientConfig`. This is required because Product Service is itself a protected Resource Server. The Order Service and Product Service must validate tokens using the same HS256 secret in this current shared-secret setup.

## Gateway route

Add this route to the API Gateway's existing `application.properties`:

```properties
spring.cloud.gateway.server.webflux.routes[2].id=order-service
spring.cloud.gateway.server.webflux.routes[2].uri=lb://ORDER-SERVICE
spring.cloud.gateway.server.webflux.routes[2].predicates[0]=Path=/orders/**
```

Keep your existing Product and Auth routes. Restart Gateway after changing its route configuration.

## Postman

Import:

- `postman/Order-Service.postman_collection.json`
- `postman/Order-Service.postman_environment.json`

Set `product_id` to an actual ID returned by `GET /products`. Run Auth Login first or set `access_token` manually from your Auth Service login response.

## Current scope and next improvements

This is the first working order-creation slice. It does not yet reserve inventory, process payment, or publish Kafka events. Those are later additions. In a production design, add idempotency, stock reservation, payment orchestration, stronger service identity, and a public/private key JWT arrangement (for example RS256).
