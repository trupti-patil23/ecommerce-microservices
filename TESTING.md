# E-Commerce Microservices Backend — Testing Guide

## 1. Introduction

This document provides detailed test cases for validating the E-Commerce Microservices Backend application.

This is a **backend-only project**. All functional testing is performed using **Postman** by sending HTTP requests to REST APIs exposed through the API Gateway.

The application is tested by validating API responses, authentication and authorization, database persistence, Kafka event publishing and consumption, inter-service communication, and Docker container health.

The objective is to verify that individual microservices work correctly and that the complete E-Commerce workflow works end-to-end.

### Testing Approach

The application is tested using the following methods:

- **Postman:** Functional API testing, authentication, request validation, response validation, and negative test cases.
- **MongoDB:** Verify Product, Order, and Inventory persistence.
- **MySQL:** Verify authentication data and relational records.
- **Kafka:** Verify event publishing, topic messages, and consumer processing.
- **Docker:** Verify container status, health checks, service logs, networking, and deployment.
- **AWS EC2:** Verify the deployed application through its public API Gateway endpoint.

---

## 2. Application Architecture Under Test

The following services and infrastructure components are covered during testing.

### Microservices

- Auth Service — User registration, login, JWT generation, and refresh token handling.
- Product Service — Product creation and retrieval.
- Order Service — Order creation and product information retrieval.
- Inventory Service — Inventory updates based on order events.
- Notification Service — Consumes order events and processes notification-related information.

### Infrastructure

- API Gateway — Request routing and JWT validation.
- Eureka Server — Service registration and discovery.
- MySQL — Authentication database.
- MongoDB — Product, Order, and Inventory databases.
- Apache Kafka — Asynchronous event communication.
- Docker Compose — Container orchestration.

---

## 3. Prerequisites

Before executing the test cases, ensure the following are installed and available:

- Docker Desktop or Docker Engine.
- Docker Compose.
- Postman.
- Git.
- Access to the project repository.

The application should be running before functional API testing begins.

### Start the Application

From the project root directory:

```bash
docker compose up -d
```

Verify containers:

```bash
docker compose ps
```

Check application logs:

```bash
docker compose logs --tail=100
```

Verify Eureka:

```text
http://localhost:8761
```

Verify API Gateway is accessible:

```text
http://localhost:8080
```

For AWS deployment, replace the localhost Gateway URL with the EC2 public IP.

---

## 4. Postman Configuration

### 4.1 Create a Postman Environment

Create an environment named:

```text
E-Commerce Local
```

Configure the following variables.

**base_url**

```text
http://localhost:8080
```

**user_token**

```text
<JWT_ACCESS_TOKEN>
```

**admin_token**

```text
<JWT_ACCESS_TOKEN_FOR_ADMIN>
```

**refresh_token**

```text
<REFRESH_TOKEN>
```

**product_id**

```text
<PRODUCT_ID>
```

**order_id**

```text
<ORDER_ID>
```

**test_product_name**

```text
Postman-Test-Product
```

**test_quantity**

```text
2
```

For AWS testing, update `base_url`:

```text
http://<EC2_PUBLIC_IP>:8080
```

### 4.2 Authorization Header

For protected API requests, use:

```http
Authorization: Bearer {{user_token}}
```

For administrator APIs:

```http
Authorization: Bearer {{admin_token}}
```

### 4.3 Content-Type Header

For JSON request bodies:

```http
Content-Type: application/json
```

---

## 5. Authentication Service Test Cases

Auth Service is responsible for user registration, authentication, password encryption, JWT access tokens, refresh tokens, and role-based authorization.

The authentication APIs are accessed through the API Gateway.

### AUTH-01 — User Registration

**Objective:** Verify that a new user can successfully register.

**Request:**

```http
POST {{base_url}}/api/auth/register
```

**Request Body:**

```json
{
  "username": "testuser",
  "email": "testuser@example.com",
  "password": "TestPassword123"
}
```

**Steps:**

1. Open Postman.
2. Select POST.
3. Enter the registration endpoint.
4. Add the JSON request body.
5. Send the request.

**Expected Result:**

- User registration is successful.
- A success response is returned.
- User details are stored in MySQL.
- Password is stored as a BCrypt hash.
- Password must not be stored in plain text.

---

### AUTH-02 — Register Duplicate Username

**Objective:** Verify that duplicate usernames are rejected.

**Steps:**

1. Register a user with username `testuser`.
2. Submit another registration request using the same username.
3. Send the request.

**Expected Result:**

- Duplicate registration is rejected.
- An appropriate error response is returned.
- Duplicate user records are not created.

---

### AUTH-03 — Register Duplicate Email

**Objective:** Verify that duplicate email registration is handled.

**Steps:**

1. Register a user with an email address.
2. Attempt to register another user with the same email.
3. Send the request.

**Expected Result:**

- Duplicate email registration is rejected if email uniqueness is enforced.
- Appropriate error response is returned.
- Duplicate account data is not created.

---

### AUTH-04 — Register with Missing Required Fields

**Objective:** Verify request validation.

**Request Body:**

```json
{
  "username": "",
  "email": "",
  "password": ""
}
```

**Expected Result:**

