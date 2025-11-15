package com.trs.controller;

import com.trs.dao.PolicyDAO;
import com.trs.model.Policy;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

import java.io.IOException;

public class PolicyManagementController {

    @FXML
    private TextArea cancellationPolicyText;

    @FXML
    private TextArea refundPolicyText;

    private PolicyDAO policyDAO;

    public PolicyManagementController() {
        this.policyDAO = new PolicyDAO();
    }

    @FXML
    public void initialize() {
        loadPolicies();
    }

    private void loadPolicies() {
        Policy cancellationPolicy = policyDAO.getPolicyByType("CANCELLATION");
        if (cancellationPolicy != null) {
            cancellationPolicyText.setText(cancellationPolicy.getPolicyText());
        }

        Policy refundPolicy = policyDAO.getPolicyByType("REFUND");
        if (refundPolicy != null) {
            refundPolicyText.setText(refundPolicy.getPolicyText());
        }
    }

    @FXML
    private void handleUpdateCancellation() {
        String text = cancellationPolicyText.getText();
        if (text == null || text.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Invalid Input", "Cancellation policy cannot be empty.");
            return;
        }

        if (policyDAO.updatePolicy("CANCELLATION", text)) {
            showAlert(Alert.AlertType.INFORMATION, "Success", "Cancellation policy updated successfully!");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to update cancellation policy.");
        }
    }

    @FXML
    private void handleUpdateRefund() {
        String text = refundPolicyText.getText();
        if (text == null || text.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Invalid Input", "Refund policy cannot be empty.");
            return;
        }

        if (policyDAO.updatePolicy("REFUND", text)) {
            showAlert(Alert.AlertType.INFORMATION, "Success", "Refund policy updated successfully!");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to update refund policy.");
        }
    }

    @FXML
    private void handleBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/resources/fxml/admin_dashboard.fxml"));
            Stage stage = (Stage) cancellationPolicyText.getScene().getWindow();
            stage.setScene(new Scene(root, 600, 500));
            stage.setTitle("Admin Dashboard");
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
