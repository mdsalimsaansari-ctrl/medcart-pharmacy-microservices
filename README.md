# MedCart Pharmacy Microservices

Standalone **MedCart Pharmacy** microservices platform built with **Java 17**, **Spring Boot 3.3.4**, **Spring Cloud 2023.0.3**, **Apache Kafka (KRaft)**, **PostgreSQL 15**, and a **JSP + Tiles-style + Plain JS/CSS** web UI.

> **Port Note:** Default ports match standard local conventions (`8761`, `8080`–`8086`, `5432`, `9092`, `8088`). Stop `grocery-microservices` containers/services before starting MedCart, or override ports via environment variables.

## Services, Ports & Databases

| Module | Port | PostgreSQL DB (Active Default) | Role |
| :--- | :---: | :--- | :--- |
| `discovery-service` | **`8761`** | None | Netflix Eureka Registry |
| `api-gateway` | **`8080`** | None | Spring Cloud Gateway, CORS, JWT filter, `lb://` routing |
| `product-service` | **`8081`** | **`medcart_product`** | Medicines & healthcare catalog CRUD |
| `order-service` | **`8082`** | **`medcart_order`** | Order placement, OpenFeign stock client, Kafka producer |
| `inventory-service` | **`8083`** | **`medcart_inventory`** | SKU stock check, update & deduction |
| `auth-service` | **`8085`** | **`medcart_auth`** | Signup, login, JWT, lockout & login audit logs |
| `web-ui` | **`8086`** | None (`localStorage` cart/JWT) | Storefront & Admin Console (JSP + Tiles-style + Plain JS/CSS) |

## Docker Infrastructure (`docker-compose.yml`)

| Container | Port | Purpose |
| :--- | :---: | :--- |
| `medcart-postgres` | **`5432`** | PostgreSQL 15 (`medcart_auth`, `medcart_product`, `medcart_inventory`, `medcart_order`) |
| `medcart-kafka` | **`9092`** | Apache Kafka 3.7 KRaft (`pharmacy-order-placed-topic`, 3 partitions) |
| `medcart-adminer` | **`8088`** | Browser DB UI (System: `PostgreSQL`, Server: `postgres`, User/Pass: `postgres`) |

## Quick Start

1. Start Docker infrastructure:
   ```bash
   docker-compose up -d
   ```
2. Start services in order (IntelliJ Services tab or `mvn spring-boot:run -pl <module>`):
   1. `discovery-service` (`:8761`)
   2. `api-gateway` (`:8080`)
   3. `auth-service` (`:8085`), `product-service` (`:8081`), `inventory-service` (`:8083`), `order-service` (`:8082`)
   4. `web-ui` (`:8086`)
3. Open **http://localhost:8086** (Storefront) or **http://localhost:8086/admin** (Admin Console).

## Seeded Demo Accounts
- **Admin:** `admin@medcart.com` / `admin123`
- **Customer:** `customer@medcart.com` / `password123`
