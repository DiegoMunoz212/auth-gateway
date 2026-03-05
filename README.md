# 🔐 Auth Gateway

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.11-brightgreen?logo=springboot)
![Spring Cloud Gateway](https://img.shields.io/badge/Spring%20Cloud-Gateway-6DB33F?logo=spring)
![MongoDB](https://img.shields.io/badge/MongoDB-7-green?logo=mongodb)
![Redis](https://img.shields.io/badge/Redis-7-red?logo=redis)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker)
![License](https://img.shields.io/badge/license-MIT-green)

API Gateway centralizado con autenticación JWT, enrutamiento de microservicios y seguridad reactiva — construido como parte de un portafolio de microservicios e-commerce.

---

## 📐 Arquitectura

```
                    ┌─────────────────────────────────────────┐
                    │            Auth Gateway :8082           │
Internet ──────────▶│                                         │
                    │  ┌──────────────────────────────────┐   │
                    │  │       Spring Cloud Gateway       │   │
                    │  │                                  │   │
                    │  │  [JwtAuthFilter] ─────────────── │   │
                    │  │  [SecurityConfig]                │   │
                    │  │  [GlobalExceptionHandler]        │   │
                    │  └──────────────┬───────────────────┘   │
                    └─────────────────┼─────────────────────── ┘
                                      │ Enrutamiento
                     ┌────────────────┼─────────────────────┐
                     │                │                      │
          ┌──────────▼──────┐ ┌───────▼──────┐  ┌──────────▼──────┐
          │ Product Catalog │ │ Order Service│  │  Auth Service   │
          │    :8080        │ │    :8081     │  │    :8082/auth   │
          └─────────────────┘ └──────────────┘  └─────────────────┘
```

### Flujo de autenticación
```
1. Cliente → POST /auth/register o /auth/login
2. Gateway valida credenciales contra MongoDB
3. Gateway genera accessToken (15min) + refreshToken (7 días)
4. Cliente incluye accessToken en cada petición: Authorization: Bearer <token>
5. JwtAuthFilter valida el token antes de enrutar
6. Si válido → enruta al microservicio correspondiente
7. Si inválido → devuelve 401 Unauthorized
```

### Patrones utilizados
- **API Gateway Pattern** — punto de entrada único para todos los microservicios
- **JWT Stateless Auth** — sin estado en servidor, escalable horizontalmente
- **Reactive Programming** — WebFlux para alto rendimiento con menos recursos
- **Global Exception Handling** — manejo centralizado de errores reactivo

---

## 🧰 Tecnologías

| Tecnología | Versión | Uso |
|------------|---------|-----|
| Java | 21 | Lenguaje principal |
| Spring Boot | 3.5.11 | Framework base |
| Spring Cloud Gateway | 4.x | Enrutamiento y filtros |
| Spring Security | 6.x | Framework de seguridad |
| Spring WebFlux | 6.x | Programación reactiva |
| JWT (jjwt) | 0.12.6 | Generación y validación de tokens |
| MongoDB | 7 | Almacenamiento de usuarios |
| Redis | 7 | Rate limiting y blacklist |
| Docker Compose | v2 | Entorno local |
| Lombok | 1.18 | Reducir código repetitivo |

---

## 📋 Endpoints

### Autenticación (públicos)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `POST` | `/auth/register` | Registrar nuevo usuario |
| `POST` | `/auth/login` | Iniciar sesión |
| `GET` | `/auth/validate?token=` | Validar token JWT |
| `GET` | `/actuator/health` | Estado de la aplicación |

### Rutas protegidas (requieren JWT)

| Método | Endpoint | Redirige a |
|--------|----------|------------|
| `ANY` | `/api/v1/products/**` | Product Catalog API :8080 |
| `ANY` | `/api/v1/orders/**` | Order Service :8081 |

---

## 📨 Ejemplos de uso

### Registrar usuario
```http
POST /auth/register
Content-Type: application/json

{
  "username": "diego",
  "email": "diego@portfolio.com",
  "password": "Test1234!"
}
```

**Respuesta exitosa `201 Created`:**
```json
{
  "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
  "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
  "tokenType": "Bearer",
  "username": "diego",
  "roles": ["ROLE_USER"]
}
```

### Iniciar sesión
```http
POST /auth/login
Content-Type: application/json

{
  "username": "diego",
  "password": "Test1234!"
}
```

### Acceder a recurso protegido
```http
GET /api/v1/products
Authorization: Bearer eyJhbGciOiJIUzUxMiJ9...
```

### Sin token `401 Unauthorized`
```http
GET /api/v1/products
```
```json
{
  "status": 401,
  "error": "Unauthorized",
  "message": "Missing or invalid Authorization header"
}
```

### Credenciales incorrectas `401 Unauthorized`
```http
POST /auth/login
{
  "username": "diego",
  "password": "wrongpassword"
}
```
```json
{
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid password"
}
```

---

## ⚡ Instalación

### Prerrequisitos
- Java 21
- Maven
- Docker Desktop
- [Product Catalog API](https://github.com/DiegoMunoz212/product-catalog-api) corriendo en puerto 8080
- [Order Service](https://github.com/DiegoMunoz212/order-service) corriendo en puerto 8081

### Paso 1 — Clona el repositorio
```bash
git clone https://github.com/DiegoMunoz212/auth-gateway.git
cd auth-gateway
```

### Paso 2 — Levanta MongoDB y Redis con Docker
```bash
docker compose up -d
```

Verifica que estén corriendo:
```bash
docker compose ps
```

Debes ver:
```
NAME              STATUS
gateway-mongodb   Up  (puerto 27018)
gateway-redis     Up  (puerto 6380)
```

### Paso 3 — Corre la aplicación
```bash
./mvnw spring-boot:run
```

### Paso 4 — Verifica que funciona
```bash
curl http://localhost:8082/actuator/health
```

Respuesta esperada:
```json
{ "status": "UP" }
```

---

## 🐳 Correr con Docker Compose

```bash
# Levantar todos los servicios
docker compose up -d

# Ver logs en tiempo real
docker compose logs -f

# Detener todos los servicios
docker compose down

# Detener y eliminar volúmenes (borra datos de MongoDB)
docker compose down -v
```

### Servicios incluidos

| Servicio | Puerto | Descripción |
|----------|--------|-------------|
| `mongodb` | `27018` | Base de datos de usuarios |
| `redis` | `6380` | Cache y rate limiting |

---

## 🗂️ Estructura del proyecto

```
auth-gateway/
├── src/
│   ├── main/
│   │   ├── java/com/portfolio/gateway/
│   │   │   ├── controller/
│   │   │   │   └── AuthController.java          # Endpoints de autenticación
│   │   │   ├── service/
│   │   │   │   └── AuthService.java             # Lógica de autenticación
│   │   │   ├── repository/
│   │   │   │   └── UserRepository.java          # Acceso reactivo a MongoDB
│   │   │   ├── model/
│   │   │   │   ├── User.java                    # Documento de usuario
│   │   │   │   └── Role.java                    # Enum de roles
│   │   │   ├── dto/
│   │   │   │   ├── RegisterRequest.java         # Datos de registro
│   │   │   │   ├── LoginRequest.java            # Datos de login
│   │   │   │   └── AuthResponse.java            # Respuesta con tokens
│   │   │   ├── security/
│   │   │   │   ├── JwtService.java              # Generación y validación JWT
│   │   │   │   └── JwtAuthFilter.java           # Filtro de autenticación
│   │   │   ├── exception/
│   │   │   │   └── GlobalExceptionHandler.java  # Manejo de errores reactivo
│   │   │   ├── config/
│   │   │   │   └── SecurityConfig.java          # Configuración de seguridad
│   │   │   └── AuthGatewayApplication.java
│   │   └── resources/
│   │       └── application.yml
│   └── test/
├── docker-compose.yml
└── README.md
```

---

## 🔑 Seguridad

### JWT Token Structure
```
Header:  { "alg": "HS512" }
Payload: { "sub": "diego", "roles": ["ROLE_USER"], "iat": 1234567890, "exp": 1234568790 }
Signature: HMACSHA512(base64(header) + "." + base64(payload), secret)
```

### Roles disponibles
| Rol | Acceso |
|-----|--------|
| `ROLE_USER` | Endpoints públicos + /api/v1/** |
| `ROLE_ADMIN` | Todo + /admin/** |

### Tiempos de expiración
| Token | Duración | Uso |
|-------|----------|-----|
| Access Token | 15 minutos | Peticiones autenticadas |
| Refresh Token | 7 días | Renovar access token |

---

## 🔗 Proyectos relacionados

- [🛍️ Product Catalog API](https://github.com/DiegoMunoz212/product-catalog-api) — Microservicio de productos
- [🛒 Order Service](https://github.com/DiegoMunoz212/order-service) — Microservicio de órdenes
