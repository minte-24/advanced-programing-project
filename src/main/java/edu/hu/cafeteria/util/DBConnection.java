package edu.hu.cafeteria.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnection {
    private static final String DB_URL = "jdbc:sqlite:cafeteria.db";
    private static Connection connection = null;

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                try {
                    Class.forName("org.sqlite.JDBC");
                } catch (ClassNotFoundException e) {
                    System.err.println("CRITICAL ERROR: SQLite JDBC Driver not found!");
                    System.err.println("Current Classpath: " + System.getProperty("java.class.path"));
                    e.printStackTrace();
                    throw new SQLException("SQLite Driver not found - check dependencies", e);
                }
                connection = DriverManager.getConnection(DB_URL);
                initializeDatabase();
            }
        } catch (SQLException e) {
            System.err.println("Error connecting to database: " + e.getMessage());
            e.printStackTrace();
        }
        return connection;
    }

    private static void initializeDatabase() {
        String[] createTables = {
                // Users table for authentication
                "CREATE TABLE IF NOT EXISTS users (" +
                        "user_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "username TEXT UNIQUE NOT NULL, " +
                        "password TEXT NOT NULL, " +
                        "user_type TEXT NOT NULL CHECK(user_type IN ('STUDENT', 'ADMIN', 'SYSTEM_ADMIN')), " +
                        "email TEXT, " +
                        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)",

                // Students table
                "CREATE TABLE IF NOT EXISTS students (" +
                        "student_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "user_id INTEGER NOT NULL, " +
                        "full_name TEXT NOT NULL, " +
                        "department TEXT, " +
                        "year INTEGER, " +
                        "student_id_number TEXT UNIQUE NOT NULL, " +
                        "assigned_meal_slot_id INTEGER, " +
                        "FOREIGN KEY (user_id) REFERENCES users(user_id), " +
                        "FOREIGN KEY (assigned_meal_slot_id) REFERENCES meal_slots(slot_id))",

                // Cafeteria table
                "CREATE TABLE IF NOT EXISTS cafeterias (" +
                        "cafeteria_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT NOT NULL, " +
                        "capacity INTEGER NOT NULL, " +
                        "location TEXT, " +
                        "is_active BOOLEAN DEFAULT 1)",

                // Meal slots table
                "CREATE TABLE IF NOT EXISTS meal_slots (" +
                        "slot_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "cafeteria_id INTEGER NOT NULL, " +
                        "slot_name TEXT NOT NULL, " +
                        "start_time TEXT NOT NULL, " +
                        "end_time TEXT NOT NULL, " +
                        "max_capacity INTEGER NOT NULL, " +
                        "current_count INTEGER DEFAULT 0, " +
                        "is_active BOOLEAN DEFAULT 1, " +
                        "FOREIGN KEY (cafeteria_id) REFERENCES cafeterias(cafeteria_id))",

                // Attendance table
                "CREATE TABLE IF NOT EXISTS attendance (" +
                        "attendance_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "student_id INTEGER NOT NULL, " +
                        "slot_id INTEGER NOT NULL, " +
                        "date TEXT NOT NULL, " +
                        "status TEXT CHECK(status IN ('PRESENT', 'ABSENT')), " +
                        "marked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                        "FOREIGN KEY (student_id) REFERENCES students(student_id), " +
                        "FOREIGN KEY (slot_id) REFERENCES meal_slots(slot_id))",

                // Student meal assignments table (for multi-slot support)
                "CREATE TABLE IF NOT EXISTS student_meal_assignments (" +
                        "assignment_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "student_id INTEGER NOT NULL, " +
                        "slot_id INTEGER NOT NULL, " +
                        "FOREIGN KEY (student_id) REFERENCES students(student_id), " +
                        "FOREIGN KEY (slot_id) REFERENCES meal_slots(slot_id), " +
                        "UNIQUE(student_id, slot_id))",

                // Daily menu table
                "CREATE TABLE IF NOT EXISTS menus (" +
                        "menu_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "slot_id INTEGER NOT NULL, " +
                        "date TEXT NOT NULL, " +
                        "description TEXT, " +
                        "FOREIGN KEY (slot_id) REFERENCES meal_slots(slot_id), " +
                        "UNIQUE(slot_id, date))",

                // Insert default admin user
                "INSERT OR IGNORE INTO users (username, password, user_type, email) VALUES " +
                        "('admin', 'admin123', 'ADMIN', 'admin@cafeteria.hu.edu.et')",

                // Insert default student user
                "INSERT OR IGNORE INTO users (username, password, user_type, email) VALUES " +
                        "('student', 'student123', 'STUDENT', 'student@cafeteria.hu.edu.et')",

                // Insert default student profile
                "INSERT OR IGNORE INTO students (user_id, full_name, department, year, student_id_number) " +
                        "SELECT user_id, 'Test Student', 'Software Engineering', 3, 'ETS0001/14' FROM users WHERE username = 'student'"
        };

        try (Statement stmt = connection.createStatement()) {
            for (String sql : createTables) {
                stmt.execute(sql);
            }

            // Migrations for existing databases
            try {
                // Check if student_id_number column exists in students table
                stmt.execute("ALTER TABLE students ADD COLUMN student_id_number TEXT");
                // If it succeeded, we should also update it with a unique constraint or default
                // values
                // But SQLite's ALTER TABLE ADD COLUMN is limited.
            } catch (SQLException e) {
                // Column probably already exists, which is fine
            }

            try {
                // Check if is_active column exists in cafeterias table
                stmt.execute("ALTER TABLE cafeterias ADD COLUMN is_active BOOLEAN DEFAULT 1");
            } catch (SQLException e) {
                // Column probably already exists
            }

            System.out.println("Database initialized and migrated successfully!");
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
}