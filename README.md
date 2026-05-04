# YOURKICKS.KZT

YOURKICKS.KZT is a Java Spring Boot final project for a sneaker store. The application provides a REST API for catalog management, users, carts, and orders.

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA
- H2 in-memory database
- Bean Validation
- Swagger UI / OpenAPI
- Maven

## Features

- CRUD for sneakers
- CRUD for brands
- CRUD for categories
- CRUD for sizes
- CRUD for users
- Product search and filtering by brand, category, price, and name
- User cart
- Add/remove/clear cart items
- Checkout cart into order
- Order status update
- H2 database console
- Swagger API documentation

## Architecture

The project follows the required layered architecture:

```text
Client / Postman / Swagger
        |
        v
REST Controller
        |
        v
Service
        |
        v
Repository
        |
        v
Database
```

Main packages:

```text
kz.yourkicks
  config       - Swagger and seed data
  controller   - REST endpoints
  dto          - request objects
  exception    - API error handling
  model        - JPA entities
  repository   - Spring Data JPA repositories
  service      - business logic
```

## How To Run

Install JDK 17 and Maven, then run:

```bash
mvn spring-boot:run
```

Application URL:

```text
http://localhost:8080
```

Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

H2 console:

```text
http://localhost:8080/h2-console
```

H2 connection:

```text
JDBC URL: jdbc:h2:mem:yourkicks
User: sa
Password:
```

## Main API Endpoints

```text
GET    /api/sneakers
GET    /api/sneakers/{id}
POST   /api/sneakers
PUT    /api/sneakers/{id}
DELETE /api/sneakers/{id}

GET    /api/brands
POST   /api/brands
PUT    /api/brands/{id}
DELETE /api/brands/{id}

GET    /api/categories
POST   /api/categories
PUT    /api/categories/{id}
DELETE /api/categories/{id}

GET    /api/sizes
POST   /api/sizes
PUT    /api/sizes/{id}
DELETE /api/sizes/{id}

GET    /api/users
POST   /api/users
PUT    /api/users/{id}
DELETE /api/users/{id}

GET    /api/users/{userId}/cart
POST   /api/users/{userId}/cart/items
DELETE /api/users/{userId}/cart/items/{itemId}
DELETE /api/users/{userId}/cart

GET    /api/orders
GET    /api/orders/{id}
GET    /api/users/{userId}/orders
POST   /api/users/{userId}/orders/checkout
PATCH  /api/orders/{id}/status
```

## Example Requests

Create sneaker:

```json
{
  "name": "Air Jordan 1 Low",
  "description": "Classic low-top sneaker",
  "price": 69990,
  "stockQuantity": 15,
  "imageUrl": "https://example.com/jordan.jpg",
  "brandId": 1,
  "categoryId": 1,
  "sizeIds": [1, 2, 3]
}
```

Add to cart:

```json
{
  "sneakerId": 1,
  "quantity": 2
}
```

Checkout:

```json
{
  "deliveryAddress": "Astana, Mangilik El 55"
}
```

Update order status:

```json
{
  "status": "PAID"
}
```

## Defense Notes

During the defense, show:

- Swagger UI with working endpoints
- H2 database tables and relationships
- CRUD operations for sneakers
- Cart flow: add item, view cart, checkout
- Order status update
- Diagrams from the `docs` folder
- GitHub repository with commits from each participant
