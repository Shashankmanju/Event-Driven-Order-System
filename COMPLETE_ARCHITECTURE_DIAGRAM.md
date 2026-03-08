# 🏗️ Complete Microservices Ecosystem Architecture

## Your Event-Driven Order System with API Gateway

---

```
┌─────────────────────────────────────────────────────────────────────────────────────────────────┐
│                                 MICROSERVICES ECOSYSTEM                                          │
│                              (Event-Driven Order Management System)                              │
└─────────────────────────────────────────────────────────────────────────────────────────────────┘

                                    ┌─────────────────┐
                                    │     CLIENT      │
                                    │   (Browser/App) │
                                    │                 │
                                    │  Sends:         │
                                    │  - JWT Token    │
                                    │  - HTTP Requests│
                                    └────────┬────────┘
                                             │
                                             │ Authorization: Bearer <JWT>
                                             ▼
    ┌────────────────────────────────────────────────────────────────────────────────────────┐
    │                            🚪 API GATEWAY (Port 8098)                                   │
    │                                                                                         │
    │  ┌────────────────────────────────────────────────────────────────────────────────┐   │
    │  │  SECURITY LAYER                                                                 │   │
    │  │  ├─ AuthController      → POST /auth/login, /auth/signup                       │   │
    │  │  ├─ JWTRequestFilter    → Validates JWT on EVERY request                       │   │
    │  │  ├─ SecurityConfig      → Enforces authorization rules                         │   │
    │  │  ├─ JWTUtil             → Generates & validates tokens                         │   │
    │  │  └─ UserRepository      → User database access                                 │   │
    │  └────────────────────────────────────────────────────────────────────────────────┘   │
    │                                                                                         │
    │  ┌────────────────────────────────────────────────────────────────────────────────┐   │
    │  │  PROXY LAYER (RestTemplate - Forwards to Backend Services)                     │   │
    │  │  ├─ OrderProxyController   → POST /create → forwards to Order Service          │   │
    │  │  └─ ProductProxyController → GET/POST /api/products → forwards to Product Svc  │   │
    │  └────────────────────────────────────────────────────────────────────────────────┘   │
    │                                                                                         │
    │  Database: order_gateway_db (PostgreSQL) - Stores users & JWT info                    │
    │                                                                                         │
    │  🔐 Security Rules:                                                                    │
    │    ✅ /auth/** → PUBLIC (anyone can login/signup)                                      │
    │    ✅ GET /api/products → PUBLIC (anyone can view)                                     │
    │    ✅ POST /api/products → ADMIN ONLY (only adminddd)                                  │
    │    ✅ POST /create → AUTHENTICATED (any logged-in user)                                │
    └─────────────────────────┬───────────────────────────────┬───────────────────────────────┘
                              │                               │
                              │ RestTemplate                  │ RestTemplate
                              │ (Blocking HTTP)               │ (Blocking HTTP)
                              ▼                               ▼
    ┌──────────────────────────────────────┐    ┌──────────────────────────────────────┐
    │      ORDER SERVICE (Port 8097)       │    │    PRODUCT SERVICE (Port 8096)       │
    │                                      │    │                                      │
    │  ┌────────────────────────────────┐  │    │  ┌────────────────────────────────┐  │
    │  │  REST LAYER                    │  │    │  │  REST LAYER                    │  │
    │  │  └─ OrderController            │  │    │  │  └─ ProductController          │  │
    │  │     └─ POST /create            │  │    │  │     ├─ GET /api/products       │  │
    │  └────────────────────────────────┘  │    │  │     └─ POST /api/products      │  │
    │                                      │    │  └────────────────────────────────┘  │
    │  ┌────────────────────────────────┐  │    │                                      │
    │  │  BUSINESS LAYER                │  │    │  ┌────────────────────────────────┐  │
    │  │  └─ OrderService               │  │    │  │  BUSINESS LAYER                │  │
    │  │     ├─ Create Order            │  │    │  │  └─ ProductService             │  │
    │  │     ├─ Validate Stock          │  │    │  │     ├─ Manage Products         │  │
    │  │     └─ Calculate Total         │  │    │  │     └─ Update Stock            │  │
    │  └────────────────────────────────┘  │    │  └────────────────────────────────┘  │
    │                                      │    │                                      │
    │  ┌────────────────────────────────┐  │    │  ┌────────────────────────────────┐  │
    │  │  DATA LAYER                    │  │    │  │  DATA LAYER                    │  │
    │  │  └─ OrderRepository            │  │    │  │  └─ ProductRepository          │  │
    │  │     └─ JPA/Hibernate           │  │    │  │     └─ JPA/Hibernate           │  │
    │  └────────────────────────────────┘  │    │  └────────────────────────────────┘  │
    │                                      │    │                                      │
    │  ┌────────────────────────────────┐  │    │  ┌────────────────────────────────┐  │
    │  │  KAFKA PRODUCER                │  │    │  │  KAFKA CONSUMER                │  │
    │  │  └─ OrderProducer              │  │    │  │  └─ OrderConsumer              │  │
    │  │     └─ sendOrderPlacedEvent()  │  │    │  │     └─ @KafkaListener          │  │
    │  └────────────────────────────────┘  │    │  │        handleOrderPlaced()     │  │
    │                                      │    │  └────────────────────────────────┘  │
    │  ❌ NO SECURITY                     │    │  ❌ NO SECURITY                     │
    │  (Trusts API Gateway)                │    │  (Trusts API Gateway)                │
    │                                      │    │                                      │
    │  Database: inventory (PostgreSQL)    │    │  Database: inventory (PostgreSQL)    │
    │  Tables: orders, order_items         │    │  Tables: products                    │
    └──────────────┬───────────────────────┘    └────────────┬─────────────────────────┘
                   │                                          │
                   │ Kafka Producer                           │ Kafka Consumer
                   │ (Publishes Events)                       │ (Listens to Events)
                   ▼                                          ▼
    ┌──────────────────────────────────────────────────────────────────────────────────┐
    │                          📨 KAFKA BROKER (Port 9092)                              │
    │                                                                                   │
    │  ┌─────────────────────────────────────────────────────────────────────────┐    │
    │  │  TOPICS:                                                                 │    │
    │  │                                                                          │    │
    │  │  📌 order-placed-topic                                                   │    │
    │  │     Producer: Order Service → OrderProducer.sendOrderPlacedEvent()      │    │
    │  │     Consumer: Product Service → OrderConsumer.handleOrderPlaced()       │    │
    │  │     Purpose: Notify Product Service to update stock                     │    │
    │  │                                                                          │    │
    │  │  📌 order-cancelled-topic (Future)                                       │    │
    │  │     Purpose: Handle order cancellations                                 │    │
    │  │                                                                          │    │
    │  └─────────────────────────────────────────────────────────────────────────┘    │
    │                                                                                   │
    │  Event Flow:                                                                     │
    │  1. Order Service creates order                                                  │
    │  2. OrderProducer publishes "OrderPlaced" event to Kafka                         │
    │  3. Product Service (OrderConsumer) receives event                               │
    │  4. Product Service updates stock quantities                                     │
    └──────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              📊 DATABASE LAYER                                       │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│  ┌──────────────────────────┐  ┌──────────────────────────┐  ┌──────────────────┐  │
│  │  order_gateway_db        │  │  inventory (Order)       │  │  inventory (Prod)│  │
│  │  (PostgreSQL:5432)       │  │  (PostgreSQL:5432)       │  │  (PostgreSQL)    │  │
│  │                          │  │                          │  │                  │  │
│  │  Tables:                 │  │  Tables:                 │  │  Tables:         │  │
│  │  ├─ users                │  │  ├─ orders               │  │  └─ products     │  │
│  │  │   ├─ id               │  │  │   ├─ id               │  │      ├─ id       │  │
│  │  │   ├─ username         │  │  │   ├─ order_number     │  │      ├─ sku_code│  │
│  │  │   ├─ email            │  │  │   ├─ status           │  │      ├─ name     │  │
│  │  │   ├─ password (BCrypt)│  │  │   └─ created_at       │  │      ├─ price    │  │
│  │  │   └─ roles (Set)      │  │  │                       │  │      └─ quantity │  │
│  │  │                       │  │  └─ order_items          │  │                  │  │
│  │  └─ Used by API Gateway  │  │      ├─ id               │  │  Used by Product │  │
│  │     for authentication   │  │      ├─ order_id (FK)    │  │  Service         │  │
│  └──────────────────────────┘  │      ├─ sku_code         │  └──────────────────┘  │
│                                 │      ├─ quantity         │                        │
│                                 │      └─ price            │                        │
│                                 │                          │                        │
│                                 │  Used by Order Service   │                        │
│                                 └──────────────────────────┘                        │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

---

## 🔄 Complete Request Flow

### 1️⃣ User Registration Flow
```
Client → API Gateway:8098/auth/signup
  ↓