- Request is rejected.
- Validation errors are returned.
- Invalid user data is not persisted.

---

### AUTH-05 — Register with Invalid Email

**Objective:** Verify email format validation.

**Request Body:**

```json
{
  "username": "invalidemailuser",
  "email": "invalid-email",
  "password": "TestPassword123"
}
```

**Expected Result:**

- Registration is rejected if email format validation is implemented.
- Validation error is returned.
- Invalid email is not stored.

---

### AUTH-06 — Login with Valid Credentials

**Objective:** Verify successful authentication.

**Request:**

```http
POST {{base_url}}/api/auth/login
```

**Request Body:**

```json
{
  "username": "testuser",
  "password": "TestPassword123"
}
```

**Expected Result:**

- Login succeeds.
- Access token is returned.
- Refresh token is returned if configured in the response.
- Tokens are generated successfully.
- User can access protected endpoints using the access token.

Save the returned tokens in the Postman environment.

---

### AUTH-07 — Login with Invalid Password

**Objective:** Verify authentication failure for an incorrect password.

**Request Body:**

```json
{
  "username": "testuser",
  "password": "WrongPassword123"
}
```

**Expected Result:**

- Login is rejected.
- Unauthorized response is returned.
- No valid access token is generated.

---

### AUTH-08 — Login with Non-Existing User

**Objective:** Verify login behavior for an unknown username.

**Request Body:**

```json
{
  "username": "unknownuser",
  "password": "TestPassword123"
}
```

**Expected Result:**

- Authentication fails.
- Appropriate error response is returned.
- No token is generated.

---

### AUTH-09 — Access Protected API Without Token

**Objective:** Verify protected API security.

**Steps:**

1. Open a protected Product or Order API.
2. Remove the Authorization header.
3. Send the request.

**Expected Result:**

- Request is rejected.
- HTTP `401 Unauthorized` is returned, assuming the endpoint requires authentication.
- Protected business operation is not executed.

---

### AUTH-10 — Access Protected API with Invalid Token

**Objective:** Verify JWT validation.

**Request Header:**

```http
Authorization: Bearer invalid.jwt.token
```

**Expected Result:**

- Request is rejected.
- HTTP `401 Unauthorized` is returned.
- Protected operation is not executed.

---

### AUTH-11 — Access Protected API with Valid Token

**Objective:** Verify that authenticated users can access protected APIs.

**Request Header:**

```http
Authorization: Bearer {{user_token}}
```

**Steps:**

1. Login successfully.
2. Save the access token.
3. Send a protected API request.
4. Include the Bearer token.

**Expected Result:**

- JWT validation succeeds.
- Request reaches the appropriate microservice.
- API returns the expected business response.

---

### AUTH-12 — Access API with Expired Token

**Objective:** Verify access token expiration handling.

**Steps:**

1. Login and obtain an access token.
2. Wait until the token expires.
3. Send a protected request using the expired token.

**Expected Result:**

- Request is rejected.
- HTTP `401 Unauthorized` is returned.
- Client must obtain a new access token using the refresh mechanism, if supported.

---

### AUTH-13 — Refresh Access Token

**Objective:** Verify refresh token functionality.

**Request:**

Use the refresh endpoint configured in Auth Service.

Example:

```http
POST {{base_url}}/api/auth/refresh
```

**Request Body:**

```json
{
  "refreshToken": "{{refresh_token}}"
}
```

The request format may differ depending on the implementation.

**Expected Result:**

- Refresh token is validated.
- A new access token is generated if the refresh token is valid.
- The new access token can be used to access protected APIs.

---

### AUTH-14 — Refresh Using Invalid Refresh Token

**Objective:** Verify refresh token validation.

**Steps:**

1. Submit an invalid refresh token.
2. Call the refresh endpoint.

**Expected Result:**

- Refresh request is rejected.
- No new valid access token is issued.

---

### AUTH-15 — Role-Based Authorization

**Objective:** Verify access restrictions for USER and ADMIN roles.

**Steps:**

1. Login as a USER.
2. Access an ADMIN-protected endpoint.
3. Login as an ADMIN.
4. Access the same endpoint.

**Expected Result:**

- USER cannot access ADMIN-only functionality.
- ADMIN can access authorized functionality.
- Unauthorized role access is rejected, typically with HTTP `403 Forbidden`.

---

## 6. Product Service Test Cases

Product Service manages product data and publishes product creation events.

Product APIs are accessed through API Gateway.

Example Gateway endpoint:

```text
{{base_url}}/products
```

Confirm the exact HTTP method and endpoint paths from your Product Service controller and Gateway configuration.

### PROD-01 — Create Product Successfully

**Objective:** Verify product creation.

**Request:**

```http
POST {{base_url}}/products
```

**Request Body:**

```json
{
  "name": "Postman-Test-Product",
  "description": "Product created during API testing",
  "price": 100.00,
  "category": "Electronics"
}
```

**Steps:**

1. Login and obtain a valid JWT.
2. Add the Authorization header.
3. Submit the product request.
4. Verify the API response.

**Expected Result:**

- Product is created successfully.
- Product ID is returned.
- Product details are returned.
- Product is persisted in MongoDB.
- `ProductCreated` event is published to Kafka.

---

### PROD-02 — Create Product Without Authentication

