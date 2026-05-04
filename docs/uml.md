# UML Class Diagram

```mermaid
classDiagram
    class Brand {
        Long id
        String name
        String country
    }

    class Category {
        Long id
        String name
        String description
    }

    class SizeOption {
        Long id
        Double value
    }

    class Sneaker {
        Long id
        String name
        String description
        BigDecimal price
        Integer stockQuantity
        String imageUrl
    }

    class AppUser {
        Long id
        String fullName
        String email
        String phone
        UserRole role
    }

    class Cart {
        Long id
    }

    class CartItem {
        Long id
        Integer quantity
    }

    class CustomerOrder {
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

    Brand "1" --> "*" Sneaker
    Category "1" --> "*" Sneaker
    Sneaker "*" --> "*" SizeOption
    AppUser "1" --> "1" Cart
    Cart "1" --> "*" CartItem
    CartItem "*" --> "1" Sneaker
    AppUser "1" --> "*" CustomerOrder
    CustomerOrder "1" --> "*" OrderItem
    OrderItem "*" --> "1" Sneaker
```
