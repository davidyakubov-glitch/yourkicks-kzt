# Database Schema

## Main ERD

```mermaid
erDiagram
    USERS ||--o{ ORDERS : "places"
    ORDERS ||--o{ ORDER_ITEMS : "contains"
    BOOTS ||--o{ ORDER_ITEMS : "ordered in"
    SHOPS ||--o{ BOOTS : "sells"
    COUNTRIES ||--o{ SHOPS : "has"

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

    BOOTS {
        long id PK
        long shop_id FK
        string name
        string brand
        string description
        decimal price
        double size
        int stock_quantity
        string image_url
    }

    SHOPS {
        long id PK
        long country_id FK
        string name
        string city
        string address
        string phone
    }

    COUNTRIES {
        long id PK
        string name UK
        string code UK
    }
```

## Important Foreign Keys

```mermaid
flowchart TB
    USERS_ID[users.id] --> ORDERS_USER_ID[orders.user_id]
    ORDERS_ID[orders.id] --> ORDER_ITEMS_ORDER_ID[order_items.order_id]
    BOOTS_ID[boots.id] --> ORDER_ITEMS_BOOT_ID[order_items.boot_id]
    SHOPS_ID[shops.id] --> BOOTS_SHOP_ID[boots.shop_id]
    COUNTRIES_ID[countries.id] --> SHOPS_COUNTRY_ID[shops.country_id]
```

## What To Explain

- `orders.user_id` proves the required `users -> orders` relationship.
- `shops.country_id` proves the required `countries -> shops` relationship.
- `order_items` is needed because one order can contain one or many boots and each item stores `quantity` and `unit_price`.