**Objective:** Verify product endpoint security.

**Steps:**

1. Remove the Authorization header.
2. Send the product creation request.

**Expected Result:**

- Request is rejected if product creation requires authentication.
- HTTP `401 Unauthorized` is returned.
- Product is not created.

---

### PROD-03 — Create Product with Invalid Token

**Objective:** Verify invalid JWT handling.

**Steps:**

1. Add an invalid JWT to the Authorization header.
2. Submit the product creation request.

**Expected Result:**

- Request is rejected.
- Product is not created.

---

### PROD-04 — Create Product with Missing Name

**Objective:** Verify mandatory field validation.

**Request Body:**

```json
{
  "description": "Product without name",
  "price": 100.00,
  "category": "Electronics"
}
```

**Expected Result:**

- Request is rejected if product name is mandatory.
- Appropriate validation error is returned.
- Product is not persisted.

---

### PROD-05 — Create Product with Invalid Price

**Objective:** Verify price validation.

**Request Body:**

```json
{
  "name": "Invalid-Price-Product",
  "description": "Testing invalid price",
  "price": -100.00,
  "category": "Electronics"
}
```

**Expected Result:**

- Negative price is rejected if validation is implemented.
- Product is not created.

---

### PROD-06 — Create Product with Zero Price

**Objective:** Verify zero-price validation.

**Request Body:**

```json
{
  "name": "Zero-Price-Product",
  "description": "Testing zero price",
  "price": 0,
  "category": "Electronics"
}
```

**Expected Result:**

- Behavior follows product validation rules.
- If price must be positive, request is rejected.
- Invalid product data is not persisted.

---

### PROD-07 — Retrieve Product by ID

**Objective:** Verify product retrieval.

**Request:**

```http
GET {{base_url}}/products/{{product_id}}
```

**Expected Result:**

- Product is returned successfully.
- Returned product ID matches the requested ID.
- Product information matches the stored record.

---

### PROD-08 — Retrieve Non-Existing Product

**Objective:** Verify handling of unknown product IDs.

**Request:**

```http
GET {{base_url}}/products/non-existing-id
```

**Expected Result:**

- Product is not found.
- Appropriate error response is returned.
- HTTP `404 Not Found` is expected if the service implements standard not-found handling.

---

### PROD-09 — Retrieve All Products

**Objective:** Verify product listing.

**Request:**

```http
GET {{base_url}}/products
```

**Expected Result:**

- Product list is returned.
- Previously created products are included.
- Response format is valid JSON.

---

### PROD-10 — Verify Product Persistence

**Objective:** Verify database persistence.

**Steps:**

1. Create a product through Postman.
2. Connect to MongoDB.
3. Execute:

```javascript
use product_db
db.products.find().pretty()
```

**Expected Result:**

- Newly created product exists in the collection.
- Product details match the API request.
- Product ID matches the API response.

---

### PROD-11 — Verify Product Created Kafka Event

**Objective:** Verify event publishing.

**Steps:**

1. Create a product through Postman.
2. Listen to the `product-created` topic.

```bash
docker exec -it kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server kafka:9092 --topic product-created --from-beginning
```

**Expected Result:**

- Product creation event is present.
- Event contains the expected product information.
- Event is published to the correct topic.

---

## 7. Order Service Test Cases

Order Service retrieves product information using OpenFeign, creates orders, persists order information, and publishes events.

Example Gateway path used in this project:

```text
{{base_url}}/order-service/orders
```

Verify the exact path against the current Gateway configuration and Order Service controller.

### ORDER-01 — Create Order Successfully

**Objective:** Verify successful order creation.

**Request:**

```http
POST {{base_url}}/order-service/orders
```

**Request Body:**

Use the actual DTO expected by your Order Service. For example:

```json
{
  "productId": "{{product_id}}",
  "quantity": 2
}
```

**Steps:**

1. Login and obtain a valid JWT.
2. Create a product first.
3. Save the product ID.
4. Submit the order request with product ID and quantity.
5. Verify the API response.

**Expected Result:**

- Order is created successfully.
- Order ID is returned.
- Product details are retrieved from Product Service using OpenFeign.
- Product name and price are captured in the order.
- Order is persisted in MongoDB.
- `OrderCreated` event is published to Kafka.

---

### ORDER-02 — Create Order Without Authentication

**Objective:** Verify order endpoint security.

**Steps:**

1. Remove the Authorization header.
2. Submit the order request.

**Expected Result:**

- Request is rejected if the endpoint requires authentication.
- HTTP `401 Unauthorized` is returned.
- Order is not created.

---

### ORDER-03 — Create Order with Invalid JWT

**Objective:** Verify invalid token handling.

**Steps:**

1. Add an invalid JWT.
2. Submit the order request.

**Expected Result:**

- Request is rejected.
- Order is not created.

---

### ORDER-04 — Create Order for Non-Existing Product

**Objective:** Verify product validation during order creation.

**Request Body:**

```json
{
  "productId": "non-existing-product-id",
  "quantity": 2
}
```

**Expected Result:**

- Order creation fails if Product Service cannot find the product.
- Appropriate error response is returned.
- Invalid order is not persisted.

---

### ORDER-05 — Create Order with Zero Quantity

