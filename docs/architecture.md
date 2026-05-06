# Project Architecture Diagram

Эта схема показывает путь запроса от сайта или Swagger до базы данных.

```mermaid
flowchart TB
    FRONTEND["<b>FRONTEND</b><br/>--------------------<br/>index.html<br/>styles.css<br/>app.js<br/>registration<br/>login<br/>catalog<br/>admin panel"]
    SWAGGER["<b>SWAGGER UI</b><br/>--------------------<br/>GET requests<br/>POST requests<br/>PUT requests<br/>PATCH requests<br/>DELETE requests"]

    API["<b>REST API</b><br/>--------------------<br/>/api/users<br/>/api/boots<br/>/api/shops<br/>/api/countries<br/>/api/orders"]

    CONTROLLERS["<b>CONTROLLERS</b><br/>--------------------<br/>UserController<br/>BootController<br/>ShopController<br/>CountryController<br/>OrderController"]

    SERVICES["<b>SERVICES</b><br/>--------------------<br/>UserService<br/>BootService<br/>ShopService<br/>CountryService<br/>OrderService<br/><br/>business logic"]

    REPOSITORIES["<b>REPOSITORIES</b><br/>--------------------<br/>UserRepository<br/>BootRepository<br/>ShopRepository<br/>CountryRepository<br/>OrderRepository<br/><br/>Spring Data JPA"]

    DATABASE["<b>H2 DATABASE</b><br/>--------------------<br/>users<br/>orders<br/>order_items<br/>boots<br/>shops<br/>countries"]

    FRONTEND --> API
    SWAGGER --> API
    API --> CONTROLLERS
    CONTROLLERS --> SERVICES
    SERVICES --> REPOSITORIES
    REPOSITORIES --> DATABASE
    DATABASE --> REPOSITORIES
    REPOSITORIES --> SERVICES
    SERVICES --> CONTROLLERS
    CONTROLLERS --> API
    API --> FRONTEND
    API --> SWAGGER

    classDef ui fill:#fef3c7,stroke:#d97706,stroke-width:2px,color:#111827;
    classDef api fill:#dbeafe,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef logic fill:#dcfce7,stroke:#16a34a,stroke-width:2px,color:#111827;
    classDef db fill:#f3e8ff,stroke:#7e22ce,stroke-width:2px,color:#111827;

    class FRONTEND,SWAGGER ui;
    class API,CONTROLLERS api;
    class SERVICES logic;
    class REPOSITORIES,DATABASE db;
```

## Как объяснять

1. Пользователь работает через frontend, преподаватель может тестировать через Swagger.
2. Запрос приходит в REST API.
3. Controller принимает запрос и передаёт DTO в Service.
4. Service выполняет бизнес-логику.
5. Repository сохраняет или читает данные из H2 Database.
