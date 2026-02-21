package edu.hu.cafeteria.controller;

import edu.hu.cafeteria.util.DBConnection;
import edu.hu.cafeteria.Main;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import edu.hu.cafeteria.model.MealSlot;
import edu.hu.cafeteria.service.DatabaseService;

public class StudentDashboardController {

    @FXML
    private Label studentNameLabel;
    @FXML
    private Label currentDateTimeLabel;
    @FXML
    private Label mealTimeLabel;
    @FXML
    private Label cafeteriaLabel;
    @FXML
    private Label attendanceStatusLabel;
    @FXML
    private Label capacityLabel;
    @FXML
    private Label systemStatusLabel;

    @FXML
    private GridPane weeklyGrid;
    @FXML
    private TableView<AttendanceRecord> attendanceHistoryTable;
    @FXML
    private ComboBox<String> historyFilterComboBox;

    private DatabaseService databaseService;
    private final String[] days = { "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday" };
    private Set<Integer> assignedSlotIds;

    private FilteredList<AttendanceRecord> filteredAttendanceList;

    private int studentId;
    private String studentName;
    private Timer timer;

    // Data models
    public static class WeeklySchedule {
        private String day;
        private String time;
        private String status;

        public WeeklySchedule(String day, String time, String status) {
            this.day = day;
            this.time = time;
            this.status = status;
        }

        public String getDay() {
            return day;
        }

        public String getTime() {
            return time;
        }

        public String getStatus() {
            return status;
        }

        public void setDay(String day) {
            this.day = day;
        }

        public void setTime(String time) {
            this.time = time;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }

    public static class AttendanceRecord {
        private String date;
        private String timeSlot;
        private String cafeteria;
        private String status;
        private String markedTime;

        public AttendanceRecord(String date, String timeSlot, String cafeteria, String status, String markedTime) {
            this.date = date;
            this.timeSlot = timeSlot;
            this.cafeteria = cafeteria;
            this.status = status;
            this.markedTime = markedTime;
        }

        public String getDate() {
            return date;
        }

        public String getTimeSlot() {
            return timeSlot;
        }

        public String getCafeteria() {
            return cafeteria;
        }

        public String getStatus() {
            return status;
        }

        public String getMarkedTime() {
            return markedTime;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public void setTimeSlot(String timeSlot) {
            this.timeSlot = timeSlot;
        }

        public void setCafeteria(String cafeteria) {
            this.cafeteria = cafeteria;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public void setMarkedTime(String markedTime) {
            this.markedTime = markedTime;
        }
    }

    public void initializeStudentData(int userId, String username) {
        this.databaseService = new DatabaseService();
        this.studentId = getStudentIdFromUserId(userId);
        this.studentName = getStudentName(studentId);
        this.assignedSlotIds = databaseService.getStudentAssignedSlotIds(studentId);

        studentNameLabel.setText("Welcome, " + studentName);
        updateDateTime();
        loadCurrentMealSchedule();
        refreshWeeklyView();
        loadAttendanceHistory();
        setupTableColumns();

        // Start timer to update date/time every second
        timer = new Timer(true);
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                javafx.application.Platform.runLater(() -> updateDateTime());
            }
        }, 0, 1000);

