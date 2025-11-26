package com.trs.controller;

import com.trs.dao.UserDAO;
import com.trs.model.User;
import com.trs.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class ProfileController {

    @FXML
    private TextField nameField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField phoneField;

    @FXML
    private PasswordField currentPasswordField;

    @FXML
    private PasswordField newPasswordField;

    @FXML
    private PasswordField confirmPasswordField;

    private UserDAO userDAO;
    private User currentUser;

    public ProfileController() {
        this.userDAO = new UserDAO();
    }

    @FXML
    public void initialize() {
        currentUser = SessionManager.getInstance().getCurrentUser();
        if (currentUser != null) {
            nameField.setText(currentUser.getName());
            emailField.setText(currentUser.getEmail());
            phoneField.setText(currentUser.getPhone());
        }
    }

    @FXML
    private void handleUpdateProfile() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        // Validate basic fields
        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Name, email, and phone are required.");
            return;
        }

        // Update basic info
        currentUser.setName(name);
        currentUser.setEmail(email);
        currentUser.setPhone(phone);

        // Check if user wants to change password
        if (!currentPassword.isEmpty() || !newPassword.isEmpty() || !confirmPassword.isEmpty()) {
            // Validate current password
            if (!currentPassword.equals(currentUser.getPassword())) {
                showAlert(Alert.AlertType.ERROR, "Invalid Password", "Current password is incorrect.");
                return;
            }

            // Validate new password
            if (newPassword.isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Validation Error", "New password cannot be empty.");
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                showAlert(Alert.AlertType.ERROR, "Password Mismatch", "New passwords do not match.");
                return;
            }

            if (newPassword.length() < 6) {
                showAlert(Alert.AlertType.ERROR, "Weak Password", "Password must be at least 6 characters long.");
                return;
            }

            currentUser.setPassword(newPassword);
        }

        // Update in database
        if (userDAO.updateUser(currentUser)) {
            // Update session
            SessionManager.getInstance().setCurrentUser(currentUser);
            showAlert(Alert.AlertType.INFORMATION, "Success", "Profile updated successfully!");
            handleBackToDashboard();
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to update profile. Please try again.");
        }
    }

    @FXML
    private void handleBackToDashboard() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/resources/fxml/dashboard.fxml"));
            Stage stage = (Stage) nameField.getScene().getWindow();
            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle("Ticket Reservation System - Dashboard");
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
