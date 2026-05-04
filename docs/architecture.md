# Architecture Diagram

```mermaid
flowchart TD
    Client[Client / Swagger / Postman] --> Controller[REST Controllers]
    Controller --> Service[Service Layer]
    Service --> Repository[Spring Data JPA Repositories]
    Repository --> Database[(H2 Database)]

    subgraph Controllers
        BootController
        ShopController
        CountryController
        UserController
        OrderController
    end

    subgraph Services
        BootService
        ShopService
        CountryService
        UserService
        OrderService
    end

    subgraph Repositories
        BootRepository
        ShopRepository
        CountryRepository
        UserRepository
        OrderRepository
    end
```

The client sends HTTP requests to controllers. Controllers validate request DTOs and call services. Services contain business logic, for example checking boot stock before creating an order. Repositories use Spring Data JPA to work with database tables.
