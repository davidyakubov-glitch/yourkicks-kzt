# Database Schema

```mermaid
erDiagram
    COUNTRIES ||--o{ SHOPS : has
    SHOPS ||--o{ BOOTS : sells
    USERS ||--o{ ORDERS : places
    ORDERS ||--o{ ORDER_ITEMS : contains
    BOOTS ||--o{ ORDER_ITEMS : included_in

    COUNTRIES {
        long id PK
        string name UK
        string code UK
    }

    SHOPS {
        long id PK
        string name
        string city
        string address
        string phone
        long country_id FK
    }

    BOOTS {
        long id PK
        string name
        string brand
        string description
        decimal price
        double size
        int stock_quantity
        string image_url
        long shop_id FK
    }

    USERS {
        long id PK
        string full_name
        string email UK
        string phone
        string role
    }

    ORDERS {
        long id PK
        long user_id FK
        string status
        decimal total_price
        datetime created_at
        string delivery_address
    }

    ORDER_ITEMS {
        long id PK
        long order_id FK
        long boot_id FK
        int quantity
        decimal unit_price
    }
```