AuthController.signup()
  ↓
Hash password with BCrypt
  ↓
Save user to order_gateway_db.users
  ↓
Return success message
```

### 2️⃣ User Login Flow
```
Client → API Gateway:8098/auth/login
  ↓
AuthController.login()
  ↓
Validate credentials (BCrypt)
  ↓
JWTUtil.generateToken() → JWT with userId, role, username
  ↓
Return JWT token to client
```

### 3️⃣ Create Order Flow (Authenticated)
```
Client → API Gateway:8098/create
Headers: Authorization: Bearer <JWT>
  ↓
JWTRequestFilter.doFilterInternal()
  ├─ Extract JWT token
  ├─ Validate signature & expiry
  ├─ Extract username & role
  └─ Set SecurityContextHolder
  ↓
SecurityConfig checks: .authenticated() ✅
  ↓
OrderProxyController.createOrder()
  ↓
RestTemplate → Order Service:8097/create
  ↓
OrderController.createOrder()
  ↓
OrderService.createOrder()
  ├─ Validate product availability (REST call to Product Service)
  ├─ Calculate total price
  └─ Save order to database
  ↓
OrderProducer.sendOrderPlacedEvent()
  ↓
Kafka Broker → order-placed-topic
  ↓
Product Service (OrderConsumer.handleOrderPlaced())
  ├─ Update product quantities
  └─ Save to database
  ↓