        // Setup filter listener
        historyFilterComboBox.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> filterAttendanceHistory(newValue));
    }

    private void updateDateTime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy - hh:mm:ss a");
        currentDateTimeLabel.setText(LocalDateTime.now().format(formatter));
    }

    private int getStudentIdFromUserId(int userId) {
        String sql = "SELECT student_id FROM students WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("student_id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    private Set<Integer> getAssignedSlotIds(int studentId) {
        return databaseService.getStudentAssignedSlotIds(studentId);
    }

    private String getStudentName(int studentId) {
        String sql = "SELECT full_name FROM students WHERE student_id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("full_name");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Student";
    }

    private void loadCurrentMealSchedule() {
        String sql = """
                SELECT
                    ms.slot_id,
                    ms.start_time,
                    ms.end_time,
                    c.name as cafeteria_name,
                    (ms.max_capacity - ms.current_count) as remaining_capacity,
                    a.status as attendance_status
                FROM students s
                LEFT JOIN student_meal_assignments sma ON s.student_id = sma.student_id
                JOIN meal_slots ms ON sma.slot_id = ms.slot_id
                JOIN cafeterias c ON ms.cafeteria_id = c.cafeteria_id
                LEFT JOIN attendance a ON ms.slot_id = a.slot_id
                    AND a.student_id = s.student_id
                    AND a.date = ?
                WHERE s.student_id = ?
                ORDER BY ms.start_time
                """;

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, LocalDate.now().toString());
            pstmt.setInt(2, studentId);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String startTime = rs.getString("start_time");
                String endTime = rs.getString("end_time");
                String cafeteriaName = rs.getString("cafeteria_name");
                int remainingCapacity = rs.getInt("remaining_capacity");
                String attendanceStatus = rs.getString("attendance_status");

                mealTimeLabel.setText(startTime + " - " + endTime);
                cafeteriaLabel.setText(cafeteriaName);

                // Fetch daily menu
                String menu = databaseService.getMenuForSlot(rs.getInt("slot_id"), LocalDate.now().toString());
                capacityLabel.setText(menu != null ? menu : "Standard University Meal");

                if (attendanceStatus != null) {
                    attendanceStatusLabel.setText(attendanceStatus);
                    attendanceStatusLabel.setStyle(
                            attendanceStatus.equals("PRESENT") ? "-fx-text-fill: #4CAF50;" : "-fx-text-fill: #F44336;");
                } else {
                    attendanceStatusLabel.setText("Not Marked");
                    attendanceStatusLabel.setStyle("-fx-text-fill: #FF9800;");
                }
            } else {
                mealTimeLabel.setText("No schedule assigned");
                cafeteriaLabel.setText("N/A");
                capacityLabel.setText("N/A");
                attendanceStatusLabel.setText("N/A");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void refreshWeeklyView() {
        if (weeklyGrid == null)
            return;
        weeklyGrid.getChildren().clear();
        weeklyGrid.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 10;");

        List<MealSlot> slots = databaseService.getAllMealSlots();
        String[] fullDays = { "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday" };

        // Header Row (Row 0): Empty | Slot 1 | Slot 2 | Slot 3 ...
        Label dayTimeHeader = new Label("DAYS / MEALS");
        dayTimeHeader.setStyle("-fx-font-weight: bold; -fx-font-size: 11px; -fx-text-fill: #95a5a6; -fx-padding: 10;");
        weeklyGrid.add(dayTimeHeader, 0, 0);

        for (int i = 0; i < slots.size(); i++) {
            MealSlot slot = slots.get(i);
            VBox slotHeader = new VBox(2);
            slotHeader.setAlignment(Pos.CENTER);
            slotHeader.setStyle(
                    "-fx-background-color: #ecf0f1; -fx-background-radius: 5; -fx-padding: 8; -fx-min-width: 100;");

            Label name = new Label(slot.getSlotName());
            name.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #2c3e50;");

            Label time = new Label(slot.getStartTime());
            time.setStyle("-fx-font-size: 10px; -fx-text-fill: #7f8c8d;");

            slotHeader.getChildren().addAll(name, time);
            weeklyGrid.add(slotHeader, i + 1, 0);
        }

        // Rows (1-7): Day Name | Cell | Cell | Cell ...
        for (int dayIdx = 0; dayIdx < fullDays.length; dayIdx++) {
            // Day Label (Column 0)
            Label dayLabel = new Label(fullDays[dayIdx]);
            dayLabel.setStyle(
                    "-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #2c3e50; -fx-padding: 10; -fx-min-width: 100;");
            weeklyGrid.add(dayLabel, 0, dayIdx + 1);

            // Populate Slots for this day
            for (int slotIdx = 0; slotIdx < slots.size(); slotIdx++) {
                VBox cell = createDetailedSlotCell(slots.get(slotIdx));
                weeklyGrid.add(cell, slotIdx + 1, dayIdx + 1);
            }
        }
    }

    private VBox createDetailedSlotCell(MealSlot slot) {
        VBox vbox = new VBox();
        vbox.setAlignment(Pos.CENTER);
        vbox.setSpacing(5);

        boolean isMine = (assignedSlotIds != null && assignedSlotIds.contains(slot.getSlotId()));
        boolean isFull = slot.getCurrentCount() >= slot.getMaxCapacity();

        // Very simple capsule style
        String baseStyle = "-fx-background-radius: 20; -fx-padding: 10 15; -fx-min-width: 100; -fx-alignment: center; ";
        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");

        if (isMine) {
            vbox.setStyle(baseStyle
                    + "-fx-background-color: #2196F3; -fx-effect: dropshadow(gaussian, rgba(33,150,243,0.3), 10, 0, 0, 4);");
            statusLabel.setText("YOUR MEAL");
            statusLabel.setStyle(statusLabel.getStyle() + "-fx-text-fill: white;");
        } else if (isFull) {
            vbox.setStyle(baseStyle + "-fx-background-color: #ffebee;");
            statusLabel.setText("FULL");
            statusLabel.setStyle(statusLabel.getStyle() + "-fx-text-fill: #f44336;");
        } else {
            vbox.setStyle(baseStyle + "-fx-background-color: #e8f5e9;");
            statusLabel.setText("OPEN");
            statusLabel.setStyle(statusLabel.getStyle() + "-fx-text-fill: #4caf50;");
        }

        vbox.getChildren().add(statusLabel);
        return vbox;
    }

    private void loadAttendanceHistory() {
        String sql = """
                SELECT
                    a.date,
                    ms.start_time || ' - ' || ms.end_time as time_slot,
                    c.name as cafeteria_name,
                    a.status,
                    datetime(a.marked_at) as marked_time
                FROM attendance a
                JOIN meal_slots ms ON a.slot_id = ms.slot_id
                JOIN cafeterias c ON ms.cafeteria_id = c.cafeteria_id
                WHERE a.student_id = ?
                ORDER BY a.date DESC, a.marked_at DESC
                LIMIT 10
                """;

        ObservableList<AttendanceRecord> attendanceList = FXCollections.observableArrayList();

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String date = rs.getString("date");
                String timeSlot = rs.getString("time_slot");
                String cafeteria = rs.getString("cafeteria_name");
                String status = rs.getString("status");
                String markedTime = rs.getString("marked_time");

                attendanceList.add(new AttendanceRecord(date, timeSlot, cafeteria, status, markedTime));
            }

            attendanceHistoryTable.setItems(attendanceList);

            // Initialize FilteredList
            filteredAttendanceList = new FilteredList<>(attendanceList, p -> true);
            attendanceHistoryTable.setItems(filteredAttendanceList);

            // Re-apply current filter if needed
            String currentFilter = historyFilterComboBox.getValue();
            if (currentFilter != null && !currentFilter.equals("All")) {
                filterAttendanceHistory(currentFilter);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void filterAttendanceHistory(String filter) {
        if (filteredAttendanceList == null)
            return;

        filteredAttendanceList.setPredicate(record -> {
            if (filter == null || filter.equals("All")) {
                return true;
            }
            return record.getStatus().equals(filter);
        });
    }

    private void setupTableColumns() {
        // Attendance History Table
        TableColumn<AttendanceRecord, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));

        TableColumn<AttendanceRecord, String> timeSlotCol = new TableColumn<>("Time Slot");
        timeSlotCol.setCellValueFactory(new PropertyValueFactory<>("timeSlot"));

        TableColumn<AttendanceRecord, String> cafeteriaCol = new TableColumn<>("Cafeteria");
        cafeteriaCol.setCellValueFactory(new PropertyValueFactory<>("cafeteria"));

        TableColumn<AttendanceRecord, String> statusHistoryCol = new TableColumn<>("Status");
        statusHistoryCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        TableColumn<AttendanceRecord, String> markedTimeCol = new TableColumn<>("Marked Time");
        markedTimeCol.setCellValueFactory(new PropertyValueFactory<>("markedTime"));

        attendanceHistoryTable.getColumns().setAll(dateCol, timeSlotCol, cafeteriaCol, statusHistoryCol, markedTimeCol);
    }

    @FXML
    private void handleLogout() {
        if (timer != null) {
            timer.cancel();
        }
        Main.showLoginScreen();
    }

    @FXML
    private void handleRefresh() {
        loadCurrentMealSchedule();
        refreshWeeklyView();
        loadAttendanceHistory();
        showAlert(Alert.AlertType.INFORMATION, "Refreshed", "Dashboard data has been refreshed!");
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}