# E-Commerce Microservices Backend

A backend-focused E-Commerce application built using **Spring Boot Microservices**, Spring Cloud, JWT Authentication, MongoDB, MySQL, Apache Kafka, Docker, Docker Compose, and AWS EC2.

The project demonstrates how to build, secure, containerize, deploy, and integrate multiple independent microservices using synchronous REST communication and asynchronous event-driven communication.

---

## 1. Project Overview

This project simulates the backend architecture of an E-Commerce application.

Instead of building a monolithic application, the system is divided into multiple independently deployable microservices. Each service is responsible for a specific business capability.

The application supports the following workflows:

- User authentication and JWT token generation.
- Secure access to APIs through an API Gateway.
- Product creation and retrieval.
- Order creation and product information retrieval.
- Publishing events to Kafka.
- Inventory updates based on order events.
- Notification processing based on order events.
- Service discovery through Eureka.
- Persistent storage using MongoDB and MySQL.
- Containerization using Docker.
- Service orchestration using Docker Compose.
- Deployment to AWS EC2.

---

## 2. Technology Stack

### Backend

- Java 17
- Spring Boot
- Spring Web
- Spring Security
- Spring Data MongoDB
- Spring Data JPA
- Spring Cloud Gateway
- Spring Cloud Netflix Eureka
- OpenFeign
- OAuth2 Resource Server
- JWT Authentication

### Databases

- MongoDB — Product, Order, and Inventory data
- MySQL — Authentication and user data

### Messaging

- Apache Kafka 4.1.1
- Kafka KRaft mode
- Event-driven communication

### DevOps and Deployment

- Docker
- Docker Compose
- Docker Networking
- Docker Volumes
- AWS EC2
- Linux
- Git and GitHub

---

## 3. Microservices Architecture

The application consists of seven microservices and supporting infrastructure.

### Infrastructure Components

**Eureka Server**

Centralized service registry used by microservices to register themselves and discover other services.

**API Gateway**

Single entry point for client requests. Routes requests to appropriate microservices and handles centralized JWT authentication.

**Kafka**

Message broker used for asynchronous communication between services.

**MongoDB**

Database used by Product, Order, and Inventory services.

**MySQL**

Relational database used by the Authentication service.

### Application Microservices

**Auth Service**

Responsible for user registration, authentication, password encryption, JWT generation, and refresh token handling.

**Product Service**

Responsible for product creation, retrieval, and product data management. Publishes product creation events.

**Order Service**

Responsible for order creation, retrieving product details, calculating order information, storing orders, and publishing order creation events.

**Inventory Service**

Consumes order creation events and updates available inventory quantities.

**Notification Service**

Consumes order creation events independently and processes notification-related activities.

---

## 4. Architecture Diagram

```text
                         CLIENT
                    (Postman / API Client)
                              |
                              |
                       HTTP Request
                              |
                              v
                    +------------------+
                    |   API GATEWAY    |
                    |     :8080       |
                    +------------------+
                              |
                    JWT Authentication
                    and Request Routing
                              |
          +-------------------+-------------------+
          |                   |                   |
          v                   v                   v
  +---------------+   +---------------+   +---------------+
  | AUTH SERVICE  |   |PRODUCT SERVICE|   | ORDER SERVICE |
  |    :8082      |   |    :8081      |   |    :8083      |
  +---------------+   +---------------+   +---------------+
          |                   |                   |
          v                   v                   v
       MySQL               MongoDB              MongoDB
    auth_jwt_db           product_db            order_db
                              |                   |
                              |                   |
                              v                   v
                       product-created        order-created
                              |                   |
                              v                   v
                        +--------------------------------+
                        |          APACHE KAFKA          |
                        |                                |
                        | product-created                |
                        | order-created                  |
                        +--------------------------------+
                                                   |
                                      +------------+------------+
                                      |                         |
                                      v                         v
                              +---------------+         +---------------+
                              | INVENTORY     |         | NOTIFICATION  |
                              | SERVICE :8085 |         | SERVICE :8084 |
                              +---------------+         +---------------+
                                      |                         |
                                      v                         v
                                   MongoDB                Notification
                                inventory_db               Processing
```

### Service Discovery

Eureka Server runs on port `8761`.

