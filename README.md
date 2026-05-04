# YOURKICKS.KZT

YOURKICKS.KZT is a Java Spring Boot final project for a sneaker and boot shop. The project is built around the required entities: `Boot`, `Shop`, `Country`, `User`, and `Order`.

## Required Entities

- `Boot` - product in the store.
- `Shop` - physical or online shop branch.
- `Country` - country where shops are located.
- `User` - customer or admin.
- `Order` - order created by a user.
- `OrderItem` - boots inside an order with quantity and fixed unit price.

## Required Relationships

```text
User 1 -> many Orders
Country 1 -> many Shops
Order 1 -> many OrderItems
Boot 1 -> many OrderItems
Shop 1 -> many Boots
```

The most important required links are implemented directly in the database:

- `orders.user_id` references `users.id`
- `shops.country_id` references `countries.id`
- A boot cannot be ordered by another user if the same `bootId` already exists in another non-cancelled order.

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA
- H2 database
- Swagger UI / OpenAPI
- Maven

## Architecture

```text
Controller -> Service -> Repository -> Database
```

Packages:

```text
kz.yourkicks
  config
  controller
  dto
  exception
  model
  repository
  service
```

## Run

Install JDK 17 and Maven, then run:

```bash
mvn spring-boot:run
```

Swagger:

```text
http://localhost:8080/swagger-ui.html
```

Frontend:

```text
http://localhost:8080/
```

The frontend includes:

- account modal with sign in and customer registration through `POST /api/users`;
- order creation through `POST /api/orders`;
- order creation only for the currently signed-in user;
- an admin-only section for the seeded `YOURKICKS Admin`;
- visible admin privileges after signing in as admin;
- catalog management for countries, shops, and boots.

H2 console:

```text
http://localhost:8080/h2-console
```

H2 settings:

```text
JDBC URL: jdbc:h2:mem:yourkicks
User: sa
Password:
```

## API Endpoints

```text
GET    /api/boots
GET    /api/boots/{id}
POST   /api/boots
PUT    /api/boots/{id}
DELETE /api/boots/{id}

GET    /api/shops
GET    /api/shops?countryId=1
GET    /api/shops/{id}
POST   /api/shops
PUT    /api/shops/{id}
DELETE /api/shops/{id}

GET    /api/countries
GET    /api/countries/{id}
POST   /api/countries
PUT    /api/countries/{id}
DELETE /api/countries/{id}

GET    /api/users
GET    /api/users/{id}
POST   /api/users
PUT    /api/users/{id}
DELETE /api/users/{id}

GET    /api/orders
GET    /api/orders?userId=1
GET    /api/orders/{id}
POST   /api/orders
PATCH  /api/orders/{id}/status
DELETE /api/orders/{id}
```

## Example Requests

Create country:

```json
{
  "name": "Kazakhstan",
  "code": "KZ"
}
```

Create shop:

```json
{
  "name": "YOURKICKS Astana",
  "city": "Astana",
  "address": "Mangilik El 55",
  "phone": "+77000000010",
  "countryId": 1
}
```

Create boot:

```json
{
  "name": "Air Max Pulse",
  "brand": "Nike",
  "description": "City sneaker with soft cushioning",
  "price": 64990,
  "size": 42,
  "stockQuantity": 18,
  "imageUrl": "https://example.com/air-max.jpg",
  "shopId": 1
}
```

Create order:

```json
{
  "userId": 2,
  "deliveryAddress": "Astana, Mangilik El 55",
  "items": [
    {
      "bootId": 1,
      "quantity": 1
    }
  ]
}
```

Update order status:

```json
{
  "status": "PAID"
}
```

## Defense Checklist

- Show UML diagram from `docs/uml.md`.
- Show database schema from `docs/erd.md`.
- Explain `Controller -> Service -> Repository`.
- Show `users` table connected with `orders`.
- Show `countries` table connected with `shops`.
- Demonstrate CRUD for `Boot`, `Shop`, `Country`, `User`.
- Demonstrate creating an `Order` for a `User`.
- Show the simple frontend at `http://localhost:8080/`.
- Show GitHub repository and participant commits.
