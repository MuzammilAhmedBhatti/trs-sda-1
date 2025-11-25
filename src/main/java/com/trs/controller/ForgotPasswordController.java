package com.trs.controller;

import com.trs.dao.UserDAO;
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

public class ForgotPasswordController {

    @FXML
    private TextField phoneField;

    @FXML
    private PasswordField newPasswordField;

    @FXML
    private PasswordField confirmPasswordField;

    private UserDAO userDAO;

    public ForgotPasswordController() {
        this.userDAO = new UserDAO();
    }

    @FXML
    private void handleVerifyPhone() {
        String phone = phoneField.getText().trim();

        if (phone.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Please enter your phone number.");
            return;
        }

        User user = userDAO.findUserByPhone(phone);
        if (user != null) {
            showAlert(Alert.AlertType.INFORMATION, "Phone Verified",
                    "Phone number verified! Please enter your new password.");
            // Enable password fields
            newPasswordField.setDisable(false);
            confirmPasswordField.setDisable(false);
        } else {
            showAlert(Alert.AlertType.ERROR, "Not Found", "No account found with this phone number.");
        }
    }

    @FXML
    private void handleResetPassword() {
        String phone = phoneField.getText().trim();
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (phone.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Please fill in all fields.");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            showAlert(Alert.AlertType.ERROR, "Password Mismatch", "Passwords do not match.");
            return;
        }

        if (newPassword.length() < 6) {
            showAlert(Alert.AlertType.ERROR, "Weak Password", "Password must be at least 6 characters long.");
            return;
        }

        boolean success = userDAO.resetPassword(phone, newPassword);
        if (success) {
            showAlert(Alert.AlertType.INFORMATION, "Success",
                    "Password reset successfully! You can now login with your new password.");
            handleBackToLogin();
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to reset password. Please try again.");
        }
    }

    @FXML
    private void handleBackToLogin() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/resources/fxml/login.fxml"));
            Stage stage = (Stage) phoneField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Ticket Reservation System - Login");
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