**Objective:** Verify quantity validation.

**Request Body:**

```json
{
  "productId": "{{product_id}}",
  "quantity": 0
}
```

**Expected Result:**

- Request is rejected if quantity must be positive.
- Order is not created.

---

### ORDER-06 — Create Order with Negative Quantity

**Objective:** Verify negative quantity validation.

**Request Body:**

```json
{
  "productId": "{{product_id}}",
  "quantity": -5
}
```

**Expected Result:**

- Request is rejected.
- Negative quantity is not accepted.
- Order is not persisted.

---

### ORDER-07 — Create Order with Missing Product ID

**Objective:** Verify mandatory field validation.

**Request Body:**

```json
{
  "quantity": 2
}
```

**Expected Result:**

- Request is rejected.
- Validation error is returned.
- Order is not created.

---

### ORDER-08 — Create Order with Missing Quantity

**Objective:** Verify mandatory quantity validation.

**Request Body:**

```json
{
  "productId": "{{product_id}}"
}
```

**Expected Result:**

- Request is rejected if quantity is mandatory.
- Order is not created.

---

### ORDER-09 — Verify Order Persistence

**Objective:** Verify order data in MongoDB.

**Steps:**

1. Create an order through Postman.
2. Connect to MongoDB.

```javascript
use order_db
db.orders.find().pretty()
```

**Expected Result:**

- Order record exists.
- Order ID matches the API response.
- Product information is present.
- Quantity is correct.
- Price snapshot is captured as expected.

---

### ORDER-10 — Verify Order Created Kafka Event

**Objective:** Verify order event publishing.

**Steps:**

1. Create an order through Postman.
2. Listen to the `order-created` topic.

```bash
docker exec -it kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server kafka:9092 --topic order-created --from-beginning
```

**Expected Result:**

- Order creation event is present.
- Event contains order information.
- Product ID and quantity are correct.
- Event is published to the correct topic.

---

### ORDER-11 — Verify Synchronous Product Service Communication

**Objective:** Verify OpenFeign communication.

**Steps:**

1. Create a valid product.
2. Submit an order using the product ID.
3. Check Order Service logs.

```bash
docker compose logs --tail=100 order-service
```

**Expected Result:**

- Order Service successfully retrieves product information.
- Product details are included in the order.
- Order creation succeeds when Product Service is available.

---

### ORDER-12 — Product Service Unavailable

**Objective:** Verify behavior when the dependent Product Service is unavailable.

**Steps:**

1. Stop Product Service temporarily.

```bash
docker compose stop product-service
```

2. Submit an order using an existing product ID.

**Expected Result:**

- Order creation fails because product information cannot be retrieved.
- Appropriate error response is returned.
- No invalid order is persisted.

**Cleanup:**

```bash
docker compose start product-service
```

---

## 8. Inventory Service Test Cases

Inventory Service consumes `order-created` events and updates inventory asynchronously.

**Database:** `inventory_db`

**Collection:** `inventory`

### INVENTORY-01 — Verify Inventory Record Exists

**Objective:** Verify inventory data.

**Steps:**

1. Connect to MongoDB.

```javascript
use inventory_db
db.inventory.find().pretty()
```

2. Identify the product inventory record.

**Expected Result:**

- Inventory record exists for the product.
- Available quantity is displayed.
- Product information is correct.

---

### INVENTORY-02 — Verify Inventory Deduction After Order

**Objective:** Verify inventory is updated after an order is created.

**Steps:**

1. Check the initial inventory quantity.
2. Create an order for quantity `2`.
3. Wait for Inventory Service to consume the Kafka event.
4. Check inventory again.

**Expected Result:**

- Inventory quantity decreases by the ordered quantity.
- Updated quantity is persisted in MongoDB.
- Inventory processing happens asynchronously.

Example:

```text
Initial Quantity: 100

Order Quantity: 2

Expected Quantity: 98
```

---

### INVENTORY-03 — Verify Multiple Order Deductions

**Objective:** Verify inventory processing across multiple orders.

**Steps:**

1. Record the current inventory quantity.
2. Create Order 1 for quantity `2`.
3. Create Order 2 for quantity `3`.
4. Wait for both events to be processed.
5. Verify inventory.

**Expected Result:**

- Inventory decreases by a total of `5`.
- Both order events are processed.
- Updated inventory is persisted.

Example:

```text
Initial Quantity: 100

Order 1: 2
Order 2: 3

Expected Quantity: 95
```

---

### INVENTORY-04 — Verify Inventory Persistence

**Objective:** Verify inventory changes are saved in MongoDB.

**Steps:**

1. Create an order.
2. Wait for inventory processing.
3. Query the inventory collection.

```javascript
use inventory_db
db.inventory.find().pretty()
```

**Expected Result:**

- Updated quantity exists in MongoDB.
- Database quantity matches the expected calculation.

---

### INVENTORY-05 — Verify Duplicate Event Handling

**Objective:** Verify idempotency using processed event IDs.

**Steps:**

1. Create an order.
2. Allow Inventory Service to process the event.
3. Verify inventory quantity.
4. Reprocess the same event if your implementation allows controlled replay.
5. Verify inventory again.

**Expected Result:**

