# ShiftPlanning App

## Overview

In this project we implemented an **Android application**  in Kotlin that allows users to collaboratively organize their shift planning with colleagues over the network. Users can view and manage planned shifts in real-time.

We also used **PostgreSQL** as our remote database to store login credentials and the shift planning data, ensuring persistency and multi-user synchronization.

---
## How to Run
1. Start the remote PostgreSQL database server
2. Start the ktor server with `./gradlew :Server:run`
3. Run the app in Android Studio with emulator or in a real physical android device by installing the built apk file on it.

Some notes:

1. It is possible to connect multiple clients to the server by running the app (step3) 
on multiple devices.
- For this you need to know the ip of the machine running the ktor-server.
- Overwrite `const val CURRENT_HOST =` with your own ip address in **NetworkConfig.kt** under `network` package from `app` module
- First start the server then the client (from any device over the same network), with the server logs and app's logcat you can verify whether the connection is successful

2. To test our app on localhost:
- Overwrite `const val CURRENT_HOST =` with `EMULATOR_HOST` in **NetworkConfig.kt** under `network` package from `app` module
- Start the server, then an emulator on the same device. Other devices cannot be connected.

3. It is also possible to configure your own database server


## Our MVP (Minimum Viable Product)
Currently we don't have a host machine that can continuously run the database-server non-stop, and in case the db-server is not active, our app's authentification will fail (hang),
because the server checks the authentification credentials stored in our db which is not available. 