```text
http://localhost:8761
```

All registered microservices use Eureka for service discovery.

Instead of hardcoding service IP addresses, services communicate using logical service names.

For example:

```text
PRODUCT-SERVICE
ORDER-SERVICE
AUTH-SERVICE
```

Docker Compose provides container networking, while Eureka provides application-level service discovery.

---

## 5. Project Structure

```text
ecommerce-microservices/
|
|-- eureka-server/
|   |-- src/
|   |-- pom.xml
|   |-- Dockerfile
|
|-- api-gateway/
|   |-- src/
|   |-- pom.xml
|   |-- Dockerfile
|
|-- auth-service/
|   |-- src/
|   |-- pom.xml
|   |-- Dockerfile
|
|-- product-service/
|   |-- src/
|   |-- pom.xml
|   |-- Dockerfile
|
|-- order-service/
|   |-- src/
|   |-- pom.xml
|   |-- Dockerfile
|
|-- inventory-service/
|   |-- src/
|   |-- pom.xml
|   |-- Dockerfile
|
|-- notification-service/
|   |-- src/
|   |-- pom.xml
|   |-- Dockerfile
|
|-- docker-compose.yml
|-- .env
|-- .gitignore
|-- README.md
|-- TESTING.md
```

Each microservice is an independent Spring Boot application with its own `pom.xml`, configuration, source code, and Dockerfile.

---

## 6. Service Details

### 6.1 Eureka Server

**Port:** `8761`

Responsibilities:

- Service registration.
- Service discovery.
- Maintaining registered service instances.
- Supporting communication between microservices using service names.

Dashboard:

```text
http://localhost:8761
```

---

### 6.2 API Gateway

**Port:** `8080`

Responsibilities:

- Acts as the entry point for client requests.
- Routes requests to appropriate microservices.
- Validates JWT access tokens for protected routes.
- Prevents clients from directly accessing internal services.
- Uses Eureka for service discovery.

Request flow:

```text
Client
  |
  v
API Gateway
  |
  |-- Authentication validation
  |-- Route matching
  |-- Service discovery
  |
  v
Target Microservice
```

The Gateway routes requests to services such as:

- Auth Service
- Product Service
- Order Service

Only the API Gateway is intended to be publicly exposed during deployment.

---

### 6.3 Auth Service

**Port:** `8082`

**Database:** MySQL

**Database name:** `auth_jwt_db`

Responsibilities:

- User registration.
- User login.
- Password hashing using BCrypt.
- User and role management.
- JWT access token generation.
- Refresh token generation and persistence.
- Refresh token validation.
- Access token expiration handling.

Authentication flow:

```text
Client
  |
  v
Login Request
  |
  v
Auth Service
  |
  |-- Validate username
  |-- Validate password
  |-- Verify BCrypt password hash
  |
  v
Generate JWT Access Token
Generate Refresh Token
  |
  v
Return Tokens to Client
```

The access token is used to access protected APIs.

The refresh token can be used to obtain a new access token when the existing access token expires, subject to refresh token validation.

---

### 6.4 Product Service

**Port:** `8081`

**Database:** MongoDB

**Database name:** `product_db`

Responsibilities:

- Create products.
- Retrieve products.
- Store product details.
- Publish product creation events to Kafka.

Product data includes:

- Product ID
- Product name
- Description
- Price
- Category

Product creation flow:

```text
Client
  |
  v
API Gateway
  |
  v
Product Service
  |
  +------> Save Product to MongoDB
  |
  +------> Publish ProductCreated Event
                 |
                 v
              Kafka
          product-created
```

Product persistence and Kafka event publishing are separate operations in this implementation.

---

### 6.5 Order Service

**Port:** `8083`

**Database:** MongoDB

**Database name:** `order_db`

Responsibilities:

- Create customer orders.
- Retrieve product information using OpenFeign.
- Validate product information.
- Calculate order details.
- Store product name and price snapshots within the order.
- Save order details to MongoDB.
- Publish order creation events to Kafka.

Order creation flow:

```text
Client
  |
  v
API Gateway
  |
  v
Order Service
  |
  |-- Call Product Service using OpenFeign
  |
  v
Retrieve Product Details
  |
  |-- Calculate Order Details
  |-- Capture Product Price Snapshot
  |
  v
Save Order to MongoDB
  |
  v
Publish OrderCreated Event
  |
  v
Kafka
order-created
```