- The same event should not deduct inventory more than once if duplicate event detection is implemented correctly.
- Processed event ID is tracked.
- Inventory remains consistent.

---

### INVENTORY-06 — Verify Inventory Consumer Logs

**Objective:** Verify Kafka event consumption.

**Steps:**

1. Create an order.
2. Check Inventory Service logs.

```bash
docker compose logs --tail=100 inventory-service
```

**Expected Result:**

- Inventory Service receives the order event.
- Event processing is visible in logs.
- Inventory update completes successfully.

---

### INVENTORY-07 — Verify Inventory Consumer Group

**Objective:** Verify Kafka consumer group registration.

**Command:**

```bash
docker exec -it kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server kafka:9092 --list
```

**Expected Result:**

- Inventory consumer group appears.
- Consumer group is active when the service is running.

---

## 9. Notification Service Test Cases

Notification Service consumes `order-created` events independently from Inventory Service.

### NOTIF-01 — Verify Notification Service Startup

**Objective:** Verify Notification Service is running.

**Command:**

```bash
docker compose ps notification-service
```

**Expected Result:**

- Notification Service container is running.
- Application startup is successful.
- Kafka listener is initialized.

---

### NOTIF-02 — Verify Order Event Consumption

**Objective:** Verify Notification Service receives order events.

**Steps:**

1. Create an order through Postman.
2. Check Notification Service logs.

```bash
docker compose logs --tail=100 notification-service
```

**Expected Result:**

- Notification Service receives the `OrderCreated` event.
- Event information is processed.
- Processing is visible in application logs.

---

### NOTIF-03 — Verify Independent Consumer Group

**Objective:** Verify Notification Service consumes order events independently.

**Command:**

```bash
docker exec -it kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server kafka:9092 --list
```

**Expected Result:**

- Notification Service consumer group is registered.
- Notification Service consumes the same order events independently of Inventory Service.

---

### NOTIF-04 — Verify Notification Processing Does Not Block Order Creation

**Objective:** Verify asynchronous processing.

**Steps:**

1. Create an order through Postman.
2. Observe the order API response.
3. Check Notification Service logs afterward.

**Expected Result:**

- Order API returns without waiting for Notification Service processing to complete.
- Notification processing happens asynchronously.

---

## 10. API Gateway Test Cases

### GW-01 — Verify Gateway Availability

**Objective:** Verify API Gateway is running.

**Request:**

```http
GET {{base_url}}
```

**Expected Result:**

- Gateway is reachable.
- Application responds according to the configured route.

---

### GW-02 — Verify Product Service Routing

**Objective:** Verify Gateway routes requests to Product Service.

**Request:**

```http
GET {{base_url}}/products
```

**Expected Result:**

- Request is routed to Product Service.
- Product API response is returned.

---

### GW-03 — Verify Order Service Routing

**Objective:** Verify Gateway routes requests to Order Service.

**Request:**

```http
GET {{base_url}}/order-service/orders
```

**Expected Result:**

- Request is routed to Order Service.
- Expected Order Service response is returned.

Verify the actual route and HTTP method configured in the application.

---

### GW-04 — Verify Auth Service Routing

**Objective:** Verify Gateway routes authentication requests.

**Request:**

```http
POST {{base_url}}/api/auth/login
```

**Expected Result:**

- Request reaches Auth Service.
- Login response is returned.

---

### GW-05 — Verify Unauthorized Request Rejection

**Objective:** Verify Gateway security.

**Steps:**

1. Send a protected request without a token.
2. Send the request with an invalid token.
3. Send the request with a valid token.

**Expected Result:**

- Missing token is rejected.
- Invalid token is rejected.
- Valid token is accepted for authorized requests.

---

### GW-06 — Verify Downstream Service Unavailability

**Objective:** Verify Gateway behavior when a service is unavailable.

**Steps:**

1. Stop Product Service.

```bash
docker compose stop product-service
```

2. Send a Product API request through Gateway.

**Expected Result:**

- Gateway cannot reach Product Service.
- Appropriate error response is returned.
- Gateway remains operational.

**Cleanup:**

```bash
docker compose start product-service
```

---

## 11. Eureka Service Discovery Test Cases

### EUREKA-01 — Verify Eureka Dashboard

**Objective:** Verify Eureka Server availability.

**URL:**

```text
http://localhost:8761
```

**Expected Result:**

- Dashboard is accessible.
- Registered services are displayed.

---

### EUREKA-02 — Verify Microservice Registration

**Objective:** Verify services register with Eureka.

**Steps:**

1. Open Eureka dashboard.
2. Verify service registrations.

**Expected Result:**

The following services should be registered when running:

- API Gateway
- Auth Service
- Product Service
- Order Service
- Inventory Service
- Notification Service

---

### EUREKA-03 — Verify Service Registration Recovery

**Objective:** Verify service registration after restart.

**Steps:**

1. Restart one microservice.

```bash
docker compose restart product-service
```

2. Wait for the service to initialize.
3. Refresh Eureka dashboard.

**Expected Result:**

- Product Service registers successfully.
- Gateway can route requests after service recovery.

---

## 12. Database Verification Test Cases

### DB-01 — Verify MySQL Connectivity

**Objective:** Verify Auth Service database connectivity.

