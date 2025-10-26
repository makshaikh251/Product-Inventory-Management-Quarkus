# 🧲 Product Inventory Management – Quarkus Reactive

A lightweight **Quarkus Reactive** application for managing product inventory, demonstrating:

* **Reactive REST endpoints** (Mutiny + RESTEasy Reactive)
* **External service integration** via **Reactive REST Client**
* **Fault tolerance** (retry, timeout, circuit breaker, fallback)
* **Strategy Pattern** (`LowStockPolicy`)
* **Clean layered architecture** (Controller → Service → Repository → Adapter)
* **In-memory reactive repository** (no database dependency)
* **Comprehensive exception handling**

---

## ⚙️ Tech Stack

| Layer           | Technology                   |
| --------------- | ---------------------------- |
| Framework       | Quarkus 3.x                  |
| Language        | Java 17                      |
| Reactive API    | Mutiny (`Uni`, `Multi`)      |
| REST            | RESTEasy Reactive            |
| Client          | Quarkus Reactive REST Client |
| Fault Tolerance | SmallRye Fault Tolerance     |
| Validation      | Hibernate Validator          |
| Testing         | Quarkus JUnit5, RestAssured  |

---

## 🏗️ Architecture Overview

```text
                  Controller (ProductController)
                        ⬇️
                  Service (ProductService)
                        ⬇️
         Repository (ProductMemoryRepository)
                        ⬇️
Adapter + REST Client (RestStockNotifierAdapter)
                        ⬇️
     Mock External Service (MockStockNotificationResource)
```

---

## 🧠 Design Highlights

### 🔹 **Strategy Pattern**

* Implemented via `LowStockPolicy` interface and `DefaultLowStockPolicy` class.
* Allows changing low-stock detection rules without touching the core logic.

### 🔹 **Adapter Layer**

* `RestStockNotifierAdapter` implements `StockNotifierPort`.
* Decouples business logic from REST client integration.

### 🔹 **Fault Tolerance**

* Retry, timeout, circuit breaker, and fallback are implemented on the adapter layer.

```java
@Retry(maxRetries = 2)
@Timeout(1000)
@CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 2000)
@Fallback(fallbackMethod = "fallback")
```

### 🔹 **Global Exception Handling**

* A single `GlobalExceptionMapper` handles:

    * Validation errors → 400
    * JAX-RS exceptions → their native code (e.g., 404)
    * Other errors → 500

---

## 🚀 Run Locally

### Prerequisites

* Java 17+
* Maven 3.9+
* No database needed (runs fully in-memory)

### Steps

```bash
# 1. Clean & build
mvn clean compile

# 2. Run in dev mode
mvn quarkus:dev
```

Server runs at **[http://localhost:8080](http://localhost:8080)**

---

## 📡 API Endpoints

| Method     | Endpoint                 | Description                |
| ---------- | ------------------------ | -------------------------- |
| **POST**   | `/products`              | Create new product         |
| **GET**    | `/products`              | List all products          |
| **GET**    | `/products/{id}`         | Get product by ID          |
| **PUT**    | `/products/{id}`         | Update product             |
| **DELETE** | `/products/{id}`         | Delete product             |
| **POST**   | `/external/stock-notify` | Mock external API endpoint |

---

## 🧪 Example API Calls

### Create Product

```bash
curl -s -X POST http://localhost:8080/products \
  -H 'Content-Type: application/json' \
  -d '{"name":"Pen","description":"Blue gel pen","price":10.5,"stock":3,"supplierId":"sup-1"}'
```

### Get All Products

```bash
curl -s http://localhost:8080/products
```

### Update Product

```bash
curl -s -X PUT http://localhost:8080/products/{id} \
  -H 'Content-Type: application/json' \
  -d '{"name":"Pen Pro","price":12.0,"stock":2}'
```

### Delete Product

```bash
curl -i -X DELETE http://localhost:8080/products/{id}
```

---

## 🧯 Testing

### Run All Tests

```bash
mvn test
```

### Included Tests

| Test                          | Description                          |
| ----------------------------- | ------------------------------------ |
| **ProductControllerTest**     | Full CRUD + validation + integration |
| **DefaultLowStockPolicyTest** | Unit test for low-stock threshold    |

---

## 💚 Exception Response Format

**Example (Validation Failure)**

```json
{
  "timestamp": "2025-10-26T20:10:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "products",
  "details": [
    "name: must not be blank",
    "price: must be zero or positive"
  ]
}
```

---

## 🧰 Configuration

`src/main/resources/application.properties`

```properties
# HTTP
quarkus.http.port=8080

# Inventory threshold
inventory.low-stock.threshold=5

# REST Client config (points to local mock)
stock-notify-client/mp-rest/url=http://localhost:8080
stock-notify-client/mp-rest/connectTimeout=2000
stock-notify-client/mp-rest/readTimeout=3000

# Logging
quarkus.log.level=INFO
```

---

## 🛠️ Folder Structure

```
src/main/java/org/example
├── controller/              → REST layer ✅
├── domain/                  → Business logic layer ✅
│   ├── model/               → Domain entity or DTO ✅
│   ├── policy/              → Strategy pattern ✅
│   ├── port/                → Interface/Port ✅
│   └── service/             → Service layer ✅
├── dto/                     → Request/Response models ✅
├── exception/               → Error handling ✅ (rename to common/exception if you want to align fully)
│   ├── ErrorResponse.java
│   └── GlobalExceptionMapper.java
├── repositories/            → In-memory data store ✅
│   └── ProductMemoryRepository.java
├── adapter/                 → Outbound adapter (REST or DB integration)
│   └── RestStockNotifierAdapter.java
├── client/                  → REST client definition ✅
│   └── StockNotificationClient.java
└── Main.java

```

---

## 🧰 Extending Further

| Feature           | How to Add                                                 |
| ----------------- | ---------------------------------------------------------- |
| Database          | Replace in-memory repo with Panache ORM / MongoDB Reactive |
| Queue integration | Replace fallback with async queue (Kafka, JMS)             |
| Authentication    | Add `quarkus-oidc` or `quarkus-security`                   |
| Observability     | Add `quarkus-smallrye-health`, `metrics`, `openapi`        |

---