For our project to be tested without depending on an active database server, we have an off-line version of
the app as our MVP in branch `mvp-wo-db`, check also [this readme](https://github.com/TCSTP/project-shiftplanningapp/tree/mvp-wo-db). It showcases the core features we want
to do, in a slightly different implementation logic.

## Project Architecture
 On a high level our project works like this: 
 ```mermaid
 flowchart LR
    %% Define the styles
    classDef app fill:#3498db,stroke:#2980b9,stroke-width:2px,color:#fff
    classDef server fill:#2ecc71,stroke:#27ae60,stroke-width:2px,color:#fff
    classDef orm fill:#9b59b6,stroke:#8e44ad,stroke-width:2px,color:#fff
    classDef db fill:#f39c12,stroke:#d35400,stroke-width:2px,color:#fff

    %% Nodes
    App["Android App (Jetpack Compose)"]:::app
    
    subgraph Ktor Backend
        direction TB
        Ktor["Ktor Server (Netty Engine)"]:::server
        Exposed["Exposed ORM (Kotlin DSL)"]:::orm
        
        Ktor <-->|"Internal Data"| Exposed
    end
    
    Postgres[("PostgreSQL (Persistent Database)")]:::db

    %% Connections
    App <-->|"WebSocket (Real-time JSON)"| Ktor
    Exposed <-->|"JDBC (SQL Queries / Results)"| Postgres
 ```
and it could be split into two modules:
### App module (app/src/main/java/com/example/shiftplanningapp/)
This is our android application, as described in our [MVP branch](https://github.com/TCSTP/project-shiftplanningapp/tree/mvp-wo-db/README.md)  
- `ui.screens`: Contains the full-page Jetpack Compose screens.
  - `AdminDashboardScreen.kt`: For admins to view and approve/reject pending shift requests.
  - `CalendarScreen.kt`: The main shift planning view to select days and apply for shifts.
  - `HomeScreen.kt`: A welcome screen acting as the primary landing page after login.
  - `LoginScreen.kt`: The entry point for existing users to authenticate.
  - `PasswordResetScreen.kt`: Allows users to update their passwords.
  - `ProfileScreen.kt`: Displays logged-in user information, provides password change option as well as a logout option.
  - `RegisterScreen.kt`: Allows new users to create accounts and select their role.
  - `ShiftOverviewScreen.kt`: A broad calendar view showing shifts for the month.

- `ui.components`: Reusable UI widgets shared across multiple screens.
    - `appLogo.kt`: A decorative stacked icon logo.
    - `AppTextField.kt`: A customized text input field with optional password masking.
    - `BottomIconRow.kt`: The primary bottom navigation bar.
    - `CalendarGrid.kt` & `MonthSelector.kt`: Components to render the monthly calendar and toggle between months.
    - `LoadingOverlay.kt`: A screen-blocking loader for network requests.
    - `LoginCard.kt`: The interactive card containing the login form.
    - `TopBar.kt`: The top app bar with optional back-navigation.
    - `ViewSwitchButton.kt`: A dropdown button for quick route switching.

- `viewmodel`: The business logic and state management layer.
  - `AuthViewModel.kt`: Manages user sessions, registration, login state, and UI errors.
  - `ShiftViewModel.kt`: Manages calendar dates, selected weeks, pending requests, and shift data filtering.
  - `ViewModelManager.kt`: A central hub that initializes the ViewModels and repository.

- `navigation`: Defines how the app moves between screens.
  - `AppNavGraph.kt`: Links string routes to specific Jetpack Compose screens.
  - `NavRoutes.kt`: A constant object holding route name strings.

- `network` & `data`: Manages backend communication and data flow.
  - `Client.kt` & `NetworkConfig.kt`: Sets up the Ktor HTTP client and defines IP addresses/ports.
  - `WebSocketClient.kt`: Establishes the socket connection and broadcasts incoming frames via a SharedFlow.
  - `AppRepository.kt`: The single source of truth, routing raw WebSocket messages to the ViewModels via StateFlow.

- `model`: Client-side data classes.
  - `PendingRequest.kt`, `Shift.kt`, `ShiftData.kt`, `SocketMessage.kt`, `User.kt`: Entities representing users, shifts, UI calendar wrappers, and WebSocket payloads.

### Server Module
Our server is built with ktor and acts as a lightweight backend that facilitates real-time shift management through Websockets.
- `websocket`: Handles the network traffic.
  - `WebsocketRoutes.kt`: Listens for incoming client connections.
  - `Messagehandler.kt`: The controller that parses incoming JSON messages and routes them to database DAO actions.
  - `WebsocketManager.kt`: Tracks active sessions safely using a Mutex and broadcasts updates.

- `database`: The persistence layer.
  - `DatabaseFactory.kt`: Establishes the connection to the PostgreSQL database.
  - `ShiftsTable.kt` & `UsersTable.kt`: Define the relational database schemas using JetBrains Exposed.
  - `ShiftDao.kt` & `UserDao.kt`: Data Access Objects that provide SQL insert, update, delete, and select functions.
  
- `model`: Server-side data models (`Role.kt`, `Shift.kt`, `User.kt`) matching the client's payload structure.

- Root (`Application.kt`): The backend entry point that initializes the database and spins up the Ktor Netty server on port 8080.

## Third-Party Library Used: 
- `ThreeTenABP`(by Jake Wharton):
  - In the client app, `org.threeten.bp.*` and `com.jakewharton.threetenabp.*` are imported in `MainActivity.kt`, `CalendarGrid.kt`, `ShiftViewModel.kt`, and `MonthSelector.kt`.
  - It is initialized via `AndroidThreeTen.init(this)` in `MainActivity`.
  - Used heavily to calculate date offsets like `LocalDate.now().with(DayOfWeek.MONDAY)`.

- `PostgreSQL JDBC Driver` (by PostgreSQL Global Development Group):
  - It is used when `driver = "org.postgresql.Driver"` is defined inside the `Database.connect` function within the file `DatabaseFactory.kt`.


## Dependencies
- Jdk version 21
- Third party libraries:
  - `Ktor — 2.3.7`: Our remote server  
  - `OkHttp`: Client-sided http engine
  - `Kotlinx Serialization — 1.6.0`: JSON encoding/decoding in websocket sessions
  - `PostgreSQL — 42.6.0 `: Our remote database that holds the data soure
  - `Exposed ORM — 0.43.0`: Kotlin SQL framework to do databse queries, entity modeling etc.
  - `Kotlin Coroutines — 1.7.3`: Concurrency handling in client-server network
  - `Logback — 1.4.14`: Used by the Ktor server for structured logging.
  - `ThreeTenABP — 1.4.6`: Backport of java.time API for Android devices below API 26.