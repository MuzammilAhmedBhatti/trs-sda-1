package com.trs.controller;

import com.trs.dao.PromoCodeDAO;
import com.trs.model.PromoCode;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class PromoCodeController {

    @FXML
    private TableView<PromoCode> promoTable;

    private PromoCodeDAO promoCodeDAO;

    public PromoCodeController() {
        this.promoCodeDAO = new PromoCodeDAO();
    }

    @FXML
    public void initialize() {
        loadPromoCodes();
    }

    private void loadPromoCodes() {
        List<PromoCode> promoCodes = promoCodeDAO.getAllPromoCodes();
        ObservableList<PromoCode> observablePromoCodes = FXCollections.observableArrayList(promoCodes);
        promoTable.setItems(observablePromoCodes);
    }

    @FXML
    private void handleAddPromoCode() {
        showPromoCodeDialog(null);
    }

    @FXML
    private void handleRefresh() {
        loadPromoCodes();
    }

    private void showPromoCodeDialog(PromoCode promoCode) {
        Dialog<PromoCode> dialog = new Dialog<>();
        dialog.setTitle(promoCode == null ? "Add Promo Code" : "Edit Promo Code");
        dialog.setHeaderText(promoCode == null ? "Create new promo code" : "Update promo code");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        TextField codeField = new TextField();
        codeField.setPromptText("Promo Code (e.g., SAVE20)");
        TextField discountField = new TextField();
        discountField.setPromptText("Discount Percent (e.g., 20)");
        CheckBox activeCheckBox = new CheckBox();
        activeCheckBox.setSelected(true);

        if (promoCode != null) {
            codeField.setText(promoCode.getCode());
            discountField.setText(String.valueOf(promoCode.getDiscountPercent()));
            activeCheckBox.setSelected(promoCode.isActive());
        }

        grid.add(new Label("Code:"), 0, 0);
        grid.add(codeField, 1, 0);
        grid.add(new Label("Discount %:"), 0, 1);
        grid.add(discountField, 1, 1);
        grid.add(new Label("Active:"), 0, 2);
        grid.add(activeCheckBox, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    PromoCode pc = promoCode != null ? promoCode : new PromoCode();
                    pc.setCode(codeField.getText().toUpperCase());
                    pc.setDiscountPercent(Double.parseDouble(discountField.getText()));
                    pc.setActive(activeCheckBox.isSelected());

                    if (pc.getDiscountPercent() <= 0 || pc.getDiscountPercent() > 100) {
                        showAlert(Alert.AlertType.ERROR, "Invalid Input", "Discount must be between 0 and 100.");
                        return null;
                    }
                    return pc;
                } catch (NumberFormatException e) {
                    showAlert(Alert.AlertType.ERROR, "Invalid Input", "Discount must be a valid number.");
                    return null;
                }
            }
            return null;
        });

        Optional<PromoCode> result = dialog.showAndWait();
        result.ifPresent(pc -> {
            boolean success;
            if (promoCode == null) {
                success = promoCodeDAO.createPromoCode(pc);
            } else {
                success = promoCodeDAO.updatePromoCode(pc);
            }

            if (success) {
                showAlert(Alert.AlertType.INFORMATION, "Success",
                        promoCode == null ? "Promo code created successfully!" : "Promo code updated successfully!");
                loadPromoCodes();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to save promo code. Code might already exist.");
            }
        });
    }

    @FXML
    private void handleBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/resources/fxml/admin_dashboard.fxml"));
            Stage stage = (Stage) promoTable.getScene().getWindow();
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
