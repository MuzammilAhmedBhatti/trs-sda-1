package com.trs.controller;

import com.trs.service.AuthenticationService;
import com.trs.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    private AuthenticationService authService;

    public LoginController() {
        this.authService = new AuthenticationService();
    }

    @FXML
    private void handleLogin() {
        String email = emailField.getText();
        String password = passwordField.getText();

        User user = authService.login(email, password);
        if (user != null) {
            showAlert(Alert.AlertType.INFORMATION, "Login Successful", "Welcome " + user.getName());
            // Navigate to Dashboard
            try {
                // Determine dashboard based on role
                String fxmlFile = "/resources/fxml/dashboard.fxml";
                String title = "Ticket Reservation System - Dashboard";

                if ("ADMIN".equals(user.getRole())) {
                    fxmlFile = "/resources/fxml/admin_dashboard.fxml";
                    title = "Ticket Reservation System - Admin Dashboard";
                }

                Parent root = FXMLLoader.load(getClass().getResource(fxmlFile));
                Stage stage = (Stage) emailField.getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle(title);
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            showAlert(Alert.AlertType.ERROR, "Login Failed", "Invalid email or password.");
        }
    }

    @FXML
    private void handleRegisterLink() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/resources/fxml/register.fxml"));
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Ticket Reservation System - Register");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleForgotPassword() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/resources/fxml/forgot_password.fxml"));
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Ticket Reservation System - Reset Password");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
