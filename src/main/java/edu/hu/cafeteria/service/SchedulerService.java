package edu.hu.cafeteria.service;

import edu.hu.cafeteria.model.Student;
import edu.hu.cafeteria.model.MealSlot;
import edu.hu.cafeteria.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SchedulerService {

    /**
     * Generates schedule using Greedy Algorithm (as per proposal)
     * Students are assigned sequentially to the first available slot
     */
    public void generateSchedule() {
        try (Connection conn = DBConnection.getConnection()) {
            // Cleanup stale assignments to inactive slots first
           String cleanupSql = "DELETE FROM student_meal_assignments WHERE slot_id IN (SELECT slot_id FROM meal_slots WHERE is_active = 0)";
            try (Statement cleanupStmt = conn.createStatement()) {
                int cleaned = cleanupStmt.executeUpdate(cleanupSql);
                if (cleaned > 0)
                    System.out.println("Cleaned " + cleaned + " stale assignments.");
            }

            List<Student> students = getAllStudents(conn);
            List<MealSlot> allSlots = getAllActiveSlots(conn);

            int assignedCount = 0;
            String[] mealTypes = { "Breakfast", "Lunch", "Dinner" };

            for (Student student : students) {
                for (String type : mealTypes) {
                    // Check if student already has this type assigned
                    if (isAlreadyAssignedType(conn, student.getStudentId(), type))
                        continue;

                    // Find available slot of this type
                    for (MealSlot slot : allSlots) {
                        if (slot.getSlotName().toLowerCase().contains(type.toLowerCase())) {
                            if (slot.getCurrentCount() < slot.getMaxCapacity()) {
                                assignStudentToMeal(conn, student.getStudentId(), slot.getSlotId());
                                slot.setCurrentCount(slot.getCurrentCount() + 1);
                                assignedCount++;
                                break;
                            }
                        }
                    }
                }
            }
            System.out.println("Scheduling completed. Created " + assignedCount + " meal assignments.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private List<Student> getAllStudents(Connection conn) throws SQLException {
        List<Student> students = new ArrayList<>();
        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM students")) {
            while (rs.next()) {
                Student s = new Student();
                s.setStudentId(rs.getInt("student_id"));
                s.setName(rs.getString("full_name"));
                students.add(s);
            }
        }
        return students;
    }

    private List<MealSlot> getAllActiveSlots(Connection conn) throws SQLException {
        List<MealSlot> slots = new ArrayList<>();
        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM meal_slots WHERE is_active = 1")) {
            while (rs.next()) {
                MealSlot s = new MealSlot();
                s.setSlotId(rs.getInt("slot_id"));
                s.setSlotName(rs.getString("slot_name"));
                s.setMaxCapacity(rs.getInt("max_capacity"));
                s.setCurrentCount(rs.getInt("current_count"));
                slots.add(s);
            }
        }
        return slots;
    }

    private boolean isAlreadyAssignedType(Connection conn, int studentId, String mealType) throws SQLException {
        String sql = """
                SELECT 1 FROM student_meal_assignments sma
                JOIN meal_slots ms ON sma.slot_id = ms.slot_id
                WHERE sma.student_id = ? AND ms.slot_name LIKE ? AND ms.is_active = 1
                """;
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            pstmt.setString(2, "%" + mealType + "%");
            return pstmt.executeQuery().next();
        }
    }

    public void assignStudentToMeal(Connection conn, int studentId, int slotId) throws SQLException {
        String insertSql = "INSERT OR IGNORE INTO student_meal_assignments (student_id, slot_id) VALUES (?, ?)";
        String updateCountSql = "UPDATE meal_slots SET current_count = current_count + 1 WHERE slot_id = ?";

        try (PreparedStatement istmt = conn.prepareStatement(insertSql);
                PreparedStatement ustmt = conn.prepareStatement(updateCountSql)) {
            istmt.setInt(1, studentId);
            istmt.setInt(2, slotId);
            istmt.executeUpdate();

            ustmt.setInt(1, slotId);
            ustmt.executeUpdate();
        }
    }

    private List<Student> getUnscheduledStudents(Connection conn) throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE assigned_meal_slot_id IS NULL ORDER BY student_id";

        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Student student = new Student();
                student.setStudentId(rs.getInt("student_id"));
                student.setName(rs.getString("full_name"));
                student.setDepartment(rs.getString("department"));
                student.setYear(rs.getInt("year"));
                students.add(student);
            }
        }

        return students;
    }

    private List<MealSlot> getAvailableMealSlots(Connection conn) throws SQLException {
        List<MealSlot> slots = new ArrayList<>();
        String sql = "SELECT * FROM meal_slots WHERE is_active = 1 AND current_count < max_capacity ORDER BY start_time";

        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                MealSlot slot = new MealSlot();
                slot.setSlotId(rs.getInt("slot_id"));
                slot.setStartTime(rs.getString("start_time"));
                slot.setEndTime(rs.getString("end_time"));
                slot.setMaxCapacity(rs.getInt("max_capacity"));
                slot.setCurrentCount(rs.getInt("current_count"));
                slots.add(slot);
            }
        }

        return slots;
    }

    public void resetAllAssignments() {
        try (Connection conn = DBConnection.getConnection()) {
            String clearAssignments = "DELETE FROM student_meal_assignments";
            String clearCounts = "UPDATE meal_slots SET current_count = 0";

            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(clearAssignments);
                stmt.executeUpdate(clearCounts);
                System.out.println("All assignments cleared.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}