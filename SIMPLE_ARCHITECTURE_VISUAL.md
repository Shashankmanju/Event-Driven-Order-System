# 🎨 Simple Architecture Diagram - Visual Overview

## Your Event-Driven Order System with API Gateway

---

```
                              👤 CLIENT
                                 │
                                 │ JWT Token
                                 │
                    ┌────────────▼────────────┐
                    │   🚪 API GATEWAY       │
                    │      Port: 8098         │
                    │                         │
                    │  🔐 Security Layer:     │
                    │   ✅ JWT Authentication │
                    │   ✅ Role Authorization │
                    │   ✅ User Management    │
                    │                         │
                    │  📡 Proxy Layer:        │
                    │   → Order Service       │
                    │   → Product Service     │
                    └──────────┬──────────────┘
                               │
              ┌────────────────┴────────────────┐
              │                                 │
              ▼                                 ▼
    ┌─────────────────┐              ┌─────────────────┐
    │ ORDER SERVICE   │              │ PRODUCT SERVICE │
    │   Port: 8097    │◄──REST API──►│   Port: 8096    │
    │                 │              │                 │
    │ 📦 Orders       │              │ 📦 Products     │
    │ 📊 Database     │              │ 📊 Database     │
    │ 📤 Kafka Pub    │              │ 📥 Kafka Sub    │
    └────────┬────────┘              └────────┬────────┘
             │                                │
             │    ┌───────────────────┐       │
             └───►│  ☁️  KAFKA BROKER │◄──────┘
                  │    Port: 9092     │
                  │                   │
                  │ 📌 order-placed   │
                  └───────────────────┘


    ┌──────────────────────────────────────────────┐
    │           💾 DATABASES                        │
    ├──────────────────────────────────────────────┤
    │                                              │
    │  🗄️ order_gateway_db  → API Gateway         │
    │  🗄️ inventory         → Order Service       │
    │  🗄️ inventory         → Product Service     │
    │                                              │
    └──────────────────────────────────────────────┘
```

---

## 🔄 Request Flow (Simplified)

### 1. Login
```
Client → API Gateway → Validate Password → Generate JWT → Return Token
```

### 2. Create Order
```
Client + JWT → API Gateway → Validate JWT → Order Service → Kafka → Product Service
                    ↓
               ✅ AUTHENTICATED
```

### 3. Add Product (Admin)
```
Client + JWT → API Gateway → Check ROLE_ADMIN → Product Service → Database
                    ↓
               ✅ ADMIN ONLY
```

---

## 🔐 Security Rules

| Endpoint | Access Level | JWT Required? |
|----------|--------------|---------------|
| `POST /auth/signup` | PUBLIC | ❌ No |
| `POST /auth/login` | PUBLIC | ❌ No |
| `GET /api/products` | PUBLIC | ❌ No |
| `POST /api/products` | ADMIN ONLY | ✅ Yes (ROLE_ADMIN) |
| `POST /create` | AUTHENTICATED | ✅ Yes (Any role) |

---

## 📊 Component Summary

| Component | Port | Tech Stack | Purpose |
|-----------|------|------------|---------|
| **API Gateway** | 8098 | Spring Boot + Security + JWT | Auth + Routing |
| **Order Service** | 8097 | Spring Boot + Kafka | Order Management |
| **Product Service** | 8096 | Spring Boot + Kafka | Product Management |
| **Kafka** | 9092 | Apache Kafka | Event Streaming |
| **PostgreSQL** | 5432 | Database | Data Persistence |

---

## 🎯 Key Points

1. **Single Entry Point**: All client requests go through API Gateway (8098)
2. **JWT Authentication**: API Gateway validates tokens before forwarding
3. **Event-Driven**: Order → Kafka → Product (async communication)
4. **Role-Based**: USER can order, ADMIN can add products
5. **Microservices**: Each service has its own database and responsibility

---

## 🧪 Quick Test Flow

```bash
# Step 1: Login
curl -X POST http://localhost:8098/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"john","password":"john123"}'

# Step 2: Save token
TOKEN="eyJhbGc..."  # From login response

# Step 3: Create order
curl -X POST http://localhost:8098/create \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"orderItems":[{"skuCode":"LAPTOP-001","quantity":2}]}'
```

---

## 📁 Project Structure

```
Event-Driven-Order-System/
├── api-gateway/          (Port 8098) 🚪 Entry Point
│   ├── AuthController    → Login, Signup
│   ├── JWTRequestFilter  → Validate JWT
│   ├── SecurityConfig    → Security rules
│   └── ProxyControllers  → Forward requests
│
├── order-service/        (Port 8097) 📦 Orders
│   ├── OrderController
│   ├── OrderService
│   └── OrderProducer     → Kafka
│
└── product-service/      (Port 8096) 📦 Products
    ├── ProductController
    ├── ProductService
    └── OrderConsumer     → Kafka
```

---

**Simple visual architecture with API Gateway as the security gateway!** ✅