**Command:**

```bash
docker exec -it mysql mysql -uroot -p
```

**Expected Result:**

- MySQL is accessible.
- Authentication database exists.

```sql
SHOW DATABASES;

USE auth_jwt_db;

SHOW TABLES;
```

---

### DB-02 — Verify User Persistence

**Objective:** Verify registered users are stored in MySQL.

**Steps:**

1. Register a user through Postman.
2. Connect to MySQL.
3. Query the appropriate user table.

**Expected Result:**

- User record exists.
- Username and email match.
- Password is stored as a hash.

---

### DB-03 — Verify Product Persistence

**Objective:** Verify Product Service MongoDB data.

**Command:**

```bash
docker exec -it mongodb mongosh
```

Execute:

```javascript
use product_db
db.products.find().pretty()
```

**Expected Result:**

- Created products exist.
- Product information matches the API response.

---

### DB-04 — Verify Order Persistence

**Objective:** Verify Order Service MongoDB data.

Execute:

```javascript
use order_db
db.orders.find().pretty()
```

**Expected Result:**

- Orders exist.
- Order details match the API response.

---

### DB-05 — Verify Inventory Persistence

**Objective:** Verify Inventory Service MongoDB data.

Execute:

```javascript
use inventory_db
db.inventory.find().pretty()
```

**Expected Result:**

- Inventory records exist.
- Updated inventory quantity is persisted.

---

### DB-06 — Verify Database Persistence After Container Restart

**Objective:** Verify Docker volumes preserve data.

**Steps:**

1. Create product and order records.
2. Verify database records.
3. Restart the database container.

```bash
docker compose restart mongodb
```

4. Verify database records again.

**Expected Result:**

- Previously saved data remains available.
- Docker volumes preserve database data.

---

## 13. Kafka Test Cases

### KAFKA-01 — Verify Kafka Container

**Objective:** Verify Kafka is running.

**Command:**

```bash
docker compose ps kafka
```

**Expected Result:**

- Kafka container is running.
- Kafka is healthy if health checks are configured.

---

### KAFKA-02 — Verify Topic Creation

**Objective:** Verify Kafka topics exist.

**Command:**

```bash
docker exec -it kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:9092 --list
```

**Expected Result:**

The following topics should exist:

- `product-created`
- `order-created`

---

### KAFKA-03 — Verify Product Event

**Objective:** Verify Product Service publishes events.

**Command:**

```bash
docker exec -it kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server kafka:9092 --topic product-created --from-beginning
```

**Steps:**

1. Start the Kafka consumer.
2. Create a product using Postman.
3. Observe the event.

**Expected Result:**

- Product creation event is received.
- Event contains the product details.

---

### KAFKA-04 — Verify Order Event

**Objective:** Verify Order Service publishes events.

**Command:**

```bash
docker exec -it kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server kafka:9092 --topic order-created --from-beginning
```

**Steps:**

1. Start the Kafka consumer.
2. Create an order through Postman.
3. Observe the event.

**Expected Result:**

- Order creation event is received.
- Event contains expected order details.

---

### KAFKA-05 — Verify Consumer Groups

**Objective:** Verify consumer group registration.

**Command:**

```bash
docker exec -it kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server kafka:9092 --list
```

**Expected Result:**

- Inventory Service consumer group exists.
- Notification Service consumer group exists.

---

### KAFKA-06 — Verify Consumer Offsets

**Objective:** Verify consumers are processing events.

**Command:**

```bash
docker exec -it kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server kafka:9092 --describe --group inventory-service-group
```

Use the actual configured consumer group name.

**Expected Result:**

- Consumer group is listed.
- Topic partitions are assigned when the consumer is active.
- Current offsets advance as messages are consumed.

---

## 14. Docker Test Cases

### DOCKER-01 — Verify All Containers Are Running

**Command:**

```bash
docker compose ps
```

**Expected Result:**

- Infrastructure containers are running.
- Application containers are running.
- Health checks pass where configured.

---

### DOCKER-02 — Verify Docker Network

**Command:**

```bash
docker network inspect ecommerce-network
```

**Expected Result:**

- Docker network exists.
- Application containers are connected to the network.
- Containers can communicate using service names.

---

### DOCKER-03 — Verify Container Logs

**Command:**

```bash
docker compose logs --tail=100
```

**Expected Result:**

- Services start successfully.
- No repeated critical exceptions.
- Database and Kafka connections are established.

---

### DOCKER-04 — Verify Container Restart

**Command:**

```bash
docker compose restart order-service
```

**Expected Result:**

- Order Service restarts successfully.
- Service registers with Eureka.
- Order APIs become available.

---

### DOCKER-05 — Verify Container Health

**Command:**

```bash
docker compose ps -a
```

**Expected Result:**

- Containers are running.
- Health status is healthy where health checks are configured.
- Failed containers can be identified.

---

### DOCKER-06 — Verify Resource Usage

**Command:**

```bash
docker stats
```

**Expected Result:**

- CPU and memory usage can be monitored.
- No unexpected excessive resource consumption.

---

## 15. End-to-End Test Scenario

This scenario validates the complete business flow across multiple microservices.

### E2E-01 — Complete E-Commerce Workflow

