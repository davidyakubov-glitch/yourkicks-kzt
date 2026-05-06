# Database Table Diagram

Эта диаграмма показывает таблицы как блоки с полями. Стрелки показывают, какой внешний ключ ссылается на какую таблицу.

```mermaid
flowchart LR
    USERS["<b>USERS</b><br/>--------------------<br/>id PK<br/>full_name<br/>email UNIQUE<br/>phone<br/>role"]
    ORDERS["<b>ORDERS</b><br/>--------------------<br/>id PK<br/>user_id FK<br/>status<br/>total_price<br/>created_at<br/>delivery_address"]
    ORDER_ITEMS["<b>ORDER_ITEMS</b><br/>--------------------<br/>id PK<br/>order_id FK<br/>boot_id FK<br/>quantity<br/>unit_price"]
    BOOTS["<b>BOOTS</b><br/>--------------------<br/>id PK<br/>shop_id FK<br/>name<br/>brand<br/>description<br/>price<br/>size<br/>stock_quantity<br/>image_url"]
    SHOPS["<b>SHOPS</b><br/>--------------------<br/>id PK<br/>country_id FK<br/>name<br/>city<br/>address<br/>phone"]
    COUNTRIES["<b>COUNTRIES</b><br/>--------------------<br/>id PK<br/>name UNIQUE<br/>code UNIQUE"]

    USERS -- "users.id = orders.user_id" --> ORDERS
    ORDERS -- "orders.id = order_items.order_id" --> ORDER_ITEMS
    BOOTS -- "boots.id = order_items.boot_id" --> ORDER_ITEMS
    SHOPS -- "shops.id = boots.shop_id" --> BOOTS
    COUNTRIES -- "countries.id = shops.country_id" --> SHOPS

    classDef table fill:#ffffff,stroke:#1f2937,stroke-width:2px,color:#111827;
    classDef important fill:#eef6ff,stroke:#2563eb,stroke-width:2px,color:#111827;
    class USERS,ORDERS,ORDER_ITEMS,BOOTS,SHOPS,COUNTRIES table;
    class USERS,ORDERS,SHOPS,COUNTRIES important;
```

## Как объяснять на защите

- `USERS -> ORDERS`: один пользователь может иметь много заказов.
- `COUNTRIES -> SHOPS`: одна страна может иметь много магазинов.
- `SHOPS -> BOOTS`: один магазин может продавать много кроссовок.
- `ORDERS -> ORDER_ITEMS <- BOOTS`: заказ связан с кроссовками через промежуточную таблицу `order_items`.
