package com.trs.controller;

import com.trs.dao.PolicyDAO;
import com.trs.model.Policy;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public class CustomerSupportController {

    @FXML
    private Label titleLabel;

    @FXML
    private Label cancellationPolicyLabel;

    @FXML
    private Label refundPolicyLabel;

    private PolicyDAO policyDAO;

    public CustomerSupportController() {
        this.policyDAO = new PolicyDAO();
    }

    @FXML
    public void initialize() {
        loadPolicies();
    }

    private void loadPolicies() {
        Policy cancellationPolicy = policyDAO.getPolicyByType("CANCELLATION");
        if (cancellationPolicy != null) {
            cancellationPolicyLabel.setText(cancellationPolicy.getPolicyText());
        } else {
            cancellationPolicyLabel.setText("No cancellation policy set.");
        }

        Policy refundPolicy = policyDAO.getPolicyByType("REFUND");
        if (refundPolicy != null) {
            refundPolicyLabel.setText(refundPolicy.getPolicyText());
        } else {
            refundPolicyLabel.setText("No refund policy set.");
        }
    }

    @FXML
    private void handleBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/resources/fxml/dashboard.fxml"));
            Stage stage = (Stage) titleLabel.getScene().getWindow();
            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle("Ticket Reservation System - Dashboard");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
