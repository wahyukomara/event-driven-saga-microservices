<h1 align="center">Event-Driven Microservices: Choreography Saga Pattern</h1>
<p align="center">
  <i>A highly scalable, distributed transaction system leveraging Apache Kafka, Java 21, and Spring Boot 3.</i>
</p>

## 🚀 Professional Overview
This project showcases a production-ready application of the **Choreography-based Saga Pattern** to ensure eventual data consistency across independently deployed microservices, completely avoiding single points of failure inherently found in traditional centralized orchestration.

### 🛠️ Tech Stack Foundational Highlights
- **Languages/Frameworks:** Java 21 (Virtual Threads Enabled), Spring Boot 3.x, Spring Data JPA, Spring Kafka
- **Message Broker:** Apache Kafka (KRaft mode; ZooKeeper-less architecture)
- **Persistency:** PostgreSQL 15 (Independent databases per microservice to enforce bounded contexts)
- **DevOps/Orchestration:** Docker, Docker Compose
- **Tooling:** Lombok, Maven multi-module architecture

---

## 🏛 Architecture & Saga Flow
The system consists of two completely isolated boundaries communicating entirely asynchronously via event streams.

1. **Order Service (Initiator):** Receives HTTP request, stores order in `PENDING` state, and publishes an `OrderPlaced` event.
2. **Inventory Service (Reactor):** Consumes the event, validates physical stock metrics.
    - If valid: Deducts inventory and publishes `InventoryReserved` event.
    - If invalid: Publishes `InventoryRejected` event.
3. **Closing the Loop:** Sequence completes when the Order Service computes the return events and finalizes the order record iteratively (`CONFIRMED` or `CANCELLED`).

### 📦 Key Features Implemented:
- **Resilient Distributed Transactions:** No synchronous HTTP chains (Zero Feign Clients). 
- **Message Ordering & Idempotency:** Utilizing deterministic Order IDs as Kafka message keys to process domain events strictly in-order and prevent double-deduction.
- **Microservice Isolation:** Polyglot persistence mindset. Each service mounts its own decoupled persistence layers.

---

## 📸 Demo & Screen Captures
*(Please refer to the `/CititinFolder/` directory for architectural screenshots and API executions.)*

![Architecture & Flow](CititinFolder/screenshot.png)

---

## 💻 Quick Start & Walkthrough

### 1. Boot up Infrastructure
```bash
docker-compose up -d
```
*(Spins up Apache Kafka natively coupled and separated PostgreSQL bases (`order_db`, `inventory_db`).)*

### 2. Ignite the Microservices
In standard isolated runtimes:
```bash
mvn spring-boot:run -pl order-service
mvn spring-boot:run -pl inventory-service
```

### 3. Executing the Saga (Postman / CURL)
Send a POST request referencing the desired `productId` and `quantity`. 

**Endpoint:** `POST http://localhost:8081/orders`

**Payload (Success):**
```json
{
  "productId": 1,
  "quantity": 5
}
```

**Payload (Failure / Insufficient Stock test):**
```json
{
  "productId": 1,
  "quantity": 999
}
```

### 4. Cross-Verification Tracking
Actively listen to Kafka topics in bare instances via Docker Exec:
```bash
docker exec -it kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic order-events --from-beginning
```
