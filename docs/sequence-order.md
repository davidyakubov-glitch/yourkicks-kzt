# Create Order Sequence

```mermaid
sequenceDiagram
    actor Customer
    participant OrderController
    participant OrderService
    participant UserService
    participant BootService
    participant OrderRepository
    participant Database

    Customer->>OrderController: POST /api/orders
    OrderController->>OrderService: create(orderRequest)
    OrderService->>UserService: findById(userId)
    UserService->>Database: select from users
    OrderService->>BootService: findById(bootId)
    BootService->>Database: select from boots
    OrderService->>BootService: reduce stock
    BootService->>Database: update boots
    OrderService->>OrderRepository: save order
    OrderRepository->>Database: insert orders and order_items
    OrderController-->>Customer: 201 Created
```
