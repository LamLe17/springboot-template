# Spring Boot Template - JWT Authentication Project

## 🚀 Tech Stack

| Layer         | Technology                        |
|--------------|-----------------------------------|
| Framework     | Spring Boot 3.2.x                 |
| Language      | Java 21                           |
| Security      | Spring Security + JWT (JJWT 0.12) |
| Database      | PostgreSQL                        |
| ORM           | Spring Data JPA / Hibernate       |
| Migration     | Flyway                            |
| Mapping       | MapStruct                         |
| Boilerplate   | Lombok                            |
| API Docs      | SpringDoc OpenAPI (Swagger UI)    |
| Build Tool    | Maven                             |

---

## 📁 Project Structure

```
src/main/java/com/template/springboot/
├── config/
│   ├── SecurityConfig.java         # Spring Security + JWT + CORS
│   ├── OpenApiConfig.java          # Swagger configuration
│   └── AuditConfig.java            # JPA auditing (createdBy, updatedBy)
│
├── controller/
│   ├── AuthController.java         # /api/v1/auth/**
│   ├── UserController.java         # /api/v1/users/**
│   └── ProductController.java      # /api/v1/products/**
│
├── service/
│   ├── auth/
│   │   ├── AuthService.java
│   │   └── impl/AuthServiceImpl.java
│   ├── user/
│   │   ├── UserService.java
│   │   └── impl/UserServiceImpl.java
│   └── product/
│       ├── ProductService.java
│       └── impl/ProductServiceImpl.java
│
├── repository/
│   ├── UserRepository.java
│   ├── ProductRepository.java
│   └── RefreshTokenRepository.java
│
├── entity/
│   ├── BaseEntity.java             # Abstract: createdAt, updatedAt, createdBy, updatedBy
│   ├── User.java
│   ├── Product.java
│   └── RefreshToken.java
│
├── dto/
│   ├── request/
│   │   ├── auth/  (LoginRequest, RegisterRequest, RefreshTokenRequest)
│   │   ├── user/  (CreateUserRequest, UpdateUserRequest)
│   │   └── product/ (CreateProductRequest, UpdateProductRequest)
│   └── response/
│       ├── ApiResponse.java        # Universal API wrapper
│       ├── PageResponse.java       # Paginated response
│       ├── AuthResponse.java
│       ├── UserResponse.java
│       └── ProductResponse.java
│
├── mapper/
│   ├── UserMapper.java             # MapStruct
│   └── ProductMapper.java
│
├── security/
│   ├── JwtTokenProvider.java       # JWT creation & validation
│   ├── JwtAuthenticationFilter.java # OncePerRequestFilter
│   ├── CustomUserDetailsService.java
│   └── UserPrincipal.java
│
├── exception/
│   ├── GlobalExceptionHandler.java # @RestControllerAdvice
│   ├── AppException.java
│   ├── ResourceNotFoundException.java
│   └── ErrorCode.java              # Enum with HTTP status codes
│
└── enums/
    └── Role.java                   # USER, ADMIN, MODERATOR
```

---

## ⚙️ Setup & Configuration

### 1. Prerequisites
- Java 21+
- Maven 3.9+
- PostgreSQL 15+

### 2. Database Setup
```sql
CREATE DATABASE springboot_template;
```

### 3. Configure `application.yml`
Update database credentials:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/springboot_template
    username: YOUR_DB_USER
    password: YOUR_DB_PASSWORD
```

### 4. Run Application
```bash
mvn spring-boot:run
```

---

## 🔑 JWT Configuration

```yaml
jwt:
  secret: 404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970
  access-token-expiration-ms: 900000     # 15 minutes
  refresh-token-expiration-ms: 604800000 # 7 days
