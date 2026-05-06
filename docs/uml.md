# Class And Logic Diagram

Эта диаграмма показывает классы проекта как таблицы и стрелками показывает, кто с кем связан.

```mermaid
flowchart LR
    USER["<b>User</b><br/>--------------------<br/>Long id<br/>String fullName<br/>String email<br/>String phone<br/>UserRole role"]
    ORDER["<b>Order</b><br/>--------------------<br/>Long id<br/>User user<br/>OrderStatus status<br/>BigDecimal totalPrice<br/>LocalDateTime createdAt<br/>String deliveryAddress"]
    ORDER_ITEM["<b>OrderItem</b><br/>--------------------<br/>Long id<br/>Order order<br/>Boot boot<br/>Integer quantity<br/>BigDecimal unitPrice"]
    BOOT["<b>Boot</b><br/>--------------------<br/>Long id<br/>Shop shop<br/>String name<br/>String brand<br/>BigDecimal price<br/>Double size<br/>Integer stockQuantity"]
    SHOP["<b>Shop</b><br/>--------------------<br/>Long id<br/>Country country<br/>String name<br/>String city<br/>String address<br/>String phone"]
    COUNTRY["<b>Country</b><br/>--------------------<br/>Long id<br/>String name<br/>String code"]

    USER -- "1 user -> many orders" --> ORDER
    ORDER -- "1 order -> many items" --> ORDER_ITEM
    BOOT -- "1 boot -> many items" --> ORDER_ITEM
    SHOP -- "1 shop -> many boots" --> BOOT
    COUNTRY -- "1 country -> many shops" --> SHOP

    classDef model fill:#ffffff,stroke:#111827,stroke-width:2px,color:#111827;
    class USER,ORDER,ORDER_ITEM,BOOT,SHOP,COUNTRY model;
```

## Controller Service Repository Logic

```mermaid
flowchart TB
    REQUEST["<b>HTTP REQUEST</b><br/>--------------------<br/>Frontend or Swagger<br/>JSON body<br/>URL path"]
    CONTROLLER["<b>CONTROLLER</b><br/>--------------------<br/>Receives request<br/>Reads DTO<br/>Returns JSON"]
    SERVICE["<b>SERVICE</b><br/>--------------------<br/>Business logic<br/>Validation checks<br/>Order rules<br/>Admin/catalog actions"]
    REPOSITORY["<b>REPOSITORY</b><br/>--------------------<br/>JpaRepository<br/>findById<br/>save<br/>delete<br/>custom query"]
    TABLES["<b>DATABASE TABLES</b><br/>--------------------<br/>users<br/>orders<br/>order_items<br/>boots<br/>shops<br/>countries"]

    REQUEST --> CONTROLLER
    CONTROLLER --> SERVICE
    SERVICE --> REPOSITORY
    REPOSITORY --> TABLES
    TABLES --> REPOSITORY
    REPOSITORY --> SERVICE
    SERVICE --> CONTROLLER
    CONTROLLER --> REQUEST

    classDef layer fill:#f8fafc,stroke:#334155,stroke-width:2px,color:#111827;
    class REQUEST,CONTROLLER,SERVICE,REPOSITORY,TABLES layer;
```

## Как объяснять

- `User` связан с `Order`, потому что заказ принадлежит зарегистрированному пользователю.
- `Country` связан с `Shop`, потому что магазин находится в стране.
- `OrderItem` нужен как промежуточная таблица между `Order` и `Boot`.
- Вся логика идёт по цепочке `Controller -> Service -> Repository -> Database`.
