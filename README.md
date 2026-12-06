
# CircuitGuard - Resilient Order Management System

A Spring Boot microservices application demonstrating the
Circuit Breaker design pattern using Resilience4j and
Spring Cloud Netflix Eureka.

The application simulates an e-commerce order processing
system where the Order Service communicates with an
Inventory Service to verify product availability.

CircuitGuard demonstrates how a distributed application
can protect itself from downstream service failures,
prevent cascading failures, and recover automatically.

## 1. Technology Stack

- Java 21
- Spring Boot 3.5.7
- Spring Cloud 2025.0.1
- Spring Cloud Netflix Eureka
- Resilience4j 2.3.0
- Spring Data JPA
- MySQL 8
- Flyway Database Migration
- Spring Boot Actuator
- Maven
- Lombok

## 2. Architecture

The application consists of three independent Spring Boot
applications.

### Discovery Server

Responsible for:
- Registering microservices.
- Maintaining the service registry.
- Providing service discovery.
- Supporting service instance resolution.

Port: 8761

### Order Service

Responsible for:
- Accepting customer orders.
- Communicating with Inventory Service.
- Applying the Circuit Breaker pattern.
- Persisting confirmed orders.
- Handling downstream service failures.

Port: 8081

### Inventory Service

Responsible for:
- Maintaining product inventory.
- Checking product availability.
- Returning stock information.
- Simulating service failures and slow responses.

Port: 8082

### Database Architecture

Each business microservice owns its own database.

- order_db: Stores customer orders.
- inventory_db: Stores product inventory.

Flyway manages database schema creation and versioning.

## 3. Architecture Diagram

```mermaid
flowchart TB
    Client[Postman / Client]

    subgraph Eureka["Discovery Server - 8761"]
        Registry[Eureka Registry]
    end

    subgraph Order["Order Service - 8081"]
        Controller[Order Controller]
        Service[Order Service]
        CB[Resilience4j Circuit Breaker]
        OrderDB[(order_db)]
        Controller --> Service
        Service --> CB
        Service --> OrderDB
    end

    subgraph Inventory["Inventory Service - 8082"]
        InventoryController[Inventory Controller]
        InventoryService[Inventory Service]
        InventoryDB[(inventory_db)]
        InventoryController --> InventoryService
        InventoryService --> InventoryDB
    end

    Client --> Controller
    CB -->|Service Discovery| InventoryController

    Order -. Registration .-> Registry
    Inventory -. Registration .-> Registry
```

## 4. Application Flow

### Normal Flow

1. Client submits an order request.
2. Order Service receives the request.
3. Protected Inventory Client invokes the circuit breaker.
4. Circuit Breaker permits the downstream request.
5. Eureka resolves the Inventory Service instance.
6. Inventory Service checks available stock in MySQL.
7. Inventory Service returns product availability.
8. Order Service validates the requested quantity.
9. Confirmed order is persisted in order_db.
10. Client receives the order confirmation.

### Failure Flow

1. Inventory Service becomes unavailable or starts
   returning errors.
2. Order Service records failed downstream calls.
3. Resilience4j calculates the failure rate.
4. When the configured threshold is exceeded,
   the circuit breaker transitions to OPEN.
5. Further calls are rejected without invoking
   Inventory Service.
6. The fallback method returns a temporary
   service-unavailable response.
7. After the configured waiting period, the circuit
   transitions to HALF_OPEN.
8. A limited number of test calls are permitted.
9. If the test calls succeed, the circuit transitions
   to CLOSED.
10. Normal application communication resumes.

## 5. Circuit Breaker Configuration

| Property | Configuration |
|---|---|
| Circuit breaker name | inventoryService |
| Sliding window type | COUNT_BASED |
| Sliding window size | 5 |
| Minimum calls | 5 |
| Failure rate threshold | 50% |
| Open state duration | 15 seconds |
| Half-open permitted calls | 3 |
| Automatic transition | Enabled |

The circuit breaker uses a count-based sliding window
to evaluate recent downstream calls.

The circuit opens when the configured failure threshold
is reached after the minimum number of calls.

## 6. Circuit Breaker State Machine

```mermaid
stateDiagram-v2
    [*] --> CLOSED
    CLOSED --> OPEN: Failure threshold reached
    OPEN --> HALF_OPEN: Wait duration expires
    HALF_OPEN --> CLOSED: Recovery successful
    HALF_OPEN --> OPEN: Recovery unsuccessful
```

### CLOSED

Normal requests are permitted.
Failures are recorded and monitored.

### OPEN