```

> ⚠️ **Production**: Change the JWT secret to a strong random 256-bit key!

---

## 📡 API Endpoints

### Authentication (Public)
| Method | Endpoint                       | Description          |
|--------|--------------------------------|----------------------|
| POST   | `/api/v1/auth/register`        | Register new user    |
| POST   | `/api/v1/auth/login`           | Login, get JWT       |
| POST   | `/api/v1/auth/refresh-token`   | Refresh access token |
| POST   | `/api/v1/auth/logout`          | Revoke refresh token |

### Users (Protected)
| Method | Endpoint                         | Role       | Description           |
|--------|----------------------------------|------------|-----------------------|
| GET    | `/api/v1/users/me`               | USER+      | Get own profile       |
| PUT    | `/api/v1/users/me`               | USER+      | Update own profile    |
| GET    | `/api/v1/users/{id}`             | ADMIN/Own  | Get user by ID        |
| GET    | `/api/v1/users`                  | ADMIN      | List all users        |
| POST   | `/api/v1/users`                  | ADMIN      | Create user           |
| PUT    | `/api/v1/users/{id}`             | ADMIN      | Update user           |
| DELETE | `/api/v1/users/{id}`             | ADMIN      | Delete user           |
| PATCH  | `/api/v1/users/{id}/toggle-status` | ADMIN    | Enable/Disable user   |

### Products
| Method | Endpoint                          | Role       | Description             |
|--------|-----------------------------------|------------|-------------------------|
| GET    | `/api/v1/products`                | Public     | List products (paginated)|
| GET    | `/api/v1/products/{id}`           | Public     | Get product by ID       |
| GET    | `/api/v1/products/search?keyword` | Public     | Search products         |
| GET    | `/api/v1/products/category/{cat}` | Public     | Filter by category      |
| POST   | `/api/v1/products`                | ADMIN      | Create product          |
| PUT    | `/api/v1/products/{id}`           | ADMIN      | Update product          |
| DELETE | `/api/v1/products/{id}`           | ADMIN      | Soft delete product     |

---

## 🔒 Security Features

- ✅ **Stateless JWT** authentication (no session)
- ✅ **Access Token** (15 min) + **Refresh Token** (7 days)
- ✅ **Refresh Token Rotation** on each refresh
- ✅ **Token Revocation** stored in DB
- ✅ **BCrypt password hashing** (strength 12)
- ✅ **Role-based authorization** (USER, ADMIN, MODERATOR)
- ✅ **Method-level security** with `@PreAuthorize`
- ✅ **CORS** configured for all origins (adjust for production)

---

## 📖 API Documentation

After starting the application:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api-docs

### Quick Start with Swagger:
1. POST `/api/v1/auth/login` with admin credentials
2. Copy the `accessToken` from response
3. Click **Authorize** button → enter `Bearer {token}`
4. All protected endpoints are now accessible

### Default Admin Credentials
```
username: admin
password: Admin@123
```

---

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run with specific profile
mvn test -Dspring.profiles.active=test
```

---

## 🏗️ API Response Format

All endpoints return a consistent format:

```json
{
  "success": true,
  "code": 200,
  "message": "Success",
  "data": { ... },
  "timestamp": "2024-01-01T00:00:00"
}
```

### Error Response
```json
{
  "success": false,
  "code": 1001,
  "message": "Invalid username or password",
  "timestamp": "2024-01-01T00:00:00"
}
```

---

## 📦 Build

```bash
# Package as JAR
mvn clean package -DskipTests

# Run JAR
java -jar target/springboot-template-1.0.0.jar
```

---

## 🔧 Extending the Template

To add a new module (e.g., `Order`):

1. Create `entity/Order.java` extending `BaseEntity`
2. Create `repository/OrderRepository.java`
3. Create DTOs in `dto/request/order/` and `dto/response/`
4. Create `mapper/OrderMapper.java`
5. Create `service/order/OrderService.java` + impl
6. Create `controller/OrderController.java`
7. Add Flyway migration `V2__add_orders_table.sql`
#   s p r i n g b o o t - t e m p l a t e  
 