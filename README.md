# 🏨 Hotel Management System — Microservices Architecture

A production-style **Hotel Management System** built using **Spring Boot Microservices**, featuring service discovery, centralized configuration, an API Gateway with JWT authentication, and independent services for users, hotels, bookings, payments, inventory, and notifications.

---

## 📐 Architecture Overview

```
                          ┌─────────────────────┐
                          │   Postman / Client    │
                          └──────────┬──────────┘
                                     │
                                     ▼
                          ┌─────────────────────┐
                          │     API Gateway       │ :8080
                          │  (JWT Auth Filter)     │
                          └──────────┬──────────┘
                                     │  (routes via service name)
                  ┌──────────────────┼──────────────────┐
                  ▼                  ▼                  ▼
          ┌───────────────┐ ┌───────────────┐ ┌───────────────┐
          │ User Service   │ │ Hotel Service  │ │ Booking Service│
          │     :8081      │ │     :8082      │ │     :8083      │
          └───────────────┘ └───────────────┘ └───────────────┘
                  ▼                  ▼                  ▼
          ┌───────────────┐ ┌───────────────┐ ┌───────────────┐
          │Inventory Service│ │Payment Service │ │Notification Svc│
          │     :8084       │ │     :8085      │ │     :8086      │
          └───────────────┘ └───────────────┘ └───────────────┘
                                     │
                  ┌──────────────────┴──────────────────┐
                  ▼                                      ▼
        ┌───────────────────┐              ┌───────────────────┐
        │  Service Discovery  │              │   Config Server     │
        │   (Eureka) :8761    │◄────────────►│      :8888          │
        └───────────────────┘              └───────────────────┘
                  │
                  ▼
        ┌───────────────────┐
        │   PostgreSQL :5432  │
        │  (6 separate DBs)    │
        └───────────────────┘
```

All business services register themselves with **Eureka**, fetch shared settings from the **Config Server**, and are accessed by clients exclusively through the **API Gateway**, which validates JWT tokens before forwarding requests.

---

## 🧰 Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.2.0 |
| Cloud Tooling | Spring Cloud 2023.0.3 |
| Service Discovery | Netflix Eureka |
| API Gateway | Spring Cloud Gateway |
| Config Management | Spring Cloud Config Server (native profile) |
| Security | Spring Security + JWT (jjwt 0.11.5) |
| Persistence | Spring Data JPA + PostgreSQL |
| Build Tool | Maven (multi-module project) |
| API Testing | Postman |

---

## 🗂️ Services & Ports

| Service | Port | Responsibility |
|---|---|---|
| `service-discovery` | 8761 | Eureka registry — service lookup |
| `config-server` | 8888 | Centralized configuration store |
| `api-gateway` | 8080 | Single entry point + JWT validation + routing |
| `user-service` | 8081 | Registration, login, JWT issuance, profile |
| `hotel-service` | 8082 | Hotel & room CRUD |
| `inventory-service` | 8084 | Room availability tracking (reserve/release) |
| `booking-service` | 8083 | Booking lifecycle management |
| `payment-service` | 8085 | Payment processing & refunds |
| `notification-service` | 8086 | Booking/payment notifications (console-logged) |

---

## 🗄️ Databases

Each service owns its own PostgreSQL database (Database-per-Service pattern):

| Database | Used by |
|---|---|
| `user_db` | user-service |
| `hotel_db` | hotel-service |
| `booking_db` | booking-service |
| `inventory_db` | inventory-service |
| `payment_db` | payment-service |
| `notification_db` | notification-service |

PostgreSQL credentials (default/dev): `username: postgres`, `password: postgres`, `port: 5432`.

---

## ✅ Prerequisites

- **Java 21** (JDK)
- **Maven 3.8+**
- **PostgreSQL** (running locally on port 5432, with the 6 databases above created)
- **IntelliJ IDEA** (or any IDE with Maven support)
- **Postman** (Desktop app recommended — the web version cannot reach `localhost`)

> **Note:** RabbitMQ/Docker are **not required**. This project intentionally uses plain REST calls instead of message queues, and runs all services locally via `mvn spring-boot:run` rather than containers.

---

## 🚀 Running the Project

Services **must** be started in this exact order, each in its own terminal, and left running:

```bash
# 1. Service Discovery (Eureka) — must be first
cd service-discovery
mvn spring-boot:run

# 2. Config Server
cd config-server
mvn spring-boot:run

# 3. API Gateway
cd api-gateway
mvn spring-boot:run

# 4–9. Business services (any order, after the above 3 are UP)
cd user-service          && mvn spring-boot:run
cd hotel-service         && mvn spring-boot:run
cd inventory-service     && mvn spring-boot:run
cd booking-service       && mvn spring-boot:run
cd payment-service       && mvn spring-boot:run
cd notification-service  && mvn spring-boot:run
```

### Verify everything is running
Open **http://localhost:8761** — the Eureka dashboard should list all 8 services (excluding Eureka itself) as **UP**, each registered against `localhost` or your machine's hostname (not a stray IP/Docker address — see Troubleshooting below).

---

## 🔐 Authentication Flow

1. `POST /api/users/register` or `POST /api/users/login` → returns a JWT `token`
2. For **every other request**, attach the token as a header:
   ```
   Authorization: Bearer <token>
   ```
3. The API Gateway's `JwtAuthFilter` validates the token before forwarding the request to the target microservice.

---

## 📁 Project Structure

```
Hotel_Management_System/
├── pom.xml                     ← parent Maven POM
├── service-discovery/
├── config-server/
├── api-gateway/
├── user-service/
├── hotel-service/
├── inventory-service/
├── booking-service/
├── payment-service/
└── notification-service/
```

Each service follows the standard layered structure:
```
src/main/java/com/hotel/<service>/
├── <Service>Application.java
├── entity/
├── dto/
├── repository/
├── service/
└── controller/
```

---

## 🛠️ Troubleshooting Notes (lessons from development)

| Symptom | Cause | Fix |
|---|---|---|
| `500 Internal Server Error` on login/register via Gateway only (works directly on the service port) | Eureka registered the service against a stray virtual-network IP (e.g. Docker Desktop adapter) instead of `localhost` | In every service's `application.yml`, set: `eureka.instance.prefer-ip-address: false` and `eureka.instance.hostname: localhost` |
| `An expected CSRF token cannot be found` | Spring Security's default CSRF protection was active on the Gateway | Add a `SecurityConfig` bean in `api-gateway` that disables CSRF (`csrf.disable()`) — JWT filter handles auth instead |
| `503 Service Unavailable` from Gateway for a specific service | That service crashed or was never restarted after a config change, so Eureka has no healthy instance | Restart the specific service; confirm it appears `UP` on `http://localhost:8761` |
| `405 Method Not Allowed` | Wrong HTTP method selected in Postman (e.g. `PUT` instead of `POST`) | Check the endpoint table in `USER_GUIDE.md` for the correct method |
| `Web server failed to start. Port already in use` | A previous instance of the service is still running | `netstat -ano | findstr :<port>` to find the PID, then `taskkill /PID <pid> /F` |

---

## 📌 Status

✅ All 9 services implemented, integrated, and verified end-to-end (Register → Login → Hotel → Inventory → Booking → Payment → Notification).

See **`USER_GUIDE.md`** for the complete API reference and a step-by-step Postman walkthrough.
