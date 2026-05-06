# Order Flow Diagram

Эта диаграмма показывает, как обычный пользователь оформляет заказ и куда дальше идут данные.

```mermaid
flowchart TB
    STEP1["<b>1. USER ACCOUNT</b><br/>--------------------<br/>User opens site<br/>Registers or signs in<br/>Frontend stores current user id"]
    STEP2["<b>2. CATALOG</b><br/>--------------------<br/>Frontend loads boots<br/>GET /api/boots<br/>User selects bootId"]
    STEP3["<b>3. ORDER REQUEST</b><br/>--------------------<br/>POST /api/orders<br/>userId<br/>deliveryAddress<br/>bootId<br/>quantity"]
    STEP4["<b>4. ORDER CONTROLLER</b><br/>--------------------<br/>Receives JSON<br/>Validates OrderRequest<br/>Calls OrderService"]
    STEP5["<b>5. ORDER SERVICE CHECKS</b><br/>--------------------<br/>User exists?<br/>Boot exists?<br/>Enough stock?<br/>Boot already ordered by another user?"]
    STEP6["<b>6. DATABASE WRITE</b><br/>--------------------<br/>Insert into ORDERS<br/>Insert into ORDER_ITEMS<br/>Update BOOTS.stock_quantity"]
    STEP7["<b>7. RESULT</b><br/>--------------------<br/>201 Created<br/>Order visible on frontend<br/>Order visible in Swagger<br/>Order visible in H2"]

    ERROR1["<b>ERROR</b><br/>--------------------<br/>No login<br/>Open registration modal"]
    ERROR2["<b>ERROR</b><br/>--------------------<br/>404 not found<br/>or 409 conflict"]

    STEP1 --> STEP2
    STEP2 --> STEP3
    STEP3 --> STEP4
    STEP4 --> STEP5
    STEP5 -->|valid order| STEP6
    STEP6 --> STEP7
    STEP1 -->|not registered| ERROR1
    STEP5 -->|invalid order| ERROR2

    classDef step fill:#ffffff,stroke:#1f2937,stroke-width:2px,color:#111827;
    classDef error fill:#fee2e2,stroke:#dc2626,stroke-width:2px,color:#111827;
    class STEP1,STEP2,STEP3,STEP4,STEP5,STEP6,STEP7 step;
    class ERROR1,ERROR2 error;
```

## Tables touched during order

```mermaid
flowchart LR
    USERS["<b>USERS</b><br/>id PK<br/>full_name<br/>email<br/>role"]
    BOOTS["<b>BOOTS</b><br/>id PK<br/>price<br/>stock_quantity<br/>shop_id FK"]
    ORDERS["<b>ORDERS</b><br/>id PK<br/>user_id FK<br/>status<br/>total_price"]
    ORDER_ITEMS["<b>ORDER_ITEMS</b><br/>id PK<br/>order_id FK<br/>boot_id FK<br/>quantity<br/>unit_price"]

    USERS -- "current user id" --> ORDERS
    BOOTS -- "selected boot id" --> ORDER_ITEMS
    ORDERS -- "created order id" --> ORDER_ITEMS
    BOOTS -- "stock reduced" --> BOOTS

    classDef table fill:#eef6ff,stroke:#2563eb,stroke-width:2px,color:#111827;
    class USERS,BOOTS,ORDERS,ORDER_ITEMS table;
```

## Что сказать на защите

Заказ создаётся только после входа пользователя. Backend проверяет пользователя, кроссовки, остаток на складе и правило, что другой пользователь не может заказать уже занятый `bootId`. После успешной проверки данные записываются в `orders` и `order_items`.
