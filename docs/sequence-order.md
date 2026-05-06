# Order Logic Diagrams

## Create Order Sequence

```mermaid
sequenceDiagram
    actor Customer
    participant Frontend
    participant OrderController
    participant OrderService
    participant UserService
    participant BootService
    participant OrderRepository
    participant Database

    Customer->>Frontend: Select boot and click Place order
    Frontend->>Frontend: Check current signed-in user
    alt user is not signed in
        Frontend-->>Customer: Show registration/login modal
    else user is signed in
        Frontend->>OrderController: POST /api/orders
        OrderController->>OrderService: create(orderRequest)
        OrderService->>UserService: findById(userId)
        UserService->>Database: SELECT users by id
        OrderService->>BootService: findById(bootId)
        BootService->>Database: SELECT boots by id
        OrderService->>OrderRepository: check duplicate boot order by another user
        OrderRepository->>Database: SELECT orders + order_items
        alt boot already ordered by another user
            OrderService-->>OrderController: 409 Conflict
            OrderController-->>Frontend: error response
            Frontend-->>Customer: Show error message
        else boot is available
            OrderService->>BootService: reduce stock quantity
            BootService->>Database: UPDATE boots
            OrderService->>OrderRepository: save order
            OrderRepository->>Database: INSERT orders and order_items
            OrderController-->>Frontend: 201 Created
            Frontend-->>Customer: Show successful order
        end
    end
```

## Order Decision Flow

```mermaid
flowchart TD
    A[Customer wants to order boot] --> B{Signed in?}
    B -->|No| C[Open login/register modal]
    B -->|Yes| D[Send POST /api/orders]
    D --> E{User exists?}
    E -->|No| F[404 User not found]
    E -->|Yes| G{Boot exists?}
    G -->|No| H[404 Boot not found]
    G -->|Yes| I{Boot already ordered by another user?}
    I -->|Yes| J[409 Conflict]
    I -->|No| K{Enough stock?}
    K -->|No| L[409 Not enough stock]
    K -->|Yes| M[Create order]
    M --> N[Insert orders]
    N --> O[Insert order_items]
    O --> P[Reduce boot stock]
    P --> Q[Return 201 Created]
```

## Admin Visibility

```mermaid
flowchart LR
    Customer[Customer creates order] --> Orders[(orders table)]
    Orders --> FrontendList[Frontend latest orders]
    Orders --> Swagger[GET /api/orders]
    Orders --> H2[H2 Console]
    Admin[Admin account] --> FrontendList
    Admin --> Swagger
    Admin --> H2
```