The Order Service communicates synchronously with Product Service using REST through OpenFeign.

After an order is created, it publishes an event to Kafka so other services can process the order independently.

---

### 6.6 Inventory Service

**Port:** `8085`

**Database:** MongoDB

**Database name:** `inventory_db`

Responsibilities:

- Consume order creation events.
- Identify products included in an order.
- Deduct ordered quantities from available inventory.
- Maintain inventory records.
- Track processed event IDs to prevent duplicate event processing.

Inventory processing flow:

```text
Order Service
     |
     v
Kafka: order-created
     |
     v
Inventory Service
     |
     |-- Consume OrderCreated Event
     |-- Identify Product
     |-- Retrieve Inventory
     |-- Deduct Ordered Quantity
     |-- Track Processed Event ID
     |
     v
Save Updated Inventory
```

Inventory updates happen asynchronously.

The Order Service does not wait for the Inventory Service to finish processing before returning the order response.

---

### 6.7 Notification Service

**Port:** `8084`

Responsibilities:

- Consume order creation events.
- Process notification-related information independently.
- Demonstrate asynchronous communication using Kafka.

Notification processing flow:

```text
Order Service
     |
     v
Kafka: order-created
     |
     v
Notification Service
     |
     |-- Consume OrderCreated Event
     |-- Process Notification Data
     |
     v
Notification Processing
```

The Notification Service has its own Kafka consumer group.

It can independently consume the same order events that are consumed by Inventory Service.

---

## 7. Communication Between Microservices

The application uses two communication patterns.

### Synchronous Communication

Synchronous communication is used when a service needs an immediate response from another service.

Example:

Order Service calls Product Service using OpenFeign.

```text
Order Service
     |
     | REST API Request
     v
Product Service
     |
     | Product Details Response
     v
Order Service
```

The Order Service waits for the Product Service response before continuing order creation.

### Asynchronous Communication

Asynchronous communication is used when a service publishes an event and other services process it independently.

Example:

```text
Order Service
     |
     v
Kafka
     |
     +----------------------+
     |                      |
     v                      v
Inventory Service     Notification Service
```

The Order Service does not directly call Inventory Service or Notification Service.

Kafka decouples the producer from the consumers.

### Why Both Communication Patterns?

REST is appropriate when the caller requires an immediate response.

Kafka is appropriate when downstream services can process the information independently.

This architecture reduces direct dependencies between microservices and improves scalability.

---

8. Kafka Event-Driven Architecture

Kafka is used for asynchronous communication between microservices. Services publish events to Kafka topics, allowing other services to consume and process events independently without direct communication between them.

📌 Kafka Topics

The project uses the following topics:

product-created – Published by Product Service when a new product is created.

order-created – Published by Order Service when a new order is placed.

🔄 Event Flow

Product Creation:

Product Service publishes a product-created event to Kafka when a product is created. Inventory Service and Notification Service can consume this event independently.

Order Creation:

Order Service publishes an order-created event after an order is created. Inventory Service consumes the event to update stock, while Notification Service consumes it to process order notifications.

Product Service
      |
      v
 product-created
      |
      v
    Kafka
   /     \
  v       v
Inventory  Notification
 Service    Service


Order Service
      |
      v
  order-created
      |
      v
    Kafka
   /     \
  v       v
Inventory  Notification
 Service    Service

👥 Consumer Groups

Inventory Service and Notification Service use separate Kafka consumer groups.

This allows both services to independently consume and process the same events without interfering with each other. Within a consumer group, multiple instances of a service can share topic partitions, allowing processing to scale horizontally.

🔁 Duplicate Event Handling

Kafka may redeliver events under certain circumstances. Inventory Service maintains processed event IDs to identify previously processed events.

This prevents the same order event from deducting inventory multiple times, helping maintain consistency during event redelivery.

---

## 9. Database Architecture

Each microservice owns its data.

Services do not directly access another microservice's database.

### MySQL

Used by Auth Service.

```text
Database: auth_jwt_db
```

Stores authentication-related information such as users, roles, and refresh tokens.

### MongoDB

Product Service:

