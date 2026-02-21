## Server, Database, Network
During development, we came to realize that client-client interactions would be important feature in our
shift planning usecase. To support this, we implemented a client-server architecture with a database for persistent storage.
- Server: Ktor (as introduced in the lecture)
- Database: PostgreSQL, accessed via Exposed ORM [from this documentation](https://ktor.io/docs/server-integrate-database.html)


### PostgreSQL Database Setup
1. Download and install PostgreSQL from [the official website](https://www.postgresql.org/download/windows/) (windows10 version18), during installation:
   - a) In the Stack Builder prompt, select`PostgreSQL 18(x64) on port 5432`
   - b) Keep default components (including **PgAdmin4**)
   - c) Set a password for the `postgres` superUser (mark this)

2. Open **PgAdmin4**:
- a) Now you should see a database server called `postgreSQL 18` installed in step 1a) in the left sidebar, and under it a default database called `postgres`. <br>
![Pgadmin4_Start.png](Images/Pgadmin4_Start.png)
- b) You can register a new server (right click Servers -> register -> server). 
- c) Fill in the fields: a name (TestServer)
    - hostname (localhost), port (5432)
    - maintenance database (postgres)
    - username (postgres), password (stored in step 1b)) and connect 
      


3. With this server active, you can replace our database credentials in our `DatabaseFactory.kt` in server module with your own credentials

```bash
    fun init() {
        Database.connect(
            url = "jdbc:postgresql://100.67.246.7/postgres",
            driver = "org.postgresql.Driver",
            user = "postgres"
            password = "shiftplanner3321"
        )
```
replace "100.67.246.7/postgres" in `url`, `user` and `password` with your own in 2c)

4.`init()` is called in `Application.kt` the entry point of our server module, so you can see from the server logs to verify database connection.


## Database as remote data storage
Using PgAdmin4, you can view the data stored by the app:
- Navigate to Schemas → Tables to see our sql tables: shifts and users. 
- You can modify the tables via SQL queries (insert, update, delete), which has the same effect as calling DAO methods in the
`database` package.

![SQLTables.png](Images/SQLTables.png)

## Websocket 
In comparison to the traditional Rest APIs, websocket has the advantage of a **persistent** client-server connection, where the server can also push notification to the client. 
 I.e. it enables live-update for the clients, which is perfect for our usecase.

```mermaid
flowchart LR
    %% Node styles
    classDef ui fill:#3498db,stroke:#2980b9,stroke-width:2px,color:#fff
    classDef vm fill:#1abc9c,stroke:#16a085,stroke-width:2px,color:#fff
    classDef ws fill:#e67e22,stroke:#d35400,stroke-width:2px,color:#fff
    classDef server fill:#2ecc71,stroke:#27ae60,stroke-width:2px,color:#fff
    classDef db fill:#9b59b6,stroke:#8e44ad,stroke-width:2px,color:#fff
    classDef label fill:#fff,stroke:#aaa,stroke-width:1px,color:#000

    %% Main nodes
    UI["Compose UI"]:::ui
    VM["ViewModel"]:::vm
    WS["WebSocket Client"]:::ws

    subgraph ServerSide
        direction TB
        Ktor["Ktor WebSocket Server"]:::server
        Logic["Business Logic + DB Access"]:::server
        DB["Database (PostgreSQL)"]:::db
        Ktor --> Logic
        Logic --> DB
        DB --> Logic
    end

    %% Edge labels as intermediate nodes
    UI_VM["User Interaction"]:::label
    VM_WS["Create & send SocketMessage"]:::label
    WS_Ktor["WebSocket frame (JSON)"]:::label
    Ktor_WS["session.send() response"]:::label
    WS_VM["Emit via Flow"]:::label
    VM_UI["Update UI state"]:::label
    UI_LAUNCH["LaunchedEffect reacts"]:::label

    %% Connections
    UI --> UI_VM --> VM
    VM --> VM_WS --> WS
    WS --> WS_Ktor --> Ktor
    Ktor --> Ktor_WS --> WS
    WS --> WS_VM --> VM
    VM --> VM_UI --> UI
    UI --> UI_LAUNCH

```
