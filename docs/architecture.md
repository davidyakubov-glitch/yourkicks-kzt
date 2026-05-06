# Architecture Diagram

## Layered Architecture

```mermaid
flowchart TB
    User[Customer / Admin] --> Frontend[Russian Frontend<br/>HTML + CSS + JavaScript]
    Teacher[Teacher / Tester] --> Swagger[Swagger UI]
    Frontend --> Api[REST API]
    Swagger --> Api

    subgraph SpringBoot[Spring Boot Application]
        Api --> UserController[UserController<br/>/api/users]
        Api --> BootController[BootController<br/>/api/boots]
        Api --> ShopController[ShopController<br/>/api/shops]
        Api --> CountryController[CountryController<br/>/api/countries]
        Api --> OrderController[OrderController<br/>/api/orders]

        UserController --> UserService[UserService]
        BootController --> BootService[BootService]
        ShopController --> ShopService[ShopService]
        CountryController --> CountryService[CountryService]
        OrderController --> OrderService[OrderService]

        UserService --> UserRepository[UserRepository]
        BootService --> BootRepository[BootRepository]
        ShopService --> ShopRepository[ShopRepository]
        CountryService --> CountryRepository[CountryRepository]
        OrderService --> OrderRepository[OrderRepository]
        OrderService --> UserService
        OrderService --> BootService
    end

    UserRepository --> DB[(H2 Database)]
    BootRepository --> DB
    ShopRepository --> DB
    CountryRepository --> DB
    OrderRepository --> DB
```

## Request Logic

```mermaid
flowchart LR
    A[HTTP Request] --> B[Controller]
    B --> C[Validate DTO]
    C --> D[Service]
    D --> E{Business rule}
    E -->|valid| F[Repository]
    E -->|invalid| G[API Error<br/>400 / 404 / 409]
    F --> H[(Database)]
    H --> I[JSON Response]
```

## Explanation

The project uses the required `Controller -> Service -> Repository -> Database` structure.

- `Controller` receives requests from the frontend or Swagger.
- `Service` contains business logic: registration flow, admin checks in UI, order creation, stock update, and duplicate boot order rule.
- `Repository` works with database tables through Spring Data JPA.
- `H2 Database` stores users, orders, boots, shops, countries, and order items.