**Objective:** Verify the complete application flow from authentication through product creation, order creation, Kafka events, inventory update, and notification consumption.

### Step 1 — Login

Send a login request through Postman.

**Expected Result:**

- Authentication succeeds.
- JWT access token is returned.
- Token is saved in the Postman environment.

### Step 2 — Create Product

Create a product using the Product API.

Example:

```json
{
  "name": "E2E-Test-Product",
  "description": "Product for end-to-end testing",
  "price": 50.00,
  "category": "Electronics"
}
```

**Expected Result:**

- Product is created.
- Product ID is returned.
- Product is persisted in MongoDB.
- Product creation event is published to Kafka.

### Step 3 — Verify Product Event

Check the `product-created` topic.

**Expected Result:**

- Product creation event exists.
- Event contains the expected product details.

### Step 4 — Create Order

Create an order using the generated product ID.

Example:

```json
{
  "productId": "{{product_id}}",
  "quantity": 2
}
```

**Expected Result:**

- Product details are retrieved through OpenFeign.
- Order is created.
- Order ID is returned.
- Order is persisted in MongoDB.
- Order creation event is published to Kafka.

### Step 5 — Verify Order Event

Check the `order-created` topic.

**Expected Result:**

- Order creation event exists.
- Event contains correct product and quantity information.

### Step 6 — Verify Inventory

Check Inventory Service logs and MongoDB.

**Expected Result:**

- Inventory Service consumes the order event.
- Inventory quantity is deducted.
- Updated quantity is persisted.

### Step 7 — Verify Notification

Check Notification Service logs.

**Expected Result:**

- Notification Service consumes the same order event independently.
- Notification-related processing is performed.

### Step 8 — Verify Databases

Verify records in:

```text
MySQL
auth_jwt_db
```

```text
MongoDB
product_db
```

```text
MongoDB
order_db
```

```text
MongoDB
inventory_db
```

**Expected Result:**

- User exists in authentication database.
- Product exists in Product database.
- Order exists in Order database.
- Inventory reflects the order quantity deduction.

---

## 16. AWS EC2 Deployment Test Cases

These test cases are executed after deploying the application to EC2.

Update the Postman environment:

```text
base_url = http://<EC2_PUBLIC_IP>:8080
```

### AWS-01 — Verify EC2 Application Availability

**Objective:** Verify application accessibility from an external machine.

**Steps:**

1. Deploy application to EC2.
2. Verify containers are running.
3. Send a request from Postman on your local machine.

**Expected Result:**

- API Gateway is reachable through the EC2 public IP.
- Requests reach the application.

---

### AWS-02 — Verify Security Group

**Objective:** Verify network access restrictions.

**Expected Result:**

- SSH access is restricted to the allowed IP.
- Gateway access is available for testing.
- Database and internal service ports are not publicly exposed.

---

### AWS-03 — Verify Authentication Through EC2

**Objective:** Verify Auth Service is accessible through the deployed Gateway.

**Steps:**

1. Send login request through EC2 Gateway.
2. Obtain access token.

**Expected Result:**

- Login succeeds.
- JWT is generated.
- Token can be used for protected API calls.

---

### AWS-04 — Verify Product Creation Through EC2

**Objective:** Verify Product Service deployment.

**Steps:**

1. Create product through Postman using EC2 Gateway.
2. Verify response.
3. Verify MongoDB persistence.
4. Verify Kafka event.

**Expected Result:**

- Product is created successfully.
- Database persistence works.
- Kafka event is published.

---

### AWS-05 — Verify Order Creation Through EC2

**Objective:** Verify Order Service deployment.

**Steps:**

1. Create order through Postman.
2. Verify response.
3. Verify MongoDB order record.
4. Verify Kafka event.

**Expected Result:**

- Order creation succeeds.
- Product Service communication works.
- Order persistence works.
- Kafka event is published.

---

### AWS-06 — Verify Inventory and Notification Processing

**Objective:** Verify asynchronous processing after deployment.

**Steps:**

1. Create an order.
2. Check Inventory Service logs.
3. Check Notification Service logs.
4. Verify inventory database.

**Expected Result:**

- Inventory Service consumes order events.
- Inventory quantity is updated.
- Notification Service consumes order events independently.

---

### AWS-07 — Verify Application Logs

**Command:**

```bash
docker compose logs --tail=100
```

**Expected Result:**

- Services are running.
- No critical startup failures.
- Kafka and database connections are successful.

---

## 17. Test Execution Summary

Use this section to document the actual results after testing.

### Execution Environment

**Environment:** Local Docker / AWS EC2

**Testing Tool:** Postman

**Application URL:**

```text
http://localhost:8080
```

For AWS:

```text
http://<EC2_PUBLIC_IP>:8080
```

**Database:** MySQL and MongoDB

**Messaging:** Apache Kafka

**Execution Date:** `YYYY-MM-DD`

### Test Results

- Total Test Cases: Update after execution.
- Passed: Update after execution.
- Failed: Update after execution.
- Blocked: Update after execution.
- Not Executed: Update after execution.

### Execution Status

Use the following status values when tracking each test:

- **PASS** — Actual result matches expected result.
- **FAIL** — Actual result does not match expected result.
- **BLOCKED** — Test cannot be executed due to an environment or dependency issue.
- **NOT EXECUTED** — Test has not yet been run.

