# Checkout Sequence

```mermaid
sequenceDiagram
    actor Customer
    participant CartController
    participant OrderService
    participant CartService
    participant SneakerService
    participant OrderRepository
    participant Database

    Customer->>CartController: POST /api/users/{id}/orders/checkout
    CartController->>OrderService: checkout(userId, address)
    OrderService->>CartService: getOrCreateCart(userId)
    CartService->>Database: load cart and items
    OrderService->>SneakerService: check and reduce stock
    SneakerService->>Database: save updated sneakers
    OrderService->>OrderRepository: save order with items
    OrderRepository->>Database: insert order and order_items
    OrderService->>CartService: clear(userId)
    CartController-->>Customer: 201 Created with order
```
