package edu.hu.cafeteria.controller;

import edu.hu.cafeteria.Main;
import edu.hu.cafeteria.util.DBConnection;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.util.Duration;

import java.sql.*;

public class LoginController {

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private ComboBox<String> userTypeComboBox;
    @FXML
    private Label errorLabel;
    @FXML
    private Button loginButton;

    @FXML
    public void initialize() {
        // Set available user types programmatically to avoid FXML loader issues
        userTypeComboBox.setItems(javafx.collections.FXCollections.observableArrayList("STUDENT", "ADMIN"));

        // Set default user type
        userTypeComboBox.getSelectionModel().selectFirst();

        // Add Enter key support
        usernameField.setOnKeyPressed(this::handleKeyPress);
        passwordField.setOnKeyPressed(this::handleKeyPress);

        // Focus on username field
        Platform.runLater(() -> usernameField.requestFocus());
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        String userType = userTypeComboBox.getValue();

        // Validate inputs
        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter username and password");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND user_type = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, userType);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                // Login successful
                errorLabel.setVisible(false);

                // Store user information
                int userId = rs.getInt("user_id");
                String userEmail = rs.getString("email");

                // Navigate based on user type
                switch (userType) {
                    case "STUDENT":
                        // Check if student profile exists
                        if (isStudentProfileComplete(userId)) {
                            Main.showStudentDashboard(userId, username);
                        } else {
                            // Redirect to student profile completion
                            showError("Student profile not complete. Please contact administrator.");
                        }
                        break;
                    case "ADMIN":
                        Main.showAdminDashboard(userId, username);
                        break;
                }
            } else {
                showError("Invalid username, password, or user type!");
            }
        } catch (SQLException e) {
            showError("Database error: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            showError("System error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean isStudentProfileComplete(int userId) {
        String sql = "SELECT COUNT(*) FROM students WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    @FXML
    private void handleForgotPassword() {
        // Simple forgot password dialog
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Forgot Password");
        dialog.setHeaderText("Reset Your Password");
        dialog.setContentText("Enter your email address:");

        dialog.showAndWait().ifPresent(email -> {
            // In a real system, send password reset email
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Password Reset");
            alert.setHeaderText("Instructions Sent");
            alert.setContentText(
                    "If the email exists in our system, password reset instructions have been sent to " + email);
            alert.showAndWait();
        });
    }

    private void handleKeyPress(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            handleLogin();
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);

        // Clear error after 5 seconds
        Timeline timeline = new Timeline(new KeyFrame(
                Duration.seconds(5),
                e -> errorLabel.setVisible(false)));
        timeline.play();
    }
}