Further calls to the downstream service are rejected.
The fallback method is executed.

### HALF_OPEN

A limited number of test requests are permitted.
The circuit evaluates whether the downstream service
has recovered.

## 7. Prerequisites

Install the following:

- JDK 21
- Maven 3.9+
- MySQL 8
- Postman

Create the databases:

```sql
CREATE DATABASE order_db;
CREATE DATABASE inventory_db;
```

Configure MySQL credentials in the application.properties
files of Order Service and Inventory Service.

## 8. Running the Application

Build the project:

```bash
mvn clean install
```

Start Discovery Server:

```bash
cd discovery-server
mvn spring-boot:run
```

Start Inventory Service:

```bash
cd inventory-service
mvn spring-boot:run
```

Start Order Service:

```bash
cd order-service
mvn spring-boot:run
```

Eureka Dashboard:

http://localhost:8761

Verify that ORDER-SERVICE and INVENTORY-SERVICE
are registered.

## 9. API Endpoints

### Order Service

| Method | Endpoint | Description |
|---|---|---|
| POST | /api/orders | Create an order |
| GET | /api/orders | Retrieve all orders |
| GET | /api/orders/{id} | Retrieve order by ID |

### Inventory Service

| Method | Endpoint | Description |
|---|---|---|
| GET | /api/inventory/{productCode} | Check availability |
| POST | /api/inventory/simulation | Configure failure simulation |

### Monitoring

| Method | Endpoint | Description |
|---|---|---|
| GET | /actuator/health | Application health |
| GET | /actuator/circuitbreakers | Circuit breaker state |
| GET | /actuator/circuitbreakerevents | Circuit breaker events |
| GET | /actuator/metrics | Application metrics |

Monitoring endpoints belong to their respective service
base URLs. For example:

http://localhost:8081/actuator/health

## 10. Testing Scenarios

### Scenario 1: Normal Operation

Submit an order for LAPTOP001.

Expected:
- Inventory Service responds successfully.
- Circuit remains CLOSED.
- Order is persisted.
- Client receives CONFIRMED status.

### Scenario 2: Downstream Failure

Enable failure simulation:

```json
{
  "failureEnabled": true,
  "delayMillis": 0
}
```

Submit five order requests.

Expected:
- Inventory requests fail.
- Failure rate reaches 100%.
- Circuit transitions to OPEN.
- Fallback is executed.
- Orders are not persisted.

### Scenario 3: Circuit Open

Submit another order request immediately.

Expected:
- Inventory Service is not invoked.
- Request is rejected immediately.
- Fallback response is returned.

### Scenario 4: Automatic Recovery

Disable failure simulation:

```json
{
  "failureEnabled": false,
  "delayMillis": 0
}
```

Wait for the open-state duration to expire.

Expected:
- Circuit transitions to HALF_OPEN.
- Three test calls are permitted.
- Successful calls close the circuit.
- Normal order processing resumes.

### Scenario 5: Slow Service

Enable delayed responses:

```json
{
  "failureEnabled": false,
  "delayMillis": 5000
}
```

Configure slow-call thresholds in Resilience4j.

Expected:
- Slow responses are monitored.
- Slow-call rate contributes to circuit opening.

## 11. Database Migrations

Flyway automatically manages database migrations.

Inventory Service:

`inventory-service/src/main/resources/db/migration/`

Order Service:

`order-service/src/main/resources/db/migration/`

Hibernate uses:

`spring.jpa.hibernate.ddl-auto=validate`

This ensures Hibernate validates the schema instead
of automatically creating or modifying database tables.

## 12. Key Concepts Demonstrated

- Circuit Breaker pattern
- Fault tolerance
- Cascading failure prevention
- Service discovery
- Client-side load balancing
- Microservices communication
- Fallback mechanisms
- Automatic recovery
- Spring AOP and proxy-based interception
- Database-per-service architecture
- Flyway version-controlled migrations
- Application health monitoring

## 13. Future Enhancements

Potential extensions:

- Retry pattern using Resilience4j.
- Bulkhead pattern for resource isolation.
- Rate Limiter for request throttling.
- Prometheus and Grafana monitoring.
- Distributed tracing.
- Multiple Inventory Service instances.
- Automated integration tests for circuit states.

## 14. Project Objective

CircuitGuard demonstrates how to build a resilient
Spring Boot distributed application.

The primary objective is to show how the Circuit Breaker
pattern protects an application against downstream
service failures while supporting automatic recovery.

This project focuses on practical fault tolerance,
service discovery, observability, and clean microservice
architecture.
