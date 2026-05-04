# Architecture Diagram

```mermaid
flowchart TD
    Client[Client / Swagger / Postman] --> Controller[REST Controllers]
    Controller --> Service[Service Layer]
    Service --> Repository[Spring Data JPA Repositories]
    Repository --> Database[(H2 Database)]

    subgraph Controllers
        SneakerController
        BrandController
        CategoryController
        SizeController
        UserController
        CartController
        OrderController
    end

    subgraph Services
        SneakerService
        BrandService
        CategoryService
        SizeOptionService
        UserService
        CartService
        OrderService
    end
```

## Explanation

The client sends HTTP requests to REST controllers. Controllers validate input and call services. Services contain business logic, for example checking stock quantity before checkout. Repositories communicate with the database using Spring Data JPA.
