# Room Reservation System

A robust, scalable microservices-based system designed for managing room bookings, featuring role-based access control (RBAC), JWT authentication, and inter-service communication.

## 🏗️ Architecture Overview

The system is composed of four core services communicating via REST APIs, with an **API Gateway** acting as the central entry point. Each service maintains its own isolated **PostgreSQL** database.

| Service | Responsibility | Database |
| :--- | :--- | :--- |
| **Auth Service** | Authentication, JWT generation, Role management | `auth_db` |
| **Room Service** | Room CRUD operations | `resource_db` |
| **Reservation Service** | Booking lifecycle and validation | `reservation_db` |
| **API Gateway** | Centralized routing and security | N/A |

## 🚀 Key Features

* **Security:** Stateless authentication using JWT and RBAC (Roles: `ROLE_ADMIN`, `ROLE_USER`).
* **Inter-Service Communication:** Utilizes **OpenFeign** for synchronous communication between services.
* **Overlap Prevention:** Database-level validation ensuring no two `CONFIRMED` reservations overlap for the same room.
* **API Documentation:** Interactive documentation via **Swagger/OpenAPI** available at each service's `/swagger-ui.html`.

## 🛠️ Tech Stack

* **Language:** Java 17
* **Framework:** Spring Boot, Spring Security, Spring Data JPA
* **Database:** PostgreSQL
* **Auth:** JWT (BCrypt hashing)
* **Client:** OpenFeign
* **API Docs:** Springdoc OpenAPI
* **Build Tool:** Gradle

## 📋 API Usage

1. **Login:** Send a `POST` request to `/auth/login` to receive your JWT.
2. **Authorization:** Include the header: `Authorization: Bearer <TOKEN>` in all requests.
3. **Admin Actions:** Full CRUD access for rooms and all reservation views.
4. **User Actions:** Read-only access for rooms and management of own reservations.

## ⚙️ How to Run

1. **Database:** Ensure PostgreSQL is running and create three databases: `auth_db`, `resource_db`, `reservation_db`.
2. **Start Services:** Launch in the following order:
   - Auth Service
   - Room Service
   - Reservation Service
   - API Gateway
3. **Access:** Use the provided Swagger links (e.g., `http://localhost:8082/swagger-ui.html`) to test endpoints.
   auth-service --> http://localhost:8081/auth/swagger-ui/index.html#/
   room-service --> http://localhost:8082/room-api/swagger-ui/index.html#/
   reservation-service --> http://localhost:8083/reservation-api/swagger-ui/index.html#/
   

## 📋 Test Credentials

| Username | Password | Role |
| :--- | :--- | :--- |


## 🚀 Future Roadmap

* Service Discovery (Eureka) & Config Server
* Fault Tolerance (Resilience4j Circuit Breakers)
* Event-driven architecture (Kafka)
* Docker & Kubernetes deployment

---
**Author:** Shridhar Patil
*Backend Java Developer | Java • Spring Boot • Microservices • PostgreSQL • Kafka • AWS*
