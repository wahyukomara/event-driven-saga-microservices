# Walkthrough - Event-Driven Microservices with Kafka

this sample of  implemented the event-driven Order-Inventory system using the Choreography-based Saga pattern. The system consists of two microservices and a shared library, communicating via Kafka.

## Changes Made

### 1. Infrastructure
- Created [docker-compose.yml](file:///d:/Tutorial/Antigrapity/AS400-CIF/java/microservice/docker-compose.yml) with:
  - **Kafka** (KRaft mode) for event streaming.
  - **PostgreSQL** with two databases (`order_db`, `inventory_db`) for persistence.
- Created [init.sql](file:///d:/Tutorial/Antigrapity/AS400-CIF/java/microservice/init-db/init.sql) for database initialization.

### 2. Common Library
- **[common-dto](file:///d:/Tutorial/Antigrapity/AS400-CIF/java/microservice/common-dto/pom.xml)**: Shared data transfer objects for events.
  - `OrderEvent`: Contains order details and status.
  - `InventoryEvent`: Contains inventory reservation results.

### 3. Order Service (Port 8081)
- **Producer**: Emits `OrderPlaced` event when a new order is received.
- **Consumer**: Listens for `InventoryEvent` and updates order status to `CONFIRMED` or `CANCELLED`.
- **API**: `POST /orders` to trigger the flow.

### 4. Inventory Service (Port 8082)
- **Consumer**: Listens for `OrderEvent`.
- **Logic**: Deducts stock if available (default 100 for demo).
- **Producer**: Emits `RESERVED` or `REJECTED` status back to Kafka.

## How to Run & Test

### Step 1: Start Infrastructure
In the terminal, run:
```powershell
docker-compose up -d
```

### Step 2: Start Services
You can run each service using Maven:
```powershell
# In one terminal
mvn spring-boot:run -pl order-service

# In another terminal
mvn spring-boot:run -pl inventory-service
```

### Step 3: Test the Success Flow (Using Postman)
1. Open Postman and create a new request.
2. Select **POST** as the HTTP method.
3. Enter the URL: `http://localhost:8081/orders`
4. Go to the **Headers** tab and add `Content-Type`: `application/json`.
5. Go to the **Body** tab, select **raw** -> **JSON**, and paste:
```json
{
  "productId": 1,
  "quantity": 5
}
```
6. Click **Send**.

**What to verify:**
1. Check `order-service` logs: Order saved as `PENDING` -> `OrderPlaced` event sent.
2. Check `inventory-service` logs: `OrderPlaced` received -> Stock deducted -> `RESERVED` event sent.
3. Check `order-service` logs: `RESERVED` received -> Order status updated to `CONFIRMED`.

### Step 4: Test the Failure Flow (Insufficient Stock)
In Postman, modify the body of the same request to request a quantity that exceeds stock (default stock is 100):
```json
{
  "productId": 1,
  "quantity": 999
}
```
Click **Send**.

**What to verify:**

1. `order-service` status will be updated to `CANCELLED`.
2. `inventory-service` logs will show "Insufficient stock".
## Key Technologies Used
- **Java 21**: Virtual threads enabled for high-concurrency Kafka listeners.
- **Spring Boot 3.x**: Modern Spring Data JPA and Spring Kafka.
- **Lombok**: Reduced boilerplate code.
- **PostgreSQL**: Reliable persistence for distributed transactions.

> [!TIP]
> The `Order ID` is used as the Kafka message key to ensure that all events for a specific order are processed in the same partition, guaranteeing order of events.

## Step 5: Querying the Database (Optional)
Your databases run inside a Docker container named `postgres`. 

**To check the Order Service database (`order_db`):**
```powershell
docker exec -it postgres psql -U user -d order_db
```
*Run:* `SELECT * FROM orders;`
*Exit:* `\q`

**To check the Inventory Service database (`inventory_db`):**
```powershell
docker exec -it postgres psql -U user -d inventory_db
```
*Run:* `SELECT * FROM inventory;`
*Exit:* `\q`

## Step 6: Monitoring Kafka Topics
You can actively monitor messages passing through the Kafka topics in real-time by using the Kafka console consumer inside the Kafka container.

**To watch the `order-events` topic:**
Open a new PowerShell terminal and run:
```powershell
docker exec -it kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic order-events --from-beginning
```

**To watch the `inventory-events` topic:**
Open a new PowerShell terminal and run:
```powershell
docker exec -it kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic inventory-events --from-beginning
```

*(Tip: Keep these windows open on the side! When you fire requests from Postman, you will see the JSON event payloads instantly log to these terminals.)*