### Test Execution Checklist

#### Authentication

- [ ] AUTH-01 — User Registration
- [ ] AUTH-02 — Duplicate Username
- [ ] AUTH-03 — Duplicate Email
- [ ] AUTH-04 — Missing Required Fields
- [ ] AUTH-05 — Invalid Email
- [ ] AUTH-06 — Valid Login
- [ ] AUTH-07 — Invalid Password
- [ ] AUTH-08 — Non-Existing User
- [ ] AUTH-09 — No Token
- [ ] AUTH-10 — Invalid Token
- [ ] AUTH-11 — Valid Token
- [ ] AUTH-12 — Expired Token
- [ ] AUTH-13 — Refresh Access Token
- [ ] AUTH-14 — Invalid Refresh Token
- [ ] AUTH-15 — Role-Based Authorization

#### Product Service

- [ ] PROD-01 — Create Product
- [ ] PROD-02 — Create Without Authentication
- [ ] PROD-03 — Invalid Token
- [ ] PROD-04 — Missing Name
- [ ] PROD-05 — Invalid Price
- [ ] PROD-06 — Zero Price
- [ ] PROD-07 — Retrieve Product by ID
- [ ] PROD-08 — Non-Existing Product
- [ ] PROD-09 — Retrieve All Products
- [ ] PROD-10 — Product Persistence
- [ ] PROD-11 — Product Kafka Event

#### Order Service

- [ ] ORDER-01 — Create Order
- [ ] ORDER-02 — No Authentication
- [ ] ORDER-03 — Invalid Token
- [ ] ORDER-04 — Non-Existing Product
- [ ] ORDER-05 — Zero Quantity
- [ ] ORDER-06 — Negative Quantity
- [ ] ORDER-07 — Missing Product ID
- [ ] ORDER-08 — Missing Quantity
- [ ] ORDER-09 — Order Persistence
- [ ] ORDER-10 — Order Kafka Event
- [ ] ORDER-11 — OpenFeign Communication
- [ ] ORDER-12 — Product Service Unavailable

#### Inventory Service

- [ ] INVENTORY-01 — Inventory Record Exists
- [ ] INVENTORY-02 — Inventory Deduction
- [ ] INVENTORY-03 — Multiple Orders
- [ ] INVENTORY-04 — Inventory Persistence
- [ ] INVENTORY-05 — Duplicate Event Handling
- [ ] INVENTORY-06 — Consumer Logs
- [ ] INVENTORY-07 — Consumer Group

#### Notification Service

- [ ] NOTIF-01 — Service Startup
- [ ] NOTIF-02 — Order Event Consumption
- [ ] NOTIF-03 — Independent Consumer Group
- [ ] NOTIF-04 — Asynchronous Processing

#### API Gateway

- [ ] GW-01 — Gateway Availability
- [ ] GW-02 — Product Routing
- [ ] GW-03 — Order Routing
- [ ] GW-04 — Auth Routing
- [ ] GW-05 — Unauthorized Request Rejection
- [ ] GW-06 — Downstream Service Unavailability

#### Eureka

- [ ] EUREKA-01 — Dashboard Availability
- [ ] EUREKA-02 — Service Registration
- [ ] EUREKA-03 — Registration Recovery

#### Databases

- [ ] DB-01 — MySQL Connectivity
- [ ] DB-02 — User Persistence
- [ ] DB-03 — Product Persistence
- [ ] DB-04 — Order Persistence
- [ ] DB-05 — Inventory Persistence
- [ ] DB-06 — Persistence After Restart

#### Kafka

- [ ] KAFKA-01 — Kafka Container
- [ ] KAFKA-02 — Topic Creation
- [ ] KAFKA-03 — Product Event
- [ ] KAFKA-04 — Order Event
- [ ] KAFKA-05 — Consumer Groups
- [ ] KAFKA-06 — Consumer Offsets

#### Docker

- [ ] DOCKER-01 — Containers Running
- [ ] DOCKER-02 — Docker Network
- [ ] DOCKER-03 — Container Logs
- [ ] DOCKER-04 — Container Restart
- [ ] DOCKER-05 — Container Health
- [ ] DOCKER-06 — Resource Usage

#### End-to-End

- [ ] E2E-01 — Complete E-Commerce Workflow

#### AWS EC2

- [ ] AWS-01 — Application Availability
- [ ] AWS-02 — Security Group
- [ ] AWS-03 — Authentication
- [ ] AWS-04 — Product Creation
- [ ] AWS-05 — Order Creation
- [ ] AWS-06 — Inventory and Notification
- [ ] AWS-07 — Application Logs

---

## 18. Conclusion

This testing guide validates the E-Commerce Microservices Backend at the API, database, messaging, infrastructure, and end-to-end levels.

Postman is used to execute REST API test cases, while Docker logs, MongoDB, MySQL, Kafka topics, and consumer groups are used to verify internal processing.

The end-to-end test confirms that authentication, product creation, order creation, synchronous service communication, asynchronous Kafka processing, inventory updates, and notification consumption work together as expected.

This document can be used by developers, reviewers, and interviewers to understand and validate the complete backend application.
