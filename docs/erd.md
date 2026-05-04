# Database Schema

```mermaid
erDiagram
    BRAND ||--o{ SNEAKER : has
    CATEGORY ||--o{ SNEAKER : contains
    SNEAKER }o--o{ SIZE_OPTION : available_in
    APP_USER ||--o| CART : owns
    CART ||--o{ CART_ITEM : contains
    SNEAKER ||--o{ CART_ITEM : selected_as
    APP_USER ||--o{ CUSTOMER_ORDER : places
    CUSTOMER_ORDER ||--o{ ORDER_ITEM : contains
    SNEAKER ||--o{ ORDER_ITEM : bought_as

    BRAND {
        long id PK
        string name UK
        string country
    }

    CATEGORY {
        long id PK
        string name UK
        string description
    }

    SIZE_OPTION {
        long id PK
        double value UK
    }

    SNEAKER {
        long id PK
        string name
        string description
        decimal price
        int stock_quantity
        string image_url
        long brand_id FK
        long category_id FK
    }

    APP_USER {
        long id PK
        string full_name
        string email UK
        string phone
        string role
    }

    CART {
        long id PK
        long user_id FK
    }

    CART_ITEM {
        long id PK
        long cart_id FK
        long sneaker_id FK
        int quantity
    }

    CUSTOMER_ORDER {
        long id PK
        long user_id FK
        string status
        decimal total_price
        datetime created_at
        string delivery_address
    }

    ORDER_ITEM {
        long id PK
        long order_id FK
        long sneaker_id FK
        int quantity
        decimal unit_price
    }
```
