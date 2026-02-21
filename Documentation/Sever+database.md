## Server, database,network
As we develop we came to realize that client-client interactions would be important feature in our
shift planning usecase. The first solution that came to our mind is to implement a server-client architecure, while using a database to ensure data persistency across users.The choice of server is Ktor as introduced in the lecture
, and the choice of Exposed+PostgreSQL comes from [this ktor documentation](https://ktor.io/docs/server-integrate-database.html)


### How to run the postgreSQL database server
1. Install PostgreSQL from [their website](https://www.postgresql.org/download/windows/) (windows10 version18), and run the installer:
   a) In the Stack Builder prompt, we selected `PostgreSQL 18(x64) on port 5432`
   b) select other components (keep default, including **PgAdmin4**)
   c) set a password for the `postgres` superUser (mark this)

2. Open **PgAdmin4**:
- a) Now you should see a database Server called `postgreSQL 18` installed in step 1a) in the left sidebar, and under it a default database called `postgres`. ![Pgadmin4_Start.png](Images/Pgadmin4_Start.png)
- b) You can register a new Server (right click Servers -> register -> server) 
- c) Fill out a name (TestServer)
    - hostname (localhost), port (5432)
    - maintenance database (postgres)
    - Username (postgres), password (stored in step 1b)) and connect

3. With this server active, you can replace this block in our `DatabaseFactory.kt` in server module with your own credentials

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
Additionally we want to show that on pgAdmin4 we can view the data stored in our app. Under Schemas-tables from our database we can view the two tables we created: shifts and users. 
With SQL queries we can insert/alter/delete from these tables, ![SQLTables.png](Images/SQLTables.png)
which is the same effect as calling our Dao methods from `database` package of `Server` module


## Websocket 
In comparison to the traditional Rest API, websocket has the advantage of a **persistent** client-server connection, where the server can also push notification to the client. 
 I.e. it enables live-update for the clients, which is perfect for our usecase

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
    UI_LAUNCH["LaunchedEffect reacts\n(Toast / Navigation / UI update)"]:::label

    %% Connections
    UI --> UI_VM --> VM
    VM --> VM_WS --> WS
    WS --> WS_Ktor --> Ktor
    Ktor --> Ktor_WS --> WS
    WS --> WS_VM --> VM
    VM --> VM_UI --> UI
    UI --> UI_LAUNCH

    %% Optional: multi-client broadcast (illustrative)
    subgraph Broadcast
        direction TB
        Clients["Other Clients\n(optional broadcast)"]:::ws
        Ktor --> Clients
    end
```