```text
Database: product_db
Collection: products
```

Order Service:

```text
Database: order_db
Collection: orders
```

Inventory Service:

```text
Database: inventory_db
Collection: inventory
```

### Database Ownership

```text
Auth Service
     |
     v
MySQL
auth_jwt_db

Product Service
     |
     v
MongoDB
product_db

Order Service
     |
     v
MongoDB
order_db

Inventory Service
     |
     v
MongoDB
inventory_db
```

Database separation provides service ownership, isolation, and independent data management.

---

## 10. Security Architecture

The project uses JWT-based authentication.

### Authentication

The user sends credentials to Auth Service.

Auth Service validates the credentials and generates JWT tokens.

### Authorization

Protected APIs require a valid JWT access token.

The API Gateway validates the token before routing protected requests.

The downstream services also validate JWT tokens when their security configuration requires authentication, providing an additional security layer if requests bypass the Gateway.

### JWT Flow

```text
1. User Login
       |
       v
2. Auth Service validates credentials
       |
       v
3. JWT Access Token generated
       |
       v
4. Client stores token
       |
       v
5. Client sends Authorization header
       |
       v
6. API Gateway validates JWT
       |
       v
7. Request routed to Microservice
       |
       v
8. Downstream service validates token
       |
       v
9. Business operation executed
```

Example Authorization header:

```http
Authorization: Bearer <access_token>
```

### Security Features

- Spring Security
- BCrypt password hashing
- JWT authentication
- Access token expiration
- Refresh token mechanism
- Role-based authorization
- Protected endpoints
- Externalized JWT secret

---

## 11. Docker Architecture

Each microservice is containerized using Docker.

Docker Compose is used to start and manage the complete application stack.

### Containers

Infrastructure:

- MongoDB
- MySQL
- Kafka

Application services:

- Eureka Server
- API Gateway
- Auth Service
- Product Service
- Order Service
- Inventory Service
- Notification Service

### Docker Network

All containers communicate through the Docker bridge network:

```text
ecommerce-network
```

Containers use Docker service names for internal communication instead of localhost.

Example:

```text
MongoDB:
mongodb:27017

MySQL:
mysql:3306

Kafka:
kafka:9092

Eureka:
eureka-server:8761
```

Inside a Docker container, `localhost` refers to that same container, not another container.

Therefore, service URLs must use the appropriate container/service name.

### Docker Volumes

Persistent volumes are configured for databases.

For example:

```text
mongodb_data
```

Database data remains persisted across container recreation as long as the volume is not deleted.

---

## 12. Environment Configuration

Environment-specific configuration is managed through environment variables.

The `.env` file contains deployment-specific configuration and must not be committed to GitHub.

### Configuration Categories

**MySQL**

- `MYSQL_ROOT_PASSWORD`
- `MYSQL_DATABASE`

**JWT**

- `JWT_SECRET`

**MongoDB**

- MongoDB connection URI
- Database configuration, if externalized

**Kafka**

- Kafka bootstrap server
- Kafka topic configuration, if externalized

**Eureka**

- Eureka server URL

**Application**

- Service ports
- Environment/profile configuration
- Database URLs

### Example `.env`

The following is an illustrative example. Use the actual variable names referenced in your `docker-compose.yml`.

```dotenv
MYSQL_ROOT_PASSWORD=replace_with_secure_password
MYSQL_DATABASE=auth_jwt_db

JWT_SECRET=replace_with_secure_secret

MONGODB_URI=mongodb://mongodb:27017

KAFKA_BOOTSTRAP_SERVERS=kafka:9092

EUREKA_SERVER_URL=http://eureka-server:8761/eureka
```

Do not use these example values as production credentials.



---

## 13. Running the Project Locally

### Prerequisites

Install the following:

- Java 17
- Docker Desktop
- Docker Compose
- Git
- Postman

Maven is required if using Dockerfiles that expect prebuilt JAR files.

If your Dockerfiles use a multi-stage build, Maven can be executed inside Docker during the image build.

