# UML Class Diagram

```mermaid
classDiagram
    class Country {
        Long id
        String name
        String code
    }

    class Shop {
        Long id
        String name
        String city
        String address
        String phone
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

    Country "1" --> "*" Shop
    Shop "1" --> "*" Boot
    User "1" --> "*" Order
    Order "1" --> "*" OrderItem
    Boot "1" --> "*" OrderItem
```