Response → API Gateway → Client
```

### 4️⃣ Add Product Flow (Admin Only)
```
Client → API Gateway:8098/api/products (POST)
Headers: Authorization: Bearer <JWT with ROLE_ADMIN>
  ↓
JWTRequestFilter validates JWT
  ↓
SecurityConfig checks: .hasAuthority("ROLE_ADMIN") ✅
  ↓
ProductProxyController.addProduct()
  ↓
RestTemplate → Product Service:8096/api/products
  ↓
ProductController.createProduct()
  ↓
ProductService.createProduct()
  ↓
Save to database
  ↓
Response → API Gateway → Client
```

### 5️⃣ View Products Flow (Public)
```
Client → API Gateway:8098/api/products (GET)
NO JWT TOKEN NEEDED ✅
  ↓
SecurityConfig: .permitAll() for GET /api/products
  ↓
ProductProxyController.getAllProducts()
  ↓
RestTemplate → Product Service:8096/api/products
  ↓
ProductController.getAllProducts()
  ↓
ProductService.getAllProducts()
  ↓
Return list of products
  ↓
Response → API Gateway → Client
```

---

## 🔐 Security Architecture

### Centralized Security (API Gateway Only)

```
┌─────────────────────────────────────────────────────────┐
│  SECURITY LAYER 1: API Gateway (Port 8098)              │
│  ✅ JWT Validation                                       │
│  ✅ Authentication                                       │
│  ✅ Authorization (ROLE_ADMIN, authenticated())         │
│  ✅ BCrypt password hashing                             │
└──────────────────┬──────────────────────────────────────┘
                   │
                   │ Forwards requests after validation
                   ▼