### Step 1: Clone the Repository

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
```

Navigate to the project root:

```bash
cd ecommerce-microservices
```

### Step 2: Configure Environment Variables

Create the `.env` file.

Configure database passwords, JWT secret, service URLs, Kafka, and other required variables.

### Step 3: Validate Docker Compose Configuration

```bash
docker compose config
```

This validates the Compose configuration and resolves environment variables.

### Step 4: Build Docker Images

```bash
docker compose build
```

### Step 5: Start All Services

```bash
docker compose up -d
```

### Step 6: Verify Containers

```bash
docker compose ps
```

Check container status and health checks.

### Step 7: View Logs

```bash
docker compose logs --tail=100
```

View a specific service:

```bash
docker compose logs -f product-service
```

---

## 14. Verify Infrastructure

### Eureka Dashboard

Open:

```text
http://localhost:8761
```

Verify the application services are registered.

### MongoDB

Connect:

```bash
docker exec -it mongodb mongosh
```

Check Product database:

```javascript
use product_db
db.products.find().pretty()
```

Check Order database:

```javascript
use order_db
db.orders.find().pretty()
```

Check Inventory database:

```javascript
use inventory_db
db.inventory.find().pretty()
```

### MySQL

Connect:

```bash
docker exec -it mysql mysql -uroot -p
```

Check the database:

```sql
SHOW DATABASES;

USE auth_jwt_db;

SHOW TABLES;
```

### Kafka Topics

List topics:

```bash
docker exec -it kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:9092 --list
```

Expected topics:

```text
product-created
order-created
```

### Consume Product Events

```bash
docker exec -it kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server kafka:9092 --topic product-created --from-beginning
```

### Consume Order Events

```bash
docker exec -it kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server kafka:9092 --topic order-created --from-beginning
```

---

## 15. End-to-End Application Flow

This section explains how the complete application works from user login to inventory and notification processing.

### Step 1: User Authentication

The client sends login credentials to Auth Service through the API Gateway.

Auth Service validates credentials and returns JWT access and refresh tokens.

The client uses the access token for subsequent protected API calls.

### Step 2: Create a Product

The client sends a product creation request through the API Gateway.

Product Service:

1. Validates the request.
2. Creates the product.
3. Saves the product to MongoDB.
4. Publishes a `ProductCreated` event to Kafka.

The event is published to:

```text
product-created
```

### Step 3: Create an Order

The client sends an order request with the JWT access token.

Order Service:

1. Receives the request.
2. Retrieves product details from Product Service using OpenFeign.
3. Calculates order information.
4. Saves the order to MongoDB.
5. Publishes an `OrderCreated` event to Kafka.

The event is published to:

```text
order-created
```

### Step 4: Inventory Processing

Inventory Service independently consumes the `order-created` event.

It:

1. Identifies the product and ordered quantity.
2. Retrieves the inventory record.
3. Deducts the quantity.
4. Tracks the processed event ID.
5. Saves the updated inventory.

### Step 5: Notification Processing

Notification Service independently consumes the same `order-created` event.

It processes the notification-related information without blocking Order Service.

### Complete Flow

```text
                 CLIENT
                   |
                   v
              API GATEWAY
                   |
                   v
             AUTHENTICATION
                   |
                   v
             CREATE PRODUCT
                   |
                   v
            PRODUCT SERVICE
                   |
           +-------+-------+
           |               |
           v               v
        MongoDB          Kafka
      product_db     product-created
                           |
                           v
                    CREATE ORDER
                           |
                           v
                     ORDER SERVICE
                           |
                           v
                 OpenFeign REST Call
                           |
                           v
                   PRODUCT SERVICE
                           |
                           v
                  Product Response
                           |
                           v
                    Save Order
                           |
                           v
                        Kafka
                    order-created
                           |
                 +---------+---------+
                 |                   |
                 v                   v
           INVENTORY SERVICE   NOTIFICATION SERVICE
                 |                   |
                 v                   v
          Update Inventory    Process Notification
                 |
                 v
              MongoDB
           inventory_db
