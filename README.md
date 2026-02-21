# Shift Planner App
Welcome to the **Shift Planner App**! We built this native Android application to streamline employee scheduling and shift management. Using modern Android development practices, our app provides a responsive, intuitive interface for both staff and administrators to coordinate work schedules seamlessly.

## Important Notes
This codebase is `depreciated`. It uses in memory database and serves as an easy entry point for code testing. For persistent memory, please refer to the `main` branch. The project architecture has changed greatly in the `main` branch to integrate with an external database. Therefore, please refer to the `main` branch for the final code and its architecture. 

However, this is still kept as an archive, as the main functionality does not change. The only practical difference is the database connection and memory persistence. 

## Key Features
Our app utilizes role-based access control to serve two main types of users: **Users (Employees)** and **Admins (Managers)**.

### For Users (Employees):
* **Authentication:** Register a new account, log in, and reset forgotten passwords.
* **Shift Application:** Browse a 5-day weekly calendar view to see available Morning and Night shifts and apply for them.
* **Shift Tracking:** Track the status of your applications (Pending, Approved, or Rejected) directly on the calendar interface. Morning shifts will appear at the left side of the calendar grid, while the night shifts will appear on the right. Grey dots indicate a pending shift and green indicates an approved shift. Rejected shifts will simply remove the grey dots from the calendar. 
* **Profile Management:** View logged-in user details, handle account sign-outs and password changes.

### For Admins (Managers):
* **Admin Dashboard:** A dedicated space to review all pending shift applications.
* **Approval Workflow:** Easily **Approve** or **Reject** shift requests with real-time UI updates and visual status cards.
* **Staff Overview:** View precisely which staff members are assigned to specific time slots in the 5-day weekly calendar view.

---

## Third-Party Libraries Used:
* **ThreeTenABP (`com.jakewharton.threetenabp`):** Fulfills our robust date and time calculations. While the latest Android development standards are shifting toward native API desugaring, we utilized this established library for our prototype to quickly backport the modern `java.time` APIs (like `LocalDate` and `YearMonth`) to older Android devices. We use it extensively in our `CalendarGrid`, `CalendarScreen`, and `MonthSelector` components to safely calculate week offsets, identify days of the week, and manage calendar UI logic reliably without requiring complex Gradle compiler configurations.

---

## Project Architecture

Our codebase is organized by feature and architectural layer within the `com.example.shiftplanningapp` package:

### 1. `data/` (Repositories)
Acts as our data layer. Currently, these act as in-memory databases, but they are structured so we can easily swap them out for a real backend later.
* **`ShiftRepository.kt`**: Manages the core calendar data, storing shifts by week offsets and managing time slots.
* **`UserRepository.kt`**: Handles mock user storage, duplicate checking, and password updates. Includes default mock users (e.g., Admin user "Boss"; User 1 "Jimmy"; User 2 "Jiacheng").

### 2. `model/` (Data Classes)
Contains the core domain objects and Enums that define our app's data structures.
* **`User.kt`**: Defines user credentials and `Role` (ADMIN or USER).
* **`ShiftData.kt`**: Defines `ShiftEntry`, `TimeSlot` (MORNING/NIGHT), and `ShiftStatus` (PENDING/APPROVED).
* **`PendingRequest.kt`**: A data class specifically used to populate the Admin Dashboard with shift requests.

### 3. `viewmodel/`
The bridge between our data and our UI.
* **`MainViewModel.kt`**: Holds the global state of the app. It handles authentication logic, queries the repositories for shift data, processes shift applications, and manages the Admin's pending requests list.

### 4. `ui/` (Jetpack Compose Elements)
Contains everything the user sees, broken down into manageable, reusable pieces.
* **`theme/`**: Contains our Material 3 design system definitions (`Color.kt`, `Theme.kt`, `Type.kt`).
* **`components/`**: Highly reusable UI widgets used across multiple screens. Includes standard text fields (`AppTextField.kt`), our bottom navigation bar (`BottomIconRow.kt`), custom top bars (`TopBar.kt`), and our calendar grid builder (`CalendarGrid.kt`).
* **`screens/`**: The main full-screen destinations of the app.
    * **`LoginScreen.kt`**, **`RegisterScreen.kt`**, **`PasswordResetScreen.kt`**: Auth flow.
    * **`HomeScreen.kt`**: Welcome dashboard.
    * **`CalendarScreen.kt`**: The main 5-day week view for users to apply for shifts.
    * **`ShiftOverviewScreen.kt`**: A full month grid view.
    * **`AdminDashboardScreen.kt`**: The management screen for approving/rejecting requests.
    * **`ProfileScreen.kt`**: Displays the logged-in user's profile and provides quick access to change their password or log out of the app.

### 5. `navigation/`
Handles moving between the screens.
* **`AppNavGraph.kt`**: The `NavHost` that ties all our Compose screens to their specific route strings.
* **`NavRoutes.kt`**: A clean object holding our constant route names to prevent typos during navigation.

---

## How to Test Data

Because we are using in-memory repositories for this build, you can immediately test the functionality using these pre-configured accounts:

* **Admin Access**
    * Username: `Boss`
    * Password: `admin123`
* **User Access**
  * User 1:
    * Username: `Jimmy`
    * Password: `user123`
  * User 2:
    * Username: `Jiacheng`
    * Password: `user223`