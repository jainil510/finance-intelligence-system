# Finance Intelligence System

A microservices-based expense tracking and analytics system with event-driven architecture.

## Architecture

- **User Service**: Authentication and user management
- **Expense Service**: Expense CRUD operations
- **Analytics Service**: Real-time expense analytics
- **API Gateway**: Centralized routing and security
- **Eureka Server**: Service discovery
- **Kafka**: Event-driven communication

## Quick Start with Docker

### Prerequisites
- Docker and Docker Compose installed
- Java 17 (if running locally)

### Using Docker Compose (Recommended)

1. Clone and navigate to project directory:
```bash
cd finance-intelligence
```

2. Start all services:
```bash
docker-compose up -d
```

3. Verify services are running:
```bash
docker-compose ps
```

### Services will be available at:
- API Gateway: http://localhost:8080
- User Service: http://localhost:8085
- Expense Service: http://localhost:8082
- Analytics Service: http://localhost:8083
- Eureka Server: http://localhost:8761

## Manual Setup (Development)

### Prerequisites
- MySQL 8.0
- Kafka & Zookeeper
- Java 17
- Maven

### 1. Database Setup
```sql
CREATE DATABASE user_db;
CREATE DATABASE expense_db;
CREATE DATABASE analytics_db;
```

### 2. Start Infrastructure
```bash
# Start Kafka & Zookeeper
docker-compose up kafka zookeeper -d

# Start MySQL (or use local installation)
docker-compose up mysql -d
```

### 3. Start Services
```bash
# Terminal 1
cd eureka-server
mvn spring-boot:run

# Terminal 2
cd user-service
mvn spring-boot:run

# Terminal 3
cd expense-service
mvn spring-boot:run

# Terminal 4
cd analytics-service
mvn spring-boot:run

# Terminal 5
cd api-gateway
mvn spring-boot:run
```

## API Testing (via API Gateway)

All requests should go through the API Gateway at `http://localhost:8080`

### 1. Register User
```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"John","email":"john@test.com","password":"password123"}'
```

### 2. Login
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"john@test.com","password":"password123"}'
```

### 3. Create Expense (use JWT token from login response)
```bash
curl -X POST http://localhost:8080/expenses \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"amount":100.50,"category":"Food","description":"Lunch"}'
```

### 4. Get User Expenses
```bash
curl -X GET http://localhost:8080/expenses \
  -H "Authorization: Bearer <JWT_TOKEN>"
```

### 5. Get Analytics
```bash
curl -X GET http://localhost:8080/analytics/dashboard/1 \
  -H "Authorization: Bearer <JWT_TOKEN>"
```

## Service Ports (Direct Access)
- API Gateway: 8080
- User Service: 8085
- Expense Service: 8082
- Analytics Service: 8083
- Eureka Server: 8761

## Environment Variables

Create a `.env` file in the project root:
```bash
DB_PASSWORD=your_mysql_password
JWT_SECRET=your_jwt_secret_key
KAFKA_BOOTSTRAP_SERVERS=kafka:9092
```

## Features

- **Microservices Architecture**: Service discovery with Eureka
- **Event-Driven**: Real-time analytics with Kafka
- **Security**: JWT-based authentication with gateway-level validation
- **Scalability**: Independent service deployment
- **Monitoring**: Structured logging across services
