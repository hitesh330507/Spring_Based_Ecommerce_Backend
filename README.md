# E-Commerce Microservices Backend

A robust, scalable E-Commerce backend built using a modern microservices architecture with Spring Boot. Containerized and orchestrated using Docker and Docker Compose.

## Architecture overview

This project splits the core e-commerce logic into separate, highly-focused microservices. This allows independent scaling, deployment, and technology choices per service.

### Microservices
- **Auth Service**: User registration, login, and JWT token generation/validation.
- **Product Service**: Catalog management, product queries, and inventory tracking.
- **Cart Service**: User shopping cart management powered by Redis.
- **Order Service**: Handles the checkout process and order lifecycle.
- **Payment Service**: Processing user payments (simulated).
- **Notification Service**: Triggers asynchronous notifications (e.g., email or SMS) via event-driven flows.
- **API Gateway (Nginx)**: Central entry point routing traffic securely to the internal microservices with rate limiting enabled.

## 🛠 Tech Stack

- **Framework**: Spring Boot 3 & Java 21
- **Gateway**: Nginx
- **Database**: PostgreSQL
- **Caching/Session**: Redis
- **Security**: Spring Security & JWT (JSON Web Tokens)
- **Containerization**: Docker & Docker Compose
- **Build Tool**: Maven

## 📋 Prerequisites

- **Java 21**
- **Maven 3.8+**
- **Docker & Docker Compose**

## 🔧 Setup & Installation

### 1. Configure the Environment

Create a `.env` file in the root of the project using the provided example:

```bash
cp .env.example .env
```
_Update `.env` with your secure custom values for Database credentials and JWT secrets._

### 2. Build the Project

Build the parent and all child modules utilizing Maven:

```bash
mvn clean install -DskipTests
```

### 3. Run with Docker Compose

Start the database, redis cache, and all the microservices concurrently:

```bash
docker-compose up --build -d
```

Check the status of your containers to make sure they are healthy:

```bash
docker-compose ps
```

## 🌐 API Endpoints
All API requests should be sent to the API Gateway running on port `80`.

- **Auth API**: `POST http://localhost/api/auth/login`
- **Product API**: `GET http://localhost/api/products`
- **Cart API**: `GET http://localhost/api/cart`
- **Order API**: `POST http://localhost/api/orders`
- **Payment API**: `POST http://localhost/api/payments`
- **Health Check**: `GET http://localhost/health`

_For full API documentation (Swagger/OpenAPI), please generate and refer to the specific microservices documentation._

## 🛡️ License
This project is open-source and free to be used for educational and demonstrative purposes.
