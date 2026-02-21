package edu.hu.cafeteria;

import edu.hu.cafeteria.controller.StudentDashboardController;
import edu.hu.cafeteria.util.DBConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        primaryStage.setTitle("Smart Cafeteria System - Hawassa University");

        // Add application icon
        try {
            primaryStage.getIcons()
                    .add(new javafx.scene.image.Image(getClass().getResourceAsStream("/images/cafeteria_logo.png")));
        } catch (Exception e) {
            System.err.println("Could not load application icon: " + e.getMessage());
        }

        // Initialize database
        DBConnection.getConnection();

        // Show login screen
        showLoginScreen();

        primaryStage.show();
    }

    public static void showLoginScreen() {
        try {
            Parent root = FXMLLoader.load(Main.class.getResource("/view/login.fxml"));
            Scene scene = new Scene(root, 500, 600);
            primaryStage.setScene(scene);
            primaryStage.setResizable(true);
            primaryStage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void showStudentDashboard(int userId, String username) {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/view/student_dashboard.fxml"));
            Parent root = loader.load();

            StudentDashboardController controller = loader.getController();
            controller.initializeStudentData(userId, username);

            Scene scene = new Scene(root, 900, 600);
            primaryStage.setScene(scene);
            primaryStage.setResizable(true);
            primaryStage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
            showLoadingError("Student Dashboard");
        }
    }

    public static void showAdminDashboard(int userId, String username) {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/view/admin_panel.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root, 900, 600);
            primaryStage.setScene(scene);
            primaryStage.setResizable(true);
            primaryStage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
            showLoadingError("Admin Dashboard");
        }
    }

    private static void showLoadingError(String viewName) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle("Loading Error");
        alert.setHeaderText("Failed to load " + viewName);
        alert.setContentText(
                "The application encountered an error while trying to display this view. Please check your system logs or contact support.");
        alert.showAndWait();
    }

    @Override
    public void stop() {
        DBConnection.closeConnection();
    }

    public static void main(String[] args) {
        launch(args);
    }
}