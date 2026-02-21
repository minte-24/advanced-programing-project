# 📄 Code Function Documentation: Smart Cafeteria System

This document provides a comprehensive breakdown of the core functions and logic within the **Smart Cafeteria & Meal Scheduling System**. Each section covers a specific layer of the architecture, explaining the purpose and operation of its primary methods.

---

## 🏗 System Architecture Overview
The system is built using the **Model-View-Controller (MVC)** design pattern, supplemented by a **Service Layer** to encapsulate business logic.
- **Models**: Plain Old Java Objects (POJOs) representing data entities.
- **Views**: XML-based layouts (FXML) for the user interface.
- **Controllers**: Logic for handling user interactions and updating views.
- **Services**: Heavy-duty logic (Database access, Scheduling algorithms).

---

## 🚀 Entry Point: `Main.java`

The `Main` class initializes the JavaFX application and manages top-level screen transitions.

### Key Functions:
- **`start(Stage stage)`**: The primary entry point. It sets the application title, loads the icon, initializes the database connection, and displays the login screen.
- **`showLoginScreen()`**: Loads and displays `login.fxml`. Centers the window on the screen and sets the appropriate dimensions.
- **`showStudentDashboard(userId, username)`**: Dynamically loads `student_dashboard.fxml`, retrieves the controller, and initializes it with the logged-in student's data.
- **`showAdminDashboard(userId, username)`**: Loads `admin_panel.fxml` for administrators to manage the system.
- **`stop()`**: Lifecycle method called when the application is closed. It ensures the database connection is safely terminated.

---

## 💾 Data & Persistence Layer

### `DBConnection.java`
Manages the lifecycle of the SQLite connection.
- **`getConnection()`**: Implements a Singleton-like pattern to provide a shared database connection across the application. It also runs the initialization script if the database is new.
- **`closeConnection()`**: Gracefully closes the active database session to prevent data corruption.

### `DatabaseService.java`
The central hub for all CRUD (Create, Read, Update, Delete) operations.

#### Student Operations:
- **`getAllStudents()`**: Retrieves every student record from the database for the admin table view.
- **`saveStudent(student)`**: Inserts a new student record into the `students` table.
- **`updateStudent(student)`**: Persists changes made to an existing student's profile (name, department, year).
- **`getStudentByIdNumber(idNumber)`**: Finds a student using their unique campus ID, essential for attendance marking.
- **`updateStudentProfile(student)`**: A specialized method to update student-specific details (Year, Department) when a user first completes their profile.
- **`searchStudent(query)`**: Performs a flexible search across names and ID numbers using SQL `LIKE` operators.

#### Cafeteria & Slot Operations:
- **`getAllMealSlots()`**: Returns all defined meal windows (e.g., "Breakfast - Shift A").
- **`saveMealSlot(slot, cafeteriaId)`**: Adds a new meal window to a specific cafeteria.
- **`updateMealSlot(slot)`**: Modifies slot timing or capacity.
- **`getDashboardStats()`**: Aggregates data (total students, active slots, today's attendance) for the Admin Dashboard summary cards.

---

## 🧠 Core Business Logic (Services)

### `SchedulerService.java`
Implements the **Greedy Scheduling Algorithm** to manage cafeteria load.

- **`generateSchedule()`**: The heart of the automation. It loops through all students and available slots, assigning kids to the first available slot that hasn't reached its `max_capacity`. It ensures every student gets a Breakfast, Lunch, and Dinner slot if available.
- **`resetAllAssignments()`**: Clears the `student_meal_assignments` table and resets `current_count` in `meal_slots`, allowing for a fresh rescheduling.
- **`assignStudentToMeal(studentId, slotId)`**: Records an individual assignment and increments the slot's occupancy counter.

### `AuthService.java`
Handles security and user identification.

- **`authenticate(username, password, userType)`**: Validates credentials against the `users` table. Returns the `user_id` on success or `-1` on failure.
- **`getStudentId(userId)`**: Maps a system user account to their specific student profile.
- **`isStudentProfileComplete(userId)`**: Checks if a user has filled out their student details (Department, Year), used to prompt profile completion on first login.

---

## 🎮 UI Controllers

### `AdminController.java`
The most complex controller, managing the administrative lifecycle.

- **`handleGenerateSchedule()`**: Triggers the `SchedulerService` to automate assignments and refreshes the UI tables.
- **`handleResetSchedule()`**: Performs a complete system reset of assignments, clearing all student-to-slot mappings and resetting cafeteria occupancy counts.
- **`handleMarkAttendance()`**: Processes a student ID input, validates if the student has a meal scheduled *right now*, and records their presence in the `attendance` table.
- **`handleSaveMenu()`**: Updates the "Today's Special" for a specific meal slot, which is then broadcast to all students assigned to that slot.
- **`handleExportReport()`**: Generates a CSV file containing attendance records for a selected date, allowing for external archival.

### `StudentDashboardController.java`
Provides a real-time, personalized experience for students.

- **`initializeStudentData(userId, username)`**: Populates the dashboard with the student's name and assigned meal slots.
- **`loadAttendanceHistory()`**: Fetches all past attendance records for the logged-in student and populates the history table.
- **`updateLiveStatus()`**: A background logic that compares the current system time with the student's assigned slots.
- **`createDetailedSlotCell(slot)`**: Dynamically builds the UI for each meal card, applying "YOUR MEAL" badges if the slot is currently active or upcoming.

---

## 📊 Data Models

- **`Student`**: Holds name, ID number, department, year, and account links.
- **`MealSlot`**: Defines timing (start/end), type (Breakfast/Lunch/Dinner), and capacity constraints.
- **`Attendance`**: Tracks `student_id`, `slot_id`, and `date_marked`.
- **`User`**: Manages login credentials and role permissions (ADMIN vs. STUDENT).

---

> **Note**: This documentation is generated as a companion to the `README.md`. To convert this to a PDF, you can use the "Export to PDF" feature in your IDE or open this file in a browser and use the Print-to-PDF function.
