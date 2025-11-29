package com.trs.controller;

import com.trs.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class AdminController {

    @FXML
    private javafx.scene.control.Label welcomeLabel;

    @FXML
    public void initialize() {
        // Initialization if needed
    }

    @FXML
    private void handleManageMovies() {
        navigateTo("/resources/fxml/movie_management.fxml", "Movie Management", 900, 600);
    }

    @FXML
    private void handleManageSchedules() {
        navigateTo("/resources/fxml/schedule_management.fxml", "Schedule Management", 1000, 600);
    }

    @FXML
    private void handleManagePricing() {
        navigateTo("/resources/fxml/pricing_management.fxml", "Pricing Management", 700, 500);
    }

    @FXML
    private void handleViewReports() {
        navigateTo("/resources/fxml/reports.fxml", "Reports & Statistics", 900, 600);
    }

    @FXML
    private void handleManagePromoCodes() {
        navigateTo("/resources/fxml/promo_management.fxml", "Promo Code Management", 800, 600);
    }

    @FXML
    private void handleManagePolicies() {
        navigateTo("/resources/fxml/policy_management.fxml", "Policy Management", 700, 600);
    }

    @FXML
    private void handleManageSeatAvailability() {
        navigateTo("/resources/fxml/seat_availability.fxml", "Seat Availability Management", 900, 700);
    }

    @FXML
    private void handleLogout() {
        SessionManager.getInstance().clearSession();
        navigateTo("/resources/fxml/login.fxml", "Login", 600, 400);
    }

    private void navigateTo(String fxmlPath, String title, int width, int height) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage currentStage = (Stage) javafx.stage.Window.getWindows().stream()
                    .filter(javafx.stage.Window::isShowing)
                    .findFirst()
                    .orElse(null);
            if (currentStage != null) {
                currentStage.setScene(new Scene(root, width, height));
                currentStage.setTitle(title);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
