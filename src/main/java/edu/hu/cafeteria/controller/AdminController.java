package edu.hu.cafeteria.controller;

import edu.hu.cafeteria.Main;
import edu.hu.cafeteria.model.Attendance;
import edu.hu.cafeteria.model.Cafeteria;
import edu.hu.cafeteria.model.MealSlot;
import edu.hu.cafeteria.model.Student;
import edu.hu.cafeteria.model.User;
import edu.hu.cafeteria.service.DatabaseService;
import edu.hu.cafeteria.service.SchedulerService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.geometry.Insets;
import javafx.scene.layout.GridPane;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import javafx.util.converter.IntegerStringConverter;

public class AdminController {

    @FXML
    private TableView<MealSlot> mealSlotsTable;
    @FXML
    private TextField slotNameField;
    @FXML
    private TextField slotStartTimeField;
    @FXML
    private TextField slotEndTimeField;
    @FXML
    private TextField slotCapacityField;
    @FXML
    private TextArea reportArea;
    @FXML
    private TextArea menuTextArea;
    @FXML
    private DatePicker reportDatePicker;

    @FXML
    private ComboBox<String> newUserTypeCombo;

    // Users Tab Fields
    @FXML
    private TableView<User> usersTable;
    @FXML
    private TextField newUsernameField;
    @FXML
    private PasswordField newPasswordField;
    @FXML
    private TextField newUserEmailField;

    // Dashboard Fields
    @FXML
    private Label totalStudentsLabel;
    @FXML
    private Label todayAttendanceLabel;
    @FXML
    private Label activeSlotsLabel;
    @FXML
    private Label totalUsersLabel;

    // Students Tab Fields
    @FXML
    private TableView<Student> studentsProfileTable;
    @FXML
    private TextField studentSearchField;

    // Cafeterias Tab Fields
    @FXML
    private TableView<Cafeteria> cafeteriasTable;
    @FXML
    private TextField cafeteriaNameField;
    @FXML
    private TextField cafeteriaCapacityField;

    private DatabaseService databaseService;
    private SchedulerService schedulerService;
    private ObservableList<MealSlot> mealSlotsData;
    private ObservableList<User> usersData;
    private ObservableList<Student> studentsData;
    private ObservableList<Cafeteria> cafeteriasData;