┌─────────────────────────────────────────────────────────┐
│  BACKEND SERVICES (Ports 8096, 8097)                    │
│  ❌ NO JWT Validation                                   │
│  ❌ NO Spring Security                                  │
│  ✅ TRUST API Gateway completely                        │
└─────────────────────────────────────────────────────────┘
```

**Note:** Backend services are NOT exposed to public internet. They only accept traffic from API Gateway (internal network).

---

## 📋 Port Mapping

| Service | Port | Database | Purpose |
|---------|------|----------|---------|
| API Gateway | 8098 | order_gateway_db:5432 | Authentication, JWT, Routing |
| Order Service | 8097 | inventory:5432 | Order management |
| Product Service | 8096 | inventory:5432 | Product & stock management |
| Kafka Broker | 9092 | - | Event streaming |
| PostgreSQL | 5432 | - | Data persistence |

---

## 🔧 Technology Stack

### API Gateway
- Spring Boot 3.2.0
- Spring Security (JWT authentication)
- JJWT (JWT library)
- RestTemplate (HTTP client)
- PostgreSQL + JPA

### Order Service
- Spring Boot
- Spring Kafka (Producer)
- RestTemplate (calls Product Service)
- PostgreSQL + JPA

### Product Service
- Spring Boot
- Spring Kafka (Consumer)
- PostgreSQL + JPA

### Message Broker
- Apache Kafka 3.x

### Database
- PostgreSQL 14+

---

## 🎯 Key Features

### 1. Centralized Authentication
- All authentication happens at API Gateway
- JWT tokens issued on successful login
- Tokens contain userId, username, role, expiry

### 2. Role-Based Authorization
- **ROLE_USER**: Can create orders, view products
- **ROLE_ADMIN**: Can create orders, view products, ADD products

### 3. Event-Driven Architecture
- Order Service publishes events to Kafka
- Product Service consumes events to update stock
- Loose coupling between services

### 4. Microservices Pattern
- Each service has its own database
- Services communicate via REST + Kafka
- API Gateway as single entry point

### 5. Stateless Security
- No session storage
- JWT tokens contain all user info
- Scales horizontally

---

## 📚 API Endpoints

### Public Endpoints (No JWT Required)
```
POST /auth/signup           - Register new user
POST /auth/login            - Login & get JWT token
GET  /api/products          - View all products
```

### Authenticated Endpoints (JWT Required)
```
POST /create                - Create order (USER or ADMIN)
```

### Admin-Only Endpoints (JWT + ROLE_ADMIN Required)
```
POST /api/products          - Add new product (ADMIN only)
```

---

## 🧪 Testing Commands

```bash
# 1. Register user
curl -X POST http://localhost:8098/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"username":"john","email":"john@example.com","password":"john123"}'

# 2. Login
curl -X POST http://localhost:8098/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"john","password":"john123"}'
# Response: {"token":"eyJhbGc..."}

# 3. View products (public)
curl -X GET http://localhost:8098/api/products

# 4. Create order (authenticated)
curl -X POST http://localhost:8098/create \
  -H "Authorization: Bearer eyJhbGc..." \
  -H "Content-Type: application/json" \
  -d '{"orderItems":[{"skuCode":"LAPTOP-001","quantity":2}]}'

# 5. Add product (admin only)
curl -X POST http://localhost:8098/api/products \
  -H "Authorization: Bearer <ADMIN_JWT>" \
  -H "Content-Type: application/json" \
  -d '{"skuCode":"LAPTOP-002","name":"MacBook Air","price":1500,"quantity":10}'
```

---

## 🎓 Design Patterns Used

1. **API Gateway Pattern** - Single entry point for all clients
2. **Authentication Gateway** - Centralized JWT authentication
3. **Proxy Pattern** - Gateway forwards requests to backend services
4. **Event-Driven Architecture** - Kafka for async communication
5. **Database per Service** - Each microservice owns its data
6. **CQRS (Basic)** - Separate read/write operations

---

**Complete microservices ecosystem with API Gateway, JWT authentication, and event-driven architecture!** ✅

