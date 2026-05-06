# UML Class Diagram

## Domain Model

```mermaid
classDiagram
    class User {
        Long id
        String fullName
        String email
        String phone
        UserRole role
    }

    class Order {
        Long id
        OrderStatus status
        BigDecimal totalPrice
        LocalDateTime createdAt
        String deliveryAddress
    }

    class OrderItem {
        Long id
        Integer quantity
        BigDecimal unitPrice
    }

    class Boot {
        Long id
        String name
        String brand
        String description
        BigDecimal price
        Double size
        Integer stockQuantity
        String imageUrl
    }

    class Shop {
        Long id
        String name
        String city
        String address
        String phone
    }

    class Country {
        Long id
        String name
        String code
    }

    class UserRole {
        <<enumeration>>
        CUSTOMER
        ADMIN
    }

    class OrderStatus {
        <<enumeration>>
        NEW
        PAID
        SHIPPED
        COMPLETED
        CANCELLED
    }

    User "1" --> "0..*" Order : places
    Order "1" --> "1..*" OrderItem : contains
    Boot "1" --> "0..*" OrderItem : selected in
    Shop "1" --> "0..*" Boot : sells
    Country "1" --> "0..*" Shop : has
    User --> UserRole
    Order --> OrderStatus
```

## Service Logic

```mermaid
classDiagram
    class UserController {
        getUsers()
        createUser()
        updateUser()
        deleteUser()
    }

    class OrderController {
        getOrders()
        createOrder()
        updateOrderStatus()
    }

    class OrderService {
        create(OrderRequest)
        updateStatus(id, request)
        check stock
        check duplicate boot order
    }

    class UserService {
        create(UserRequest)
        findById(id)
    }

    class BootService {
        create(BootRequest)
        findById(id)
        save(Boot)
    }

    class OrderRepository {
        findByUserId(userId)
        existsActiveOrderForBootByAnotherUser(bootId, userId)
        save(Order)
    }

    OrderController --> OrderService
    OrderService --> UserService
    OrderService --> BootService
    OrderService --> OrderRepository
    UserController --> UserService
```

## What To Explain

- `User` and `Order` are connected because every order belongs to one registered user.
- `Country` and `Shop` are connected because every shop belongs to one country.
- `OrderItem` connects `Order` and `Boot`, because an order can contain multiple boots and each item has quantity and unit price.
- `OrderService` contains the main business rules for creating an order.
- REST routes are shown in Swagger: `/api/users`, `/api/orders`, `/api/boots`, `/api/shops`, and `/api/countries`.
