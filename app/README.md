# ShiftPlanning App

## Overview

In this project we implemented an **Android application**  in Kotlin that allows users to collaboratively organize their shift planning with colleagues over the network. Users can view and manage planned shifts in real-time.

We also used **Postgresql** as our remote database to store login credentials and the shift planning data, ensuring persistency and multi-user synchronization.

---
## How to Run
1. Start the remote PostgreSQL database server
2. Start our project server with `./gradlew :Server:run`
3. Run the app in Android Studio with emulator or in a real physical android device by installing the built apk file on it.

## Our MVP (Minimum Viable Product)
Currently we don't have a host machine that can continuously run the database-server non-stop, and in case the db-server is not active, our app's authentification will fail (hang),
because the server checks the authentification credentials stored in our db which is not available. 

For our project to be tested without depending on an active database server, we have an off-line version of
the app as our MVP in branch `mvp-wo-db`, check also [this readme](https://github.com/TCSTP/project-shiftplanningapp/tree/mvp-wo-db). It showcases the core features we want
to do, in a slightly different implementation logic.

## Project Architecture

---



