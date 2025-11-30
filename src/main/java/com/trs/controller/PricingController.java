package com.trs.controller;

import com.trs.dao.ExperienceTypeDAO;
import com.trs.dao.TicketPriceDAO;
import com.trs.model.ExperienceType;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class PricingController {

    @FXML
    private TextField basePriceField;

    @FXML
    private TableView<ExperienceType> experienceTable;

    @FXML
    private Label infoLabel;

    private TicketPriceDAO priceDAO;
    private ExperienceTypeDAO experienceDAO;

    public PricingController() {
        this.priceDAO = new TicketPriceDAO();
        this.experienceDAO = new ExperienceTypeDAO();
    }

    @FXML
    public void initialize() {
        loadBasePrice();
        loadExperienceTypes();
    }

    private void loadBasePrice() {
        double basePrice = priceDAO.getBasePrice();
        basePriceField.setText(String.format("%.2f", basePrice));
    }

    private void loadExperienceTypes() {
        List<ExperienceType> types = experienceDAO.getAllExperienceTypes();
        ObservableList<ExperienceType> observableTypes = FXCollections.observableArrayList(types);
        experienceTable.setItems(observableTypes);
        updateFinalPrices();
    }

    private void updateFinalPrices() {
        double basePrice = priceDAO.getBasePrice();

        TableColumn<ExperienceType, String> finalPriceCol = new TableColumn<>("Final Price");
        finalPriceCol.setPrefWidth(100);
        finalPriceCol.setCellValueFactory(cellData -> {
            double multiplier = cellData.getValue().getPriceMultiplier();
            double finalPrice = basePrice * multiplier;
            return new javafx.beans.property.SimpleStringProperty(String.format("$%.2f", finalPrice));
        });

        if (experienceTable.getColumns().size() > 2) {
            experienceTable.getColumns().set(2, finalPriceCol);
        } else {
            experienceTable.getColumns().add(finalPriceCol);
        }
    }

    @FXML
    private void handleUpdateBasePrice() {
        try {
            double newPrice = Double.parseDouble(basePriceField.getText());
            if (newPrice <= 0) {
                showAlert(Alert.AlertType.ERROR, "Invalid Price", "Price must be greater than 0.");
                return;
            }

            if (priceDAO.updateBasePrice(newPrice)) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Base price updated successfully!");
                updateFinalPrices();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to update base price.");
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid Input", "Please enter a valid number.");
        }
    }

    @FXML
    private void handleBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/resources/fxml/admin_dashboard.fxml"));
            Stage stage = (Stage) basePriceField.getScene().getWindow();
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
