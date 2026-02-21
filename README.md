# Smart Cafeteria & Meal Scheduling System 🎓

A modern, high-performance JavaFX application tailored for **Hawassa University**. This system revolutionizes traditional cafeteria management by automating meal scheduling, tracking attendance in real-time, and providing a premium branded experience for both students and administrators.


---

## 👥 Group Members

| Name                    |   ID Number   |
| :--- -------------------| :-------------|
| BEIMNET NUR             | TNaScR/1005/17|
| BONA ALEMU              | NaScR/1687/16 |
| KALKIDAN SHIFERAW       | NaScR/2549/16 |
| HABTAMU SIMON           | NaScR/2257/16 |
| MINTESINOT WUBISHET     | NaScR/3000/16 |


## 🚀 Key Features

### 👨‍💼 Administrator Portal (Command & Control)
*   **Student Registry**: Robust management of student profiles, including department and automated ID generation.
*   **Smart Meal Coordination**:
    *   Dynamic creation of Breakfast, Lunch, and Dinner slots.
    *   Real-time capacity tracking to prevent cafeteria overcrowding.
    *   **Automated Scheduler**: Intelligent algorithm that assigns students to slots based on current load and priorities.
*   **Menu Engineering**: A dedicated system for administrators to publish "Today's Special" food descriptions for every meal session.
*   **Precision Attendance**: 
    *   Mark attendance using physical Student ID numbers.
    *   Multi-slot support: Validates attendance across multiple assigned sessions (e.g., a student can be assigned to different times for Breakfast and Lunch).
*   **Reporting Suite**: Generate comprehensive attendance reports for any date and export them to CSV for further analysis.

### 🎓 Student Dashboard (Personal Assistant)
*   **Daily Timeline**: A clear visual representation of assigned meal times.
*   **Live Menu**: Synchronized display of the current session's food items.
*   **Intelligent Badging**: Real-time "YOUR MEAL" badges that highlight the active or upcoming meal window assigned to the student.
*   **Status Tracking**: Students can see their attendance history and current scheduling status.

---

## 🛠 Tech Stack

| Component               | Technology | Rationale |
| :---------------------- | :--------- | :-------- |
| **Core Engine**         | Java 17    | Provides a stable, multi-threaded backend. 
| **User Interface**      | JavaFX 21+ | Rich, hardware-accelerated GUI with CSS skinning. |
| **Persistence**         | SQLite     | Serverless, high-reliability local database. 
| **Build System**        | Maven      | Automated dependency management and lifecycle control. |
| **Styling** | Vanilla CSS | Custom-built "Glassmorphism" design system. |

---

## 🏗 System Architecture

The project follows a clean **MVC (Model-View-Controller)** pattern combined with a **Service Layer** to separate business logic from UI concerns:

*   **Controllers**: Handle UI events and update views (e.g., `AdminController`, `StudentDashboardController`).
*   **Services**: Centralize complex logic (e.g., `SchedulerService` for assignments, `DatabaseService` for CRUD).
*   **Models**: Represent core entities (`Student`, `MealSlot`, `Attendance`, `User`).
*   **Views (FXML)**: Declarative XML-based UI definitions with embedded Hawassa University branding.

---

## 📂 Database Design

The system uses a relational SQLite database with the following key entities:

1.  **`students`**: Central repository for student academic and personal data.
2.  **`users`**: Authentication layer for both Admin and Student roles.
3.  **`meal_slots`**: Operational data for cafeteria timing and capacity limits.
4.  **`menus`**: Daily food descriptions linked to specific dates and slots.
5.  **`attendance`**: Historical records of student presence per meal session.
6.  **`student_meal_assignments`**: A many-to-many relationship table enabling students to hold different slot assignments for different meal times.

---

## 🎨 Branding & Aesthetics

We prioritize **Visual Excellence** to provide a premium feel for Hawassa University:
*   **Integrated Branding**: The Hawassa University logo is present on every primary screen (Login, Admin, Dashboard).
*   **Immersive Backgrounds**: Use of `cafeteria_vibe_bg.png` with semi-transparent overlays to create a focused, modern work environment.
*   **Modern Typography**: Utilizes "Inter" and "System Bold" fonts for maximum legibility.
*   **Micro-interactions**: Hover effects on buttons and dynamic badge updates.

---

## ⚙️ Setup & Installation

1.  **Prerequisites**: Install JDK 17+ and Maven.
2.  **Clone & Build**:
    ```bash
    mvn clean install
    ```
3.  **Run**:
    ```bash
    mvn javafx:run
    ```

---


---

## 📖 Documentation

For a deep dive into the system's inner workings, please refer to:
*   [**Detailed Code Explanation**](CODE_EXPLANATION.md) - A comprehensive guide explaining every major class and function in the codebase.

> [!TIP]
> You can easily convert the documentation to a PDF by opening `CODE_EXPLANATION.md` in your IDE (like IntelliJ or VS Code) and using the **"Export to PDF"** feature, or by opening it in a browser and using **"Print to PDF"**.

---

*Tailored with ❤️ for Hawassa University. Helping students eat better and administrators manage smarter.*