```

---

## 16. API Testing

Postman is used to test the application.

Use the API Gateway as the entry point:

```text
http://localhost:8080
```

For authentication, use the Auth Service's configured login endpoint.

For protected requests, provide the access token:

```http
Authorization: Bearer <access_token>
```

### Recommended Testing Sequence

1. Register a user.
2. Login and obtain JWT tokens.
3. Create a product.
4. Verify the product in MongoDB.
5. Verify the `product-created` Kafka event.
6. Create an order using the product ID.
7. Verify the order in MongoDB.
8. Verify the `order-created` Kafka event.
9. Verify Inventory Service consumed the event.
10. Verify inventory quantity decreased.
11. Verify Notification Service consumed the order event.
12. Test unauthorized and invalid-token scenarios.

Detailed test cases are documented in:

```text
TESTING.md
```

---

## 17. AWS EC2 Deployment

The project can be deployed to an AWS EC2 Linux instance using Docker Compose.

### Deployment Architecture

```text
                  INTERNET
                     |
                     v
              AWS SECURITY GROUP
                     |
                     v
                 EC2 INSTANCE
                     |
                     v
               DOCKER COMPOSE
                     |
        +------------+------------+
        |            |            |
        v            v            v
    API GATEWAY    EUREKA       KAFKA
        |
        +-----------------------------+
        |              |              |
        v              v              v
      AUTH          PRODUCT          ORDER
        |              |              |
        v              v              v
      MYSQL         MONGODB         MONGODB
                                       |
                              +--------+--------+
                              |                 |
                              v                 v
                          INVENTORY        NOTIFICATION
                              |
                              v
                           MONGODB
```

### Step 1: Launch EC2

Launch a Linux EC2 instance.

Configure:

- Instance type with sufficient memory for the application stack.
- SSH access.
- Security Group.
- Key pair.
- Storage capacity.

This project contains several Spring Boot services along with Kafka, MongoDB, MySQL, Eureka, and Gateway.

A small 1 GB RAM instance is not sufficient for reliably running the entire stack. Use an instance with more memory or deploy the services across separate infrastructure.

### Step 2: Connect to EC2

Connect using SSH:

```bash
ssh -i your-key.pem ec2-user@<EC2_PUBLIC_IP>
```

### Step 3: Install Docker

Install Docker using the appropriate commands for your EC2 Linux distribution.

Verify:

```bash
docker --version
```

Verify Docker Compose:

```bash
docker compose version
```

### Step 4: Clone the Repository

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
```

Navigate to the repository:

```bash
cd ecommerce-microservices
```

### Step 5: Configure Environment Variables

Create the `.env` file:

```bash
nano .env
```

Configure all required environment variables.

Protect the file:

```bash
chmod 600 .env
```

### Step 6: Validate Configuration

```bash
docker compose config
```

### Step 7: Build Images

```bash
docker compose build
```

### Step 8: Start Services

```bash
docker compose up -d
```

### Step 9: Verify Deployment

```bash
docker compose ps
```

Check logs:

```bash
docker compose logs --tail=100
```

### Step 10: Test from Your Local Machine

Use the EC2 public IP as the Postman base URL:

```text
http://<EC2_PUBLIC_IP>:8080
```

Test the complete application flow:

- Login.
- Obtain JWT token.
- Create product.
- Create order.
- Verify database records.
- Verify Kafka events.
- Verify inventory updates.
- Verify notification processing.

---

## 18. AWS Security Group Configuration

Only expose the ports required for external access.

### Public Access

**SSH — 22**

Restrict access to your own IP address.

**API Gateway — 8080**

Allow access from your IP address during testing.

### Internal Ports

Keep the following ports private:

- Eureka — 8761
- Auth Service — 8082
- Product Service — 8081
- Order Service — 8083
- Notification Service — 8084
- Inventory Service — 8085
- MongoDB — 27017
- MySQL — 3306
- Kafka — 9092

Internal services communicate through the Docker network.

Do not expose database ports or Kafka publicly for this deployment.

For production, use HTTPS, stronger access controls, secure secrets management, monitoring, and appropriate network isolation.

---

## 19. Troubleshooting

### Check Container Status

```bash
docker compose ps -a
```

### Check Application Logs

```bash
docker compose logs --tail=100
```

Specific service:

```bash
docker compose logs -f order-service
```

### Check Docker Resource Usage

```bash
docker stats
```

### Check Linux Memory

```bash
free -h
```

### Check Disk Space

```bash
df -h
```

### Check Kafka Topics

```bash
docker exec -it kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:9092 --list
```

### Common Issues

**Container exits**

Check application logs and container exit status.

**Database connection failure**

