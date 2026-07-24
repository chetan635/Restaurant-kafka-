# Order Management System (OMS) - Event-Driven Microservices

This repository contains a fully-functional, event-driven Order Management System built with **Spring Boot 3.4.1**, **Apache Kafka**, and **PostgreSQL (Supabase)**.

The system demonstrates a reactive, loosely coupled architecture where multiple services collaborate asynchronously using event choreographies.

---

## 1. System Architecture

The platform consists of **6 microservices** communicating via Kafka event streams:

```
                  [ Kafka Broker ]
  ┌───────────────────────┼────────────────────────┐
  ▼ (orders)              ▼ (restaurant-orders)    ▼ (payments)
┌──────────────┐        ┌────────────────────┐   ┌─────────────────┐
│Order Service │        │ Restaurant Service │   │ Payment Service │
│  (Port 8080) │        │     (Port 8081)    │   │   (Port 8082)   │
└──────┬───────┘        └─────────┬──────────┘   └────────┬────────┘
       │                          │                       │
       ▼                          ▼                       ▼
┌──────────────────────────────────────────────────────────────────┐
│                      [ Notification Service ]                    │
│                            (Port 8084)                           │
└──────────────────────────────────────────────────────────────────┘
       ▲                          ▲                       ▲
       │                          │                       │
┌──────┴───────┐        ┌─────────┴──────────┐   ┌────────┴────────┘
│  Analytics   │        │  Delivery Service  │   ▼ (deliveries)
│   Service    │        │     (Port 8083)    │
│  (Port 8085) │        └────────────────────┘
└──────────────┘
```

### Microservices Overview:
1. **Order Service (Port `8080`)**: Entry point. Persists orders (`PENDING`) and publishes `OrderCreatedEvent`.
2. **Restaurant Service (Port `8081`)**: Validates orders against available menu items and restaurant operating hours. Publishes `OrderAcceptedEvent` or `OrderRejectedEvent`.
3. **Payment Service (Port `8082`)**: Listens to accepted orders, processes payment details, and publishes `PaymentSucceededEvent` or `PaymentFailedEvent`.
4. **Delivery Service (Port `8083`)**: Listens to successful payments, assigns available delivery partners (`AVAILABLE` -> `BUSY`), and publishes delivery lifecycle events.
5. **Notification Service (Port `8084`)**: Listens to all topics and prints real-time status updates/customer alerts to the console.
6. **Analytics Service (Port `8085`)**: Aggregates time-series reporting data (total orders, daily revenue, average delivery time, success ratios) and serves dashboard APIs.

---

## 2. Ports and Service Mappings

| Service Name | Port | Database Schema | Primary Responsibility |
| :--- | :--- | :--- | :--- |
| **Order Service** | `8080` | `orders`, `order_items` | REST API for order creation & status tracking |
| **Restaurant Service** | `8081` | `restaurants`, `menu_items` | Restaurant validation & order acceptance |
| **Payment Service** | `8082` | `payments` | Simulates payment gateways and transactions |
| **Delivery Service** | `8083` | `deliveries`, `delivery_partners` | Dispatcher assigning available drivers |
| **Notification Service** | `8084` | `notifications` | Simulates customer SMS/Email alerts |
| **Analytics Service** | `8085` | `analytics_summary`, `restaurant_statistics`, `payment_statistics`, `delivery_statistics` | Aggregates analytical reports & daily metrics |

---

## 3. Database Credentials (Supabase)

All services are configured to connect to a centralized Supabase PostgreSQL instance:
* **Host**: `jdbc:postgresql://aws-1-ap-south-1.pooler.supabase.com:6543/postgres?prepareThreshold=0`
* **Username**: `postgres.xquuynxrqwjegtfmfwhs`
* **Password**: `OrderManagementSystem635`

> [!NOTE]
> The database URL includes `?prepareThreshold=0` to resolve prepared statement conflicts with Supabase's transaction pooler.

---

## 4. Run Instructions

### Prerequisites
* Docker and Docker Compose installed.

### Spin up the Ecosystem
Run the following command at the root of the project to build all services and launch Kafka and PostgreSQL:
```bash
docker-compose down
docker-compose up --build -d
```

Check the status of all containers:
```bash
docker-compose ps
```

---

## 5. End-to-End Testing Walkthrough (CLI/curl)

Follow these `curl` commands in chronological order to simulate a complete customer journey:

### Step 1: Pre-populate Restaurant Data
Before creating orders, register a restaurant and its menu items:
```bash
# 1. Create Pizza Palace Restaurant
curl -X POST http://localhost:8081/restaurants \
  -H "Content-Type: application/json" \
  -d '{"name": "Pizza Palace", "isOpen": true}'

# 2. Add Margherita Pizza to Pizza Palace (Assumed Restaurant ID 1)
curl -X POST http://localhost:8081/restaurants/1/menu-items \
  -H "Content-Type: application/json" \
  -d '{"name": "Margherita Pizza", "price": 250.00, "isAvailable": true}'
```

### Step 2: Register a Delivery Partner
Create an available driver so they can be dispatched immediately once the payment succeeds:
```bash
curl -X POST http://localhost:8083/partners \
  -H "Content-Type: application/json" \
  -d '{"name": "John Doe", "phone": "1234567890", "vehicleType": "BIKE", "status": "AVAILABLE"}'
```

### Step 3: Place a New Order
Submit a request to purchase 1 Margherita Pizza from Restaurant ID `1`:
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "restaurantId": 1,
    "items": [
      {
        "foodItemId": 1,
        "quantity": 1,
        "price": 250.00
      }
    ]
  }'
```

### Step 4: Advance Delivery Stages
Simulate the driver completing the delivery steps (Assumed Order ID `1`):
```bash
# 1. Driver picks up order from restaurant
curl -X POST http://localhost:8083/deliveries/1/pickup

# 2. Driver starts heading to customer location
curl -X POST http://localhost:8083/deliveries/1/out-for-delivery

# 3. Driver delivers order (releases driver back to AVAILABLE status)
curl -X POST http://localhost:8083/deliveries/1/deliver
```

### Step 5: Read Notifications History
View the customer notifications generated for each status change:
```bash
curl -X GET http://localhost:8084/notifications/1
```

### Step 6: Query Dashboard Analytics
View the real-time analytical aggregation of today's business trends:
```bash
curl -X GET http://localhost:8085/analytics/dashboard
```
