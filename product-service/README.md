# 🔐 Product Service - Spring Boot Microservice

Product Service is a Spring Boot-based REST API application built using MongoDB.  
It demonstrates real-world backend development concepts like CRUD operations, layered architecture, DTO pattern, exception handling, logging, and MongoDB integration.

---

# 🧠 Project Highlights

- RESTful CRUD APIs using Spring Boot
- MongoDB integration using Spring Data MongoDB
- DTO-based request/response handling
- Layered architecture (Controller → Service → Repository)
- Global exception handling
- SLF4J logging implementation
- Custom exception support
- Environment variable configuration
- Clean and scalable backend structure

---

# 🚀 Tech Stack

- Java 17
- Spring Boot
- Spring Data MongoDB
- MongoDB
- Maven
- SLF4J Logging

---

# 🏗️ Application Architecture

```text
Client
   ↓
Controller Layer
   ↓
Service Layer
   ↓
Repository Layer
   ↓
MongoDB
```

---

# 📁 Project Structure

```text
product-service/
├── src/main/java/com/productservice/
│
├── controller/
│   └── ProductController.java
│
├── service/
│   ├── ProductService.java
│   └── ProductServiceImpl.java
│
├── repository/
│   └── ProductRepository.java
│
├── model/
│   └── Product.java
│
├── dto/
│   ├── ProductRequestDTO.java
│   └── ProductResponseDTO.java
│
├── mapper/
│   └── ProductMapper.java
│
├── exception/
│   ├── ProductNotFoundException.java
│   ├── ErrorResponse.java
│   └── GlobalExceptionHandler.java
│
├── ProductServiceApplication.java
│
├── src/main/resources/
│   ├── data/
│   │   └── Product.json  
│   ├── application.properties
│   └── application-dev.properties
│
├── ProductService.postman_collection.json
│
├── pom.xml
└── README.md
```

---

# 📦 Product Document Structure

```json
{
  "id": "665f1e8f5f1b3d00123abcde",
  "name": "Laptop",
  "description": "Gaming Laptop",
  "price": 1200,
  "category": "Electronics"
}
```

---

# 🔄 DTO Flow

## ProductRequestDTO
Used for:
- Create Product API
- Update Product API

## ProductResponseDTO
Used for:
- API responses
- Hiding internal entity structure

---

# 🛡️ Exception Handling

Global exception handling implemented using:

```text
@RestControllerAdvice
```

### Supported Exceptions

| Exception | HTTP Status |
|---|---|
| ProductNotFoundException | 404 NOT FOUND |
| Exception | 500 INTERNAL SERVER ERROR |

---

# 📋 REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | /products | Create Product |
| GET | /products | Get All Products |
| GET | /products/{id} | Get Product By ID |
| PUT | /products/{id} | Update Product |
| DELETE | /products/{id} | Delete Product |

---

# 🌱 Database Seed Data (Product.json)

This project includes a seed data file used for initializing MongoDB with test products.

---

## 📄 File Location
```text
src/main/resources/data/Product.json
```

---

## 📦 Purpose
This file contains sample product data used for:
- Testing CRUD APIs
- Preloading MongoDB collection
- Demo purposes during interviews

---

# ⚙️ How to Load Data (MongoDB Compass)

You can easily insert this data using MongoDB Compass UI.

---

## Steps:

1. Open MongoDB Compass  
2. Connect to MongoDB (`mongodb://localhost:27017`)  
3. Select database → `productdb`  
4. Select collection → `product`  
5. Click **Insert Many**  
6. Open `Product.json` file from project  
7. Copy the JSON array  
8. Paste into Compass  
9. Click **Insert**

---

## ✔ After insertion, test using:

```text
GET /products
```

---

# 📮 Postman Collection

Postman collection file available in project root:

```text
ProductService.postman_collection.json
```

### Import Postman Collection

1. Open Postman
2. Click Import
3. Select:
   ```text
   ProductService.postman_collection.json
   ```
4. Test all Product APIs directly

---

# 🧪 Sample API Requests

## Create Product

### POST /products

```json
{
  "name": "Laptop",
  "description": "Gaming Laptop",
  "price": 1500,
  "category": "Electronics"
}
```

---

## Update Product

### PUT /products/{id}

```json
{
  "name": "Updated Laptop",
  "description": "High Performance Laptop",
  "price": 1800,
  "category": "Electronics"
}
```

---

# 📄 Sample API Response

```json
{
  "id": "665f1e8f5f1b3d00123abcde",
  "name": "Laptop",
  "description": "Gaming Laptop",
  "price": 1500,
  "category": "Electronics"
}
```

---

# 📝 Logging

SLF4J logging added for:
- API request tracking
- Debugging
- Error monitoring
- Application flow tracing

### Logging Levels

```properties
logging.level.root=INFO
logging.level.com.productservice=DEBUG
logging.level.org.springframework=ERROR
logging.level.org.mongodb.driver=ERROR
```

---

# ⚙️ Configuration Files

## application.properties

```properties
spring.application.name=product-service

spring.profiles.active=dev

logging.level.root=INFO
logging.level.com.productservice=DEBUG
logging.level.org.springframework=ERROR
logging.level.org.mongodb.driver=ERROR
```

---

## application-dev.properties

```properties
server.port=8080

spring.data.mongodb.uri=${MONGO_URI}
```

---

# 🌍 Environment Variable Configuration

MongoDB URI is configured using environment variables for better security and flexibility.

```properties
spring.data.mongodb.uri=${MONGO_URI}
```

This avoids hardcoding database credentials inside source code.

---

# 🔧 Set Environment Variable

## Windows (CMD)

```cmd
set MONGO_URI=mongodb://localhost:27017/productdb
```

---

## Windows (PowerShell)

```powershell
$env:MONGO_URI="mongodb://localhost:27017/productdb"
```

---

## Mac/Linux

```bash
export MONGO_URI=mongodb://localhost:27017/productdb
```

---

# 🚀 How to Run the Application

## 1. Clone Repository

```bash
git clone https://github.com/your-username/product-service.git
cd product-service
```

---

## 2. Configure MongoDB

Install MongoDB locally or use MongoDB Atlas.

Example MongoDB URI:

```text
mongodb://localhost:27017/productdb
```

---

## 3. Set Environment Variable

Example:

```cmd
set MONGO_URI=mongodb://localhost:27017/productdb
```

---

## 4. Build Project

```bash
mvn clean install
```

---

## 5. Run Application

```bash
mvn spring-boot:run
```

---

# 🧪 Test Application

Application URL:

```text
http://localhost:8080/products
```

Test APIs using:
- Postman Collection
- Browser
- CURL

---

# ✅ Features Implemented

- MongoDB CRUD Operations
- DTO Pattern
- Exception Handling
- Logging
- Layered Architecture
- Constructor Injection
- REST APIs
- Custom Repository Queries
- Environment Variable Support

---

# 🚀 Future Enhancements

- API Gateway Integration
- OAuth2 Authentication
- JWT Security
- Redis Caching
- Docker Support
- Kubernetes Deployment
- Microservices Architecture

---

# 👩‍💻 Author

Trupti Patil

Backend Java Developer  
Java | Spring Boot | MongoDB | REST APIs | AWS