    @FXML
    public void initialize() {
        databaseService = new DatabaseService();
        schedulerService = new SchedulerService();
        mealSlotsData = FXCollections.observableArrayList();
        usersData = FXCollections.observableArrayList();
        studentsData = FXCollections.observableArrayList();
        cafeteriasData = FXCollections.observableArrayList();

        // Set default date to today
        reportDatePicker.setValue(LocalDate.now());

        // Setup user types
        newUserTypeCombo.setItems(FXCollections.observableArrayList("STUDENT", "ADMIN"));
        newUserTypeCombo.getSelectionModel().selectFirst();

        // Load data
        loadMealSlots();
        loadUsers();
        loadStudents();
        loadCafeterias();
        refreshDashboard();

        // Setup table columns
        setupTableColumns();
        setupUserTableColumns();
        setupStudentTableColumns();
        setupCafeteriaTableColumns();

        // Add user table selection listener
        usersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                newUsernameField.setText(newSelection.getUsername());
                newPasswordField.setText(newSelection.getPassword());
                newUserEmailField.setText(newSelection.getEmail());
                newUserTypeCombo.setValue(newSelection.getUserType());
            }
        });

        // Add meal slot selection listener
        mealSlotsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                slotNameField.setText(newSelection.getSlotName());
                slotStartTimeField.setText(newSelection.getStartTime());
                slotEndTimeField.setText(newSelection.getEndTime());
                slotCapacityField.setText(String.valueOf(newSelection.getMaxCapacity()));
            }
        });
    }

    private void refreshDashboard() {
        java.util.Map<String, Object> stats = databaseService.getDashboardStats();
        totalStudentsLabel.setText(String.valueOf(stats.getOrDefault("totalStudents", 0)));
        totalUsersLabel.setText(String.valueOf(stats.getOrDefault("totalUsers", 0)));
        activeSlotsLabel.setText(String.valueOf(stats.getOrDefault("activeSlots", 0)));

        double rate = (double) stats.getOrDefault("attendanceRate", 0.0);
        todayAttendanceLabel.setText(String.format("%.1f%%", rate));
    }

    private void loadStudents() {
        studentsData.clear();
        studentsData.addAll(databaseService.getAllStudents());
        studentsProfileTable.setItems(studentsData);
    }

    private void setupStudentTableColumns() {
        studentsProfileTable.getColumns().clear();

        TableColumn<Student, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getStudentId()).asObject());

        TableColumn<Student, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getName()));
        nameCol.setCellFactory(javafx.scene.control.cell.TextFieldTableCell.forTableColumn());
        nameCol.setOnEditCommit(t -> {
            Student s = t.getTableView().getItems().get(t.getTablePosition().getRow());
            s.setName(t.getNewValue());
            autoSaveStudent(s);
        });

        TableColumn<Student, String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDepartment()));
        deptCol.setCellFactory(javafx.scene.control.cell.TextFieldTableCell.forTableColumn());
        deptCol.setOnEditCommit(t -> {
            Student s = t.getTableView().getItems().get(t.getTablePosition().getRow());
            s.setDepartment(t.getNewValue());
            autoSaveStudent(s);
        });

        TableColumn<Student, Integer> yearCol = new TableColumn<>("Year");
        yearCol.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getYear()).asObject());
        yearCol.setCellFactory(
                javafx.scene.control.cell.TextFieldTableCell.forTableColumn(new IntegerStringConverter()));
        yearCol.setOnEditCommit(t -> {
            Student s = t.getTableView().getItems().get(t.getTablePosition().getRow());
            s.setYear(t.getNewValue());
            autoSaveStudent(s);
        });

        TableColumn<Student, String> idNumCol = new TableColumn<>("Student ID #");
        idNumCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStudentIdNumber()));
        idNumCol.setCellFactory(javafx.scene.control.cell.TextFieldTableCell.forTableColumn());
        idNumCol.setOnEditCommit(t -> {
            Student s = t.getTableView().getItems().get(t.getTablePosition().getRow());
            s.setStudentIdNumber(t.getNewValue());
            autoSaveStudent(s);
        });

        studentsProfileTable.getColumns().addAll(idCol, nameCol, deptCol, yearCol, idNumCol);
        studentsProfileTable.setEditable(true);
    }

    private void autoSaveStudent(Student student) {
        if (databaseService.updateStudentProfile(student)) {
            System.out.println("Auto-saved student: " + student.getName());
        } else {
            showAlert("Error", "Failed to auto-save. Check for duplicate ID numbers.");
            loadStudents();
        }
    }

    @FXML
    private void handleAddStudent() {
        Dialog<ButtonBar.ButtonData> dialog = new Dialog<>();
        dialog.setTitle("Add New Student");
        dialog.setHeaderText("Create a new student account and profile.");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField username = new TextField();
        username.setPromptText("Username");
        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        TextField email = new TextField();
        email.setPromptText("Email");
        TextField fullName = new TextField();
        fullName.setPromptText("Full Name");
        TextField studentIdNum = new TextField();
        studentIdNum.setPromptText("ETS0001/14");

        grid.add(new Label("Username:"), 0, 0);
        grid.add(username, 1, 0);
        grid.add(new Label("Password:"), 0, 1);
        grid.add(password, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(email, 1, 2);
        grid.add(new Label("Full Name:"), 0, 3);
        grid.add(fullName, 1, 3);
        grid.add(new Label("Student ID #:"), 0, 4);
        grid.add(studentIdNum, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                return ButtonBar.ButtonData.OK_DONE;
            }
            return null;
        });

        Optional<ButtonBar.ButtonData> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonBar.ButtonData.OK_DONE) {
            String u = username.getText().trim();
            String p = password.getText().trim();
            String e = email.getText().trim();
            String f = fullName.getText().trim();
            String sid = studentIdNum.getText().trim();

            if (u.isEmpty() || p.isEmpty() || e.isEmpty() || f.isEmpty() || sid.isEmpty()) {
                showAlert("Validation Error", "All fields are required.");
                return;
            }

            User user = new User();
            user.setUsername(u);
            user.setPassword(p);
            user.setEmail(e);
            user.setUserType("STUDENT");

            if (databaseService.saveUser(user)) {
                // Fetch the newly created student profile to update its details
                List<Student> students = databaseService.getAllStudents();
                Student newStudent = students.stream()
                        .filter(s -> s.getName().equals(u)) // Default name is username on creation
                        .findFirst().orElse(null);

                if (newStudent != null) {
                    newStudent.setName(f);
                    newStudent.setStudentIdNumber(sid);
                    databaseService.updateStudentProfile(newStudent);
                }

                showAlert("Success", "Student added successfully!");
                loadUsers();
                loadStudents();
                refreshDashboard();
            } else {
                showAlert("Error", "Failed to add student. Username might exist.");
            }
        }
    }

    private void loadMealSlots() {
        mealSlotsData.clear();
        mealSlotsData.addAll(databaseService.getAllMealSlots());
        mealSlotsTable.setItems(mealSlotsData);
    }

    private void setupTableColumns() {
        // Clear existing columns
        mealSlotsTable.getColumns().clear();

        // Slot ID Column
        TableColumn<MealSlot, Integer> idCol = new TableColumn<>("Slot ID");
        idCol.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getSlotId()).asObject());

        // Slot Name Column
        TableColumn<MealSlot, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getSlotName()));

        // Start Time Column
        TableColumn<MealSlot, String> startCol = new TableColumn<>("Start Time");
        startCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStartTime()));

        // End Time Column
        TableColumn<MealSlot, String> endCol = new TableColumn<>("End Time");
        endCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEndTime()));

        // Capacity Column
        TableColumn<MealSlot, String> capacityCol = new TableColumn<>("Capacity");
        capacityCol.setCellValueFactory(cellData -> {
            MealSlot slot = cellData.getValue();
            return new SimpleStringProperty(
                    slot.getCurrentCount() + "/" + slot.getMaxCapacity());
        });

        // Status Column
        TableColumn<MealSlot, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData -> {
            MealSlot slot = cellData.getValue();
            String status = (slot.getCurrentCount() < slot.getMaxCapacity()) ? "Available" : "Full";
            return new SimpleStringProperty(status);
        });

        mealSlotsTable.getColumns().addAll(idCol, nameCol, startCol, endCol, capacityCol, statusCol);
    }

    private void loadUsers() {
        usersData.clear();
        usersData.addAll(databaseService.getAllUsers());
        usersTable.setItems(usersData);
    }

    private void setupUserTableColumns() {
        usersTable.getColumns().clear();

        TableColumn<User, Integer> idCol = new TableColumn<>("User ID");
        idCol.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getUserId()).asObject());

        TableColumn<User, String> nameCol = new TableColumn<>("Username");
        nameCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getUsername()));

        TableColumn<User, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getUserType()));

        TableColumn<User, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEmail()));

        usersTable.getColumns().addAll(idCol, nameCol, typeCol, emailCol);
    }

    @FXML
    private void handleCreateUser() {
        String username = newUsernameField.getText().trim();
        String password = newPasswordField.getText().trim();
        String email = newUserEmailField.getText().trim();
        String type = newUserTypeCombo.getValue();

        if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
            showAlert("Validation Error", "Please fill all fields");
            return;
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setEmail(email);
        user.setUserType(type);

        if (databaseService.saveUser(user)) {
            showAlert("Success", "User created successfully!");
            newUsernameField.setText("");
            newPasswordField.setText("");
            newUserEmailField.setText("");
            loadUsers();
            loadStudents();
            refreshDashboard();
        } else {
            showAlert("Error", "Failed to create user. Username might already exist.");
        }
    }

    @FXML
    private void handleDeleteUser() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Warning", "Please select a user to delete");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Delete User");
        confirmation.setHeaderText("Remove User: " + selected.getUsername());
        confirmation.setContentText("Are you sure? This cannot be undone.");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (databaseService.deleteUser(selected.getUserId())) {
                    showAlert("Success", "User deleted!");
                    loadUsers();
                    loadStudents();
                    refreshDashboard();
                    clearUserFields();
                } else {
                    showAlert("Error", "Failed to delete user.");
                }
            }
        });
    }

    @FXML
    private void handleUpdateUser() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Warning", "Please select a user to update");
            return;
        }

        String username = newUsernameField.getText().trim();
        String password = newPasswordField.getText().trim();
        String email = newUserEmailField.getText().trim();
        String type = newUserTypeCombo.getValue();

        if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
            showAlert("Validation Error", "Please fill all fields");
            return;
        }

        selected.setUsername(username);
        selected.setPassword(password);
        selected.setEmail(email);
        selected.setUserType(type);

        if (databaseService.updateUser(selected)) {
            showAlert("Success", "User updated successfully!");
            loadUsers();
            loadStudents();
            refreshDashboard();
            clearUserFields();
        } else {
            showAlert("Error", "Failed to update user.");
        }
    }

    private void clearUserFields() {
        newUsernameField.setText("");
        newPasswordField.setText("");
        newUserEmailField.setText("");
    }

    private void loadCafeterias() {
        cafeteriasData.clear();
        cafeteriasData.addAll(databaseService.getAllCafeterias());
        cafeteriasTable.setItems(cafeteriasData);
    }

    private void setupCafeteriaTableColumns() {
        cafeteriasTable.getColumns().clear();

        TableColumn<Cafeteria, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(
                cellData -> new SimpleIntegerProperty(cellData.getValue().getCafeteriaId()).asObject());

        TableColumn<Cafeteria, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getName()));

        TableColumn<Cafeteria, Integer> capCol = new TableColumn<>("Capacity");
        capCol.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getCapacity()).asObject());

        TableColumn<Cafeteria, String> locCol = new TableColumn<>("Location");
        locCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getLocation()));

        cafeteriasTable.getColumns().addAll(idCol, nameCol, capCol, locCol);
    }

    @FXML
    private void handleCreateCafeteria() {
        String name = cafeteriaNameField.getText().trim();
        String capStr = cafeteriaCapacityField.getText().trim();

        if (name.isEmpty() || capStr.isEmpty()) {
            showAlert("Error", "Please fill name and capacity.");
            return;
        }

        try {
            int cap = Integer.parseInt(capStr);
            Cafeteria caf = new Cafeteria();
            caf.setName(name);
            caf.setCapacity(cap);
            caf.setLocation("Main Campus"); // Default for now

            if (databaseService.saveCafeteria(caf)) {
                showAlert("Success", "Cafeteria added!");
                loadCafeterias();
                cafeteriaNameField.setText("");
                cafeteriaCapacityField.setText("");
            } else {
                showAlert("Error", "Failed to add cafeteria.");
            }
        } catch (NumberFormatException e) {
            showAlert("Error", "Capacity must be a number.");
        }
    }

    @FXML
    private void handleExportReport() {
        String report = reportArea.getText();
        if (report.isEmpty()) {
            showAlert("Warning", "No report to export. Generate one first.");
            return;
        }

        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Save Report");
        fileChooser.setInitialFileName("report_" + reportDatePicker.getValue().toString() + ".csv");
        fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("CSV Files", "*.csv"));

        java.io.File file = fileChooser.showSaveDialog(reportArea.getScene().getWindow());
        if (file != null) {
            try (java.io.PrintWriter writer = new java.io.PrintWriter(file)) {
                // Convert simple text report to a mock CSV for demonstration or just save it
                // For now, let's just save the text as CSV since report logic is simple
                writer.println(report.replace("\n", ","));
                showAlert("Success", "Report exported to: " + file.getAbsolutePath());
            } catch (java.io.IOException e) {
                showAlert("Error", "Failed to save file: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleCreateSlot() {
        String name = slotNameField.getText().trim();
        String startTime = slotStartTimeField.getText().trim();
        String endTime = slotEndTimeField.getText().trim();
        String capacityStr = slotCapacityField.getText().trim();

        // Validate inputs
        if (name.isEmpty() || startTime.isEmpty() || endTime.isEmpty() || capacityStr.isEmpty()) {
            showAlert("Validation Error", "Please fill all fields");
            return;
        }

        try {
            int capacity = Integer.parseInt(capacityStr);
            if (capacity <= 0) {
                showAlert("Validation Error", "Capacity must be positive");
                return;
            }

            // Create meal slot
            MealSlot slot = new MealSlot();
            slot.setSlotName(name);
            slot.setStartTime(startTime);
            slot.setEndTime(endTime);
            slot.setMaxCapacity(capacity);
            slot.setCurrentCount(0);

            // Save to database
            if (databaseService.saveMealSlot(slot, 1)) {
                showAlert("Success", "Meal slot created successfully!");
                clearSlotFields();
                loadMealSlots();
                refreshDashboard();
            } else {
                showAlert("Error", "Failed to create meal slot");
            }

        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Capacity must be a number");
        }
    }

    @FXML
    private void handleUpdateSlot() {
        MealSlot selected = mealSlotsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Warning", "Please select a slot to update");
            return;
        }

        String name = slotNameField.getText().trim();
        String startTime = slotStartTimeField.getText().trim();
        String endTime = slotEndTimeField.getText().trim();
        String capacityStr = slotCapacityField.getText().trim();

        if (name.isEmpty() || startTime.isEmpty() || endTime.isEmpty() || capacityStr.isEmpty()) {
            showAlert("Validation Error", "Please fill all fields");
            return;
        }

        try {
            int capacity = Integer.parseInt(capacityStr);
            selected.setSlotName(name);
            selected.setStartTime(startTime);
            selected.setEndTime(endTime);
            selected.setMaxCapacity(capacity);

            if (databaseService.updateMealSlot(selected)) {
                showAlert("Success", "Meal slot updated successfully!");
                loadMealSlots();
                clearSlotFields();
            } else {
                showAlert("Error", "Failed to update meal slot");
            }
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Capacity must be a number");
        }
    }

    @FXML
    private void handleDeleteSlot() {
        MealSlot selected = mealSlotsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Warning", "Please select a slot to delete");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Delete Meal Slot");
        confirmation.setHeaderText("Delete " + selected.getSlotName());
        confirmation.setContentText(
                "Are you sure you want to remove this meal slot? This will disable it from the system.");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (databaseService.deleteMealSlot(selected.getSlotId())) {
                    showAlert("Success", "Meal slot deleted successfully!");
                    loadMealSlots();
                    clearSlotFields();
                    refreshDashboard();
                } else {
                    showAlert("Error", "Failed to delete meal slot");
                }
            }
        });
    }

    @FXML
    private void handleGenerateSchedule() {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Generate Schedule");
        confirmation.setHeaderText("Generate Student Schedule");
        confirmation.setContentText("This will assign all unscheduled students to available meal slots. Continue?");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                schedulerService.generateSchedule();
                showAlert("Success", "Schedule generated successfully!");
                loadMealSlots();
            }
        });
    }

    @FXML
    private void handleResetSchedule() {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Reset Schedule");
        confirmation.setHeaderText("Reset All Assignments");
        confirmation.setContentText("This will remove all student assignments. Continue?");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                schedulerService.resetAllAssignments();
                showAlert("Success", "All assignments reset!");
                loadMealSlots();
            }
        });
    }

    @FXML
    private void handleViewSchedule() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/schedule_view.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Daily Schedule Overview");
            stage.setScene(new Scene(root, 800, 600));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load schedule view.");
        }
    }

    @FXML
    private void handleWeeklySchedule() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/weekly_schedule.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Weekly Schedule Coordination");
            stage.setScene(new Scene(root, 1000, 700)); // Wider for grid
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load weekly schedule view.");
        }
    }

    @FXML
    private void handleGenerateReport() {
        LocalDate selectedDate = reportDatePicker.getValue();
        if (selectedDate == null) {
            showAlert("Validation Error", "Please select a date");
            return;
        }

        String dateStr = selectedDate.toString();
        String report = databaseService.getDailyReport(dateStr);
        reportArea.setText(report);
    }

    @FXML
    private void handleSaveMenu() {
        MealSlot selected = mealSlotsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a meal slot first to set its menu.");
            return;
        }

        String menuDesc = menuTextArea.getText().trim();
        if (menuDesc.isEmpty()) {
            showAlert("Validation Error", "Please enter a menu description.");
            return;
        }

        String date = LocalDate.now().toString();
        if (databaseService.saveMenu(selected.getSlotId(), date, menuDesc)) {
            showAlert("Success", "Menu for " + selected.getSlotName() + " saved for today.");
            menuTextArea.setText(""); // Clear after saving menu
        } else {
            showAlert("Error", "Failed to save menu.");
        }
    }

    @FXML
    private void handleAssignMeals() {
        Student selected = studentsProfileTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a student first.");
            return;
        }

        List<MealSlot> allSlots = databaseService.getAllMealSlots();
        Set<Integer> currentAssignments = databaseService.getStudentAssignedSlotIds(selected.getStudentId());

        Dialog<List<MealSlot>> dialog = new Dialog<>();
        dialog.setTitle("Assign Meals - " + selected.getName());
        dialog.setHeaderText("Select Breakfast, Lunch, and Dinner slots.");

        ButtonType saveButton = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);

        ListView<MealSlot> listView = new ListView<>();
        listView.getItems().addAll(allSlots);
        listView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        listView.setPrefHeight(250);

        // Pre-select current
        for (MealSlot slot : allSlots) {
            if (currentAssignments.contains(slot.getSlotId())) {
                listView.getSelectionModel().select(slot);
            }
        }

        listView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(MealSlot item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null)
                    setText(null);
                else
                    setText(item.getSlotName() + " (" + item.getStartTime() + " - " + item.getEndTime() + ")");
            }
        });

        dialog.getDialogPane().setContent(listView);

        dialog.setResultConverter(btn -> btn == saveButton ? listView.getSelectionModel().getSelectedItems() : null);

        dialog.showAndWait().ifPresent(selectedSlots -> {
            List<Integer> ids = selectedSlots.stream().map(MealSlot::getSlotId).collect(Collectors.toList());
            if (databaseService.updateStudentAssignments(selected.getStudentId(), ids)) {
                showAlert("Success", "Meal assignments updated!");
                loadMealSlots(); // Refresh counts
            } else {
                showAlert("Error", "Failed to update assignments.");
            }
        });
    }

    @FXML
    private void handleMarkAttendance() {
        TextInputDialog idDialog = new TextInputDialog();
        idDialog.setTitle("Mark Attendance");
        idDialog.setHeaderText("Step 1: Identify Student");
        idDialog.setContentText("Enter ID, ID Number, or Name:");
        idDialog.getEditor().setPromptText("e.g. 5, ETS0001/14, or Mintesinot");

        Optional<String> result = idDialog.showAndWait();
        result.ifPresent(input -> {
            List<Student> possibleStudents = databaseService.searchStudent(input);

            if (possibleStudents.isEmpty()) {
                showAlert("Error", "Student not found.");
                return;
            }

            Student foundStudent;
            if (possibleStudents.size() > 1) {
                ChoiceDialog<Student> studentChoice = new ChoiceDialog<>(possibleStudents.get(0), possibleStudents);
                studentChoice.setTitle("Select Student");
                studentChoice.setHeaderText("Multiple matches found.");
                studentChoice.setContentText("Please select the correct student:");

                // Customize display name in choice dialog
                studentChoice.setResultConverter(btn -> btn == ButtonType.OK ? studentChoice.getSelectedItem() : null);

                Optional<Student> selectedStudent = studentChoice.showAndWait();
                if (selectedStudent.isPresent()) {
                    foundStudent = selectedStudent.get();
                } else {
                    return;
                }
            } else {
                foundStudent = possibleStudents.get(0);
            }

            final Student student = foundStudent;

            // Get all assigned slots for this student
            Set<Integer> assignedSlotIds = databaseService.getStudentAssignedSlotIds(student.getStudentId());
            if (assignedSlotIds.isEmpty()) {
                showAlert("Error", "Student " + student.getName() + " has no assigned meal slots.\n\n" +
                        "Please run the 'Run Scheduler' from the Dashboard or use 'Assign Meals' in the Students tab.");
                return;
            }

            List<MealSlot> allSlots = databaseService.getAllMealSlots();
            if (allSlots.isEmpty()) {
                showAlert("Error", "No active meal slots found in the system.\n\n" +
                        "Please go to the 'Meals & Menu' tab to create and activate meal slots.");
                return;
            }

            List<MealSlot> studentSlots = allSlots.stream()
                    .filter(s -> assignedSlotIds.contains(s.getSlotId()))
                    .collect(Collectors.toList());

            if (studentSlots.isEmpty()) {
                showAlert("Error", "Matching active meal slots not found for student's assignments.\n\n" +
                        "This usually means the student's assigned slots are now inactive.\n\n" +
                        "FIX: Click 'Run Scheduler' on the Dashboard to re-assign students to currently active slots.");
                return;
            }

            // Choice dialog for slots
            ChoiceDialog<MealSlot> slotChoice = new ChoiceDialog<>(studentSlots.get(0), studentSlots);
            slotChoice.setTitle("Mark Attendance");
            slotChoice.setHeaderText("Step 2: Select Meal Slot");
            slotChoice.setContentText("Mark student present for:");

            slotChoice.setResultConverter(btn -> btn == ButtonType.OK ? slotChoice.getSelectedItem() : null);

            Optional<MealSlot> selectedSlot = slotChoice.showAndWait();
            selectedSlot.ifPresent(slot -> {
                Attendance attendance = new Attendance();
                attendance.setStudentId(student.getStudentId());
                attendance.setDate(LocalDate.now().toString());
                attendance.setStatus("PRESENT");

                if (databaseService.saveAttendance(attendance, slot.getSlotId())) {
                    showAlert("Success", "Attendance marked for " + student.getName() + " - " + slot.getSlotName());
                    refreshDashboard();
                } else {
                    showAlert("Error", "Failed to mark attendance.");
                }
            });
        });
    }

    @FXML
    private void handleLogout() {
        Main.showLoginScreen();
    }

    private void clearSlotFields() {
        slotNameField.setText("");
        slotStartTimeField.setText("");
        slotEndTimeField.setText("");
        slotCapacityField.setText("");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}