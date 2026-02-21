# ShiftPlanning App

## Overview

In this project we implemented an **Android application**  in Kotlin that allows users to collaboratively organize their shift planning with colleagues over the network. Users can view and manage planned shifts in real-time.

We also used **Postgresql** as our remote database to store login credentials and the shift planning data, ensuring persistency and multi-user synchronization.

---
## How to Run
1. Start the remote PostgreSQL database server
2. Start the ktor server with `./gradlew :Server:run`
3. Run the app in Android Studio with emulator or in a real physical android device by installing the built apk file on it.

Some notes:

1.It is possible to connect multiple clients to the server by running the app (step3) 
on multiple devices.
- For this you need to know the ip of the machine running the ktor-server.
- Overwrite `const val CURRENT_HOST =` with your own ip address in **NetworkConfig.kt** under `network` package from `app` module
- First start the server then the client (from any device over the same network), with the server logs and app's logcat you can verify whether the connection is successful

2.To test our app on localhost:
- Overwrite `const val CURRENT_HOST =` with `EMULATOR_HOST` in **NetworkConfig.kt** under `network` package from `app` module
- Start the server, then an emulator on the same device. Other devices cannot be connected.

3.It is also possible to configure your own database server


## Our MVP (Minimum Viable Product)
Currently we don't have a host machine that can continuously run the database-server non-stop, and in case the db-server is not active, our app's authentification will fail (hang),
because the server checks the authentification credentials stored in our db which is not available. 

For our project to be tested without depending on an active database server, we have an off-line version of
the app as our MVP in branch `mvp-wo-db`, check also [this readme](https://github.com/TCSTP/project-shiftplanningapp/tree/mvp-wo-db). It showcases the core features we want
to do, in a slightly different implementation logic.

## Project Architecture
 On a high level our project works like this: [Workflow.png](../Documentation/img.png), and it could be split into two modules:
### app module
This is our android application, like described in our [MVP branch](https://github.com/TCSTP/project-shiftplanningapp/tree/mvp-wo-db/README.md)  
- In `ui` package we implemented all our screen composables, composables reused across multiple screens are organized into `ui.component`
- The `model` package contains our backend classes for client-server communication (Socketmessage.kt) and In-App features (the rests)
- In `navigation` package we set up screen switching with compose navigation
- In `network` package we set up the client-server network by implementing a HttpCLient to open a websocket session, to handle message exchange with Server.
- In `viewmodel` package we implemented the traditional viewmodels from **MVVM** patterns, to handle ui-states and user interavtions from different screens.


### Server Module
Our server is built with ktor and acts as a lightweight backend that facilitates real-time shift management through Websockets.
- The `model` package contains the backend classes related to socket message serialization/deserialization, and debase-related operations
- In `database`  we defined 2 sql tables as our data source, the server-database connection,and entity modelings
- In `websocket` package we implemented the client-server connection with websocket, including the websocket routing, and the send/handleMessage() between client/server websocket sessions.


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