Verify database container health, credentials, connection URL, and Docker networking.

**Service not registered in Eureka**

Verify Eureka URL, service startup logs, network connectivity, and configuration.

**Kafka events not received**

Verify topic names, Kafka bootstrap server, consumer group configuration, serializers/deserializers, and listener logs.

**Gateway request failure**

Verify Gateway routes, service registration, JWT validity, request path, and downstream service availability.

**Container out of memory**

Check:

```bash
docker stats
free -h
```

A resource-constrained EC2 instance may not be able to run the entire stack.

---

## 20. Stopping and Restarting the Application

Stop containers without deleting persistent database volumes:

```bash
docker compose down
```

Restart:

```bash
docker compose up -d
```

Rebuild application images after code changes:

```bash
docker compose build
docker compose up -d
```

Do not use `docker compose down -v` unless you intentionally want to delete persistent volumes and database data.

---

## 21. Key Design Decisions

### Microservices Instead of Monolith

Each service owns a separate business capability and can be developed and deployed independently.

### API Gateway

Provides a centralized entry point for routing and authentication.

### Eureka

Provides dynamic service discovery rather than hardcoding service addresses.

### MongoDB for Product, Order, and Inventory

Provides flexible document-based storage for business data.

### MySQL for Authentication

Provides relational storage for structured authentication and user data.

### OpenFeign

Simplifies synchronous communication between Order Service and Product Service.

### Kafka

Enables asynchronous event-driven communication between services.

### Separate Kafka Consumer Groups

Allows Inventory and Notification to independently process the same order event.

### Docker Compose

Simplifies local development and deployment by orchestrating the complete application and infrastructure.

### Externalized Configuration

Allows configuration to change between environments without modifying application code.

---

## 22. Future Enhancements

The following improvements can be added to make the project closer to a production-grade system:

- CI/CD pipeline using GitHub Actions.
- Docker image registry.
- AWS ECS or Kubernetes deployment.
- Application Load Balancer.
- HTTPS using TLS certificates.
- Centralized logging.
- Prometheus and Grafana monitoring.
- Distributed tracing.
- Kafka Dead Letter Topics.
- Retry mechanisms.
- Transactional outbox pattern.
- Saga pattern for distributed transactions.
- Inventory reservation and order confirmation workflows.
- Payment Service.
- Notification integration with email provider.
- Redis caching.
- Rate limiting.
- Database backups.
- Secrets management using AWS Secrets Manager.
- Automated integration testing.
- API documentation using Swagger/OpenAPI.

---

## 23. Interview Explanation

### Project Summary

"I developed an E-Commerce backend using Spring Boot microservices. The system includes Authentication, Product, Order, Inventory, and Notification services, along with Spring Cloud Gateway and Eureka for routing and service discovery.

I implemented JWT-based authentication, synchronous communication using OpenFeign, and asynchronous communication using Apache Kafka. Product, Order, and Inventory services use MongoDB, while Auth Service uses MySQL.

I containerized the application using Docker and Docker Compose, configured inter-container communication through a Docker network, externalized configuration using environment variables, and deployed the application to AWS EC2.

I tested the complete flow through Postman, including authentication, product creation, order creation, Kafka event publishing, inventory updates, and notification consumption."

### End-to-End Flow

"After the user logs in, Auth Service generates a JWT token. The client sends the token with subsequent requests through API Gateway.

When a product is created, Product Service persists it in MongoDB and publishes a product-created event to Kafka.

When an order is created, Order Service retrieves product details synchronously using OpenFeign, saves the order, and publishes an order-created event.

Inventory Service and Notification Service consume the order event independently. Inventory updates stock, while Notification Service processes notification-related information.

The services are registered with Eureka, and Docker Compose orchestrates the complete application stack."

---

## 24. Repository Documentation

- `README.md` — Project overview, architecture, setup, deployment, and application flow.
- `TESTING.md` — Functional, integration, security, Kafka, database, Docker, and end-to-end test cases.

---

## 👩‍💻 Author

**Trupti Patil**  
Full Stack Java Developer

- **GitHub:** [trupti-patil23](https://github.com/trupti-patil23)
- **LinkedIn:** [Trupti Patil](https://linkedin.com/in/patiltruptib)