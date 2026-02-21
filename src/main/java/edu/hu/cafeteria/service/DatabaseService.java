package edu.hu.cafeteria.service;

import edu.hu.cafeteria.model.Student;
import edu.hu.cafeteria.model.Cafeteria;
import edu.hu.cafeteria.model.MealSlot;
import edu.hu.cafeteria.model.Attendance;
import edu.hu.cafeteria.model.User;
import edu.hu.cafeteria.util.DBConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DatabaseService {

    // Student Operations
    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students";

        Connection conn = DBConnection.getConnection();
        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                students.add(mapResultSetToStudent(rs));
            }

        } catch (SQLException e) {
            System.err.println("Error fetching students: " + e.getMessage());
        }

        return students;
    }

    public boolean updateStudentProfile(Student student) {
        String sql = "UPDATE students SET full_name = ?, department = ?, year = ?, student_id_number = ? WHERE student_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getDepartment());
            pstmt.setInt(3, student.getYear());
            pstmt.setString(4, student.getStudentIdNumber());
            pstmt.setInt(5, student.getStudentId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating student profile: " + e.getMessage());
            return false;
        }
    }

    public Student getStudentById(int studentId) {
        Connection conn = DBConnection.getConnection();
        try {
            return getStudentById(conn, studentId);
        } catch (SQLException e) {
            System.err.println("Error fetching student: " + e.getMessage());
        }
        return null;
    }

    private Student getStudentById(Connection conn, int studentId) throws SQLException {
        String sql = "SELECT * FROM students WHERE student_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToStudent(rs);
            }
        }
        return null;
    }

    private Student mapResultSetToStudent(ResultSet rs) throws SQLException {
        Student student = new Student();
        student.setStudentId(rs.getInt("student_id"));
        student.setName(rs.getString("full_name"));
        student.setDepartment(rs.getString("department"));
        student.setYear(rs.getInt("year"));

        try {
            student.setAssignedMealSlot(rs.getInt("assigned_meal_slot_id"));
        } catch (SQLException e) {
            // Field might be missing or handled by student_meal_assignments
        }

        try {
            student.setStudentIdNumber(rs.getString("student_id_number"));
        } catch (SQLException e) {
            // Legacy support
        }
        return student;
    }

    public Student getStudentByIdNumber(String idNumber) {
        String sql = "SELECT * FROM students WHERE LOWER(student_id_number) = LOWER(?)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, idNumber);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToStudent(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching student by ID number: " + e.getMessage());
        }
        return null;
    }

    public List<Student> searchStudent(String query) {
        List<Student> results = new ArrayList<>();
        String trimmedQuery = query.trim();
        if (trimmedQuery.isEmpty())
            return results;

        // Try numeric ID match first
        try {
            int id = Integer.parseInt(trimmedQuery);
            Student s = getStudentById(id);
            if (s != null) {
                results.add(s);
                return results; // If ID matches exactly, we probably found our student
            }
        } catch (NumberFormatException e) {
            // Not a numeric ID, continue to other searches
        }

        // Try ID Number and Name search
        String sql = "SELECT * FROM students WHERE LOWER(student_id_number) = LOWER(?) OR LOWER(full_name) LIKE LOWER(?)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, trimmedQuery);
            pstmt.setString(2, "%" + trimmedQuery + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                results.add(mapResultSetToStudent(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error searching students: " + e.getMessage());
        }
        return results;
    }

    public boolean saveStudent(Student student) {
        String sql = "INSERT INTO students (full_name, department, year, student_id_number) VALUES (?, ?, ?, ?)";

        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getDepartment());
            pstmt.setInt(3, student.getYear());
            pstmt.setString(4, student.getStudentIdNumber());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error saving student: " + e.getMessage());
            return false;
        }
    }

    public boolean updateStudent(Student student) {
        String sql = "UPDATE students SET full_name = ?, department = ?, year = ?, assigned_meal_slot_id = ?, student_id_number = ? WHERE student_id = ?";

        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getDepartment());
            pstmt.setInt(3, student.getYear());
            pstmt.setInt(4, student.getAssignedMealSlot());
            pstmt.setString(5, student.getStudentIdNumber());
            pstmt.setInt(6, student.getStudentId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating student: " + e.getMessage());
            return false;
        }
    }

    // Cafeteria Operations
    public List<Cafeteria> getAllCafeterias() {
        List<Cafeteria> cafeterias = new ArrayList<>();
        String sql = "SELECT * FROM cafeterias WHERE is_active = 1";
        Connection conn = DBConnection.getConnection();
        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Cafeteria caf = new Cafeteria();
                caf.setCafeteriaId(rs.getInt("cafeteria_id"));
                caf.setName(rs.getString("name"));
                caf.setCapacity(rs.getInt("capacity"));
                caf.setLocation(rs.getString("location"));
                caf.setActive(rs.getInt("is_active") == 1);
                cafeterias.add(caf);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching cafeterias: " + e.getMessage());
        }
        return cafeterias;
    }

    public boolean saveCafeteria(Cafeteria caf) {
        String sql = "INSERT INTO cafeterias (name, capacity, location, is_active) VALUES (?, ?, ?, 1)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, caf.getName());
            pstmt.setInt(2, caf.getCapacity());
            pstmt.setString(3, caf.getLocation());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error saving cafeteria: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteCafeteria(int id) {
        String sql = "UPDATE cafeterias SET is_active = 0 WHERE cafeteria_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting cafeteria: " + e.getMessage());
            return false;
        }
    }

    public List<MealSlot> getAllMealSlots() {
        List<MealSlot> slots = new ArrayList<>();
        String sql = "SELECT * FROM meal_slots WHERE is_active = 1 ORDER BY start_time";

        Connection conn = DBConnection.getConnection();
        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                MealSlot slot = new MealSlot();
                slot.setSlotId(rs.getInt("slot_id"));
                slot.setSlotName(rs.getString("slot_name"));
                slot.setStartTime(rs.getString("start_time"));
                slot.setEndTime(rs.getString("end_time"));
                slot.setMaxCapacity(rs.getInt("max_capacity"));
                slot.setCurrentCount(rs.getInt("current_count"));
                slots.add(slot);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching meal slots: " + e.getMessage());
        }

        return slots;
    }

    public boolean saveMealSlot(MealSlot slot, int cafeteriaId) {
        String sql = "INSERT INTO meal_slots (cafeteria_id, slot_name, start_time, end_time, max_capacity, current_count, is_active) VALUES (?, ?, ?, ?, ?, 0, 1)";

        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, cafeteriaId);
            pstmt.setString(2, slot.getSlotName());
            pstmt.setString(3, slot.getStartTime());
            pstmt.setString(4, slot.getEndTime());
            pstmt.setInt(5, slot.getMaxCapacity());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error saving meal slot: " + e.getMessage());
            return false;
        }
    }

    public boolean updateMealSlot(MealSlot slot) {
        String sql = "UPDATE meal_slots SET slot_name = ?, start_time = ?, end_time = ?, max_capacity = ?, current_count = ? WHERE slot_id = ?";

        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, slot.getSlotName());
            pstmt.setString(2, slot.getStartTime());
            pstmt.setString(3, slot.getEndTime());
            pstmt.setInt(4, slot.getMaxCapacity());
            pstmt.setInt(5, slot.getCurrentCount());
            pstmt.setInt(6, slot.getSlotId());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error updating meal slot: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteMealSlot(int slotId) {
        String sql = "UPDATE meal_slots SET is_active = 0 WHERE slot_id = ?";

        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, slotId);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting meal slot: " + e.getMessage());
            return false;
        }
    }

    // Attendance Operations
    public List<Attendance> getAttendanceByDate(String date) {
        List<Attendance> attendanceList = new ArrayList<>();
        String sql = "SELECT * FROM attendance WHERE date = ?";

        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, date);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Attendance attendance = new Attendance();
                attendance.setAttendanceId(rs.getInt("attendance_id"));
                attendance.setStudentId(rs.getInt("student_id"));
                attendance.setDate(rs.getString("date"));
                attendance.setStatus(rs.getString("status"));
                attendanceList.add(attendance);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching attendance: " + e.getMessage());
        }

        return attendanceList;
    }

    public boolean saveAttendance(Attendance attendance, int slotId) {
        String sql = "INSERT INTO attendance (student_id, slot_id, date, status) VALUES (?, ?, ?, ?)";

        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, attendance.getStudentId());
            pstmt.setInt(2, slotId);
            pstmt.setString(3, attendance.getDate());
            pstmt.setString(4, attendance.getStatus());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error saving attendance: " + e.getMessage());
            return false;
        }
    }

    public boolean updateAttendance(Attendance attendance) {
        String sql = "UPDATE attendance SET status = ? WHERE attendance_id = ?";

        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, attendance.getStatus());
            pstmt.setInt(2, attendance.getAttendanceId());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error updating attendance: " + e.getMessage());
            return false;
        }
    }

    public String getDailyReport(String date) {
        StringBuilder report = new StringBuilder();
        String sql = """
                SELECT
                    COUNT(*) as total_students,
                    COUNT(CASE WHEN status = 'PRESENT' THEN 1 END) as present_count,
                    COUNT(CASE WHEN status = 'ABSENT' THEN 1 END) as absent_count
                FROM attendance
                WHERE date = ?
                """;

        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, date);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int total = rs.getInt("total_students");
                int present = rs.getInt("present_count");
                int absent = rs.getInt("absent_count");
                double attendanceRate = total > 0 ? (present * 100.0) / total : 0;

                report.append("Daily Attendance Report - ").append(date).append("\n");
                report.append("=================================\n");
                report.append("Total Students: ").append(total).append("\n");
                report.append("Present: ").append(present).append("\n");
                report.append("Absent: ").append(absent).append("\n");
                report.append("Attendance Rate: ").append(String.format("%.2f%%", attendanceRate)).append("\n");
            }

        } catch (SQLException e) {
            System.err.println("Error generating report: " + e.getMessage());
        }

        return report.toString();
    }

    // User Management Operations
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users";

        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setUserType(rs.getString("user_type"));
                user.setEmail(rs.getString("email"));
                users.add(user);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching users: " + e.getMessage());
        }
        return users;
    }

    public boolean saveUser(User user) {
        String sql = "INSERT INTO users (username, password, user_type, email) VALUES (?, ?, ?, ?)";

        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getUserType());
            pstmt.setString(4, user.getEmail());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0 && "STUDENT".equals(user.getUserType())) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int userId = generatedKeys.getInt(1);
                        String studentSql = "INSERT INTO students (user_id, full_name, student_id_number) VALUES (?, ?, ?)";
                        try (PreparedStatement sPstmt = conn.prepareStatement(studentSql)) {
                            sPstmt.setInt(1, userId);
                            sPstmt.setString(2, user.getUsername());
                            sPstmt.setString(3, "ETS-" + userId + "/" + LocalDate.now().getYear() % 100);
                            sPstmt.executeUpdate();
                        }
                    }
                }
            }
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Error saving user: " + e.getMessage());
            return false;
        }
    }

    public boolean updateUser(User user) {
        String sql = "UPDATE users SET username = ?, password = ?, user_type = ?, email = ? WHERE user_id = ?";

        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getUserType());
            pstmt.setString(4, user.getEmail());
            pstmt.setInt(5, user.getUserId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating user: " + e.getMessage());
            return false;
        }
    }

    public java.util.Set<Integer> getStudentAssignedSlotIds(int studentId) {
        java.util.Set<Integer> slotIds = new java.util.HashSet<>();
        String sql = "SELECT slot_id FROM student_meal_assignments WHERE student_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                slotIds.add(rs.getInt("slot_id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return slotIds;
    }

    public boolean updateStudentAssignments(int studentId, java.util.List<Integer> slotIds) {
        Connection conn = DBConnection.getConnection();
        try {
            conn.setAutoCommit(false);

            String deleteSql = "DELETE FROM student_meal_assignments WHERE student_id = ?";
            try (PreparedStatement dpstmt = conn.prepareStatement(deleteSql)) {
                dpstmt.setInt(1, studentId);
                dpstmt.executeUpdate();
            }

            String insertSql = "INSERT INTO student_meal_assignments (student_id, slot_id) VALUES (?, ?)";
            try (PreparedStatement ipstmt = conn.prepareStatement(insertSql)) {
                for (int slotId : slotIds) {
                    ipstmt.setInt(1, studentId);
                    ipstmt.setInt(2, slotId);
                    ipstmt.addBatch();
                }
                ipstmt.executeBatch();
            }

            conn.commit();
            conn.setAutoCommit(true);
            return true;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException re) {
                re.printStackTrace();
            }
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteUser(int userId) {
        String sql = "DELETE FROM users WHERE user_id = ?";

        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting user: " + e.getMessage());
            return false;
        }
    }

    public java.util.Map<String, Object> getDashboardStats() {
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        Connection conn = DBConnection.getConnection();

        try {
            try (Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM students")) {
                if (rs.next())
                    stats.put("totalStudents", rs.getInt(1));
            }

            try (Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
                if (rs.next())
                    stats.put("totalUsers", rs.getInt(1));
            }

            try (Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM meal_slots WHERE is_active = 1")) {
                if (rs.next())
                    stats.put("activeSlots", rs.getInt(1));
            }

            String date = LocalDate.now().toString();
            String attSql = "SELECT " +
                    "COUNT(*) as total, " +
                    "SUM(CASE WHEN status = 'PRESENT' THEN 1 ELSE 0 END) as present " +
                    "FROM attendance WHERE date = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(attSql)) {
                pstmt.setString(1, date);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        int total = rs.getInt("total");
                        int present = rs.getInt("present");
                        double rate = total > 0 ? (double) present / total * 100 : 0;
                        stats.put("attendanceRate", rate);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching dashboard stats: " + e.getMessage());
        }
        return stats;
    }

    public boolean saveMenu(int slotId, String date, String description) {
        String sql = "INSERT OR REPLACE INTO menus (slot_id, date, description) VALUES (?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, slotId);
            pstmt.setString(2, date);
            pstmt.setString(3, description);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error saving menu: " + e.getMessage());
            return false;
        }
    }

    public String getMenuForSlot(int slotId, String date) {
        String sql = "SELECT description FROM menus WHERE slot_id = ? AND date = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, slotId);
            pstmt.setString(2, date);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("description");
            }
        } catch (SQLException e) {
            System.err.println("Error fetching menu: " + e.getMessage());
        }
        return null;
    }
}