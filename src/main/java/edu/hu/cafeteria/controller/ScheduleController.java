package edu.hu.cafeteria.controller;

import edu.hu.cafeteria.model.MealSlot;
import edu.hu.cafeteria.model.Student;
import edu.hu.cafeteria.service.DatabaseService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class ScheduleController {

    @FXML private TableView<Student> studentsTable;
    @FXML private TableView<MealSlot> slotsTable;
    @FXML private Label statusLabel;

    private DatabaseService databaseService;
    private ObservableList<Student> studentsData;
    private ObservableList<MealSlot> slotsData;

    @FXML
    public void initialize() {
        databaseService = new DatabaseService();
        studentsData = FXCollections.observableArrayList();
        slotsData = FXCollections.observableArrayList();

        loadStudents();
        loadMealSlots();
        setupTables();
    }

    private void loadStudents() {
        studentsData.clear();
        studentsData.addAll(databaseService.getAllStudents());
        studentsTable.setItems(studentsData);
    }

    private void loadMealSlots() {
        slotsData.clear();
        slotsData.addAll(databaseService.getAllMealSlots());
        slotsTable.setItems(slotsData);
    }

    private void setupTables() {
        // Students Table
        TableColumn<Student, Integer> studentIdCol = new TableColumn<>("ID");
        studentIdCol.setCellValueFactory(new PropertyValueFactory<>("studentId"));

        TableColumn<Student, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Student, String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(new PropertyValueFactory<>("department"));

        TableColumn<Student, String> slotCol = new TableColumn<>("Assigned Slot");
        slotCol.setCellValueFactory(cellData -> {
            Student student = cellData.getValue();
            String slotInfo = (student.getAssignedMealSlot() > 0) ?
                    "Slot #" + student.getAssignedMealSlot() : "Not Assigned";
            return new javafx.beans.property.SimpleStringProperty(slotInfo);
        });

        studentsTable.getColumns().setAll(studentIdCol, nameCol, deptCol, slotCol);

        // Meal Slots Table
        TableColumn<MealSlot, Integer> slotIdCol = new TableColumn<>("Slot ID");
        slotIdCol.setCellValueFactory(new PropertyValueFactory<>("slotId"));

        TableColumn<MealSlot, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(cellData -> {
            MealSlot slot = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(
                    slot.getStartTime() + " - " + slot.getEndTime()
            );
        });

        TableColumn<MealSlot, String> capacityCol = new TableColumn<>("Capacity");
        capacityCol.setCellValueFactory(cellData -> {
            MealSlot slot = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(
                    slot.getCurrentCount() + "/" + slot.getMaxCapacity()
            );
        });

        TableColumn<MealSlot, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData -> {
            MealSlot slot = cellData.getValue();
            String status = (slot.getCurrentCount() < slot.getMaxCapacity()) ?
                    "Available" : "Full";
            return new javafx.beans.property.SimpleStringProperty(status);
        });

        slotsTable.getColumns().setAll(slotIdCol, timeCol, capacityCol, statusCol);

        // Update status label
        updateStatusLabel();
    }

    private void updateStatusLabel() {
        int totalStudents = studentsData.size();
        int scheduledStudents = (int) studentsData.stream()
                .filter(s -> s.getAssignedMealSlot() > 0)
                .count();
        int availableSlots = (int) slotsData.stream()
                .filter(s -> s.getCurrentCount() < s.getMaxCapacity())
                .count();

        String status = String.format(
                "Students: %d total, %d scheduled | Available Slots: %d",
                totalStudents, scheduledStudents, availableSlots
        );
        statusLabel.setText(status);
    }

    @FXML
    private void handleRefresh() {
        loadStudents();
        loadMealSlots();
        updateStatusLabel();
        showAlert("Refreshed", "Data refreshed successfully!");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}