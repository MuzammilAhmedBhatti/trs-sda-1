package com.trs.controller;

import com.trs.dao.PromoCodeDAO;
import com.trs.model.PromoCode;
import com.trs.service.BookingService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class PaymentController {

    @FXML
    private RadioButton cardRadio;

    @FXML
    private RadioButton walletRadio;

    @FXML
    private RadioButton bankTransferRadio;

    @FXML
    private VBox cardDetailsBox;

    @FXML
    private VBox walletDetailsBox;

    @FXML
    private VBox bankDetailsBox;

    @FXML
    private TextField cardNumberField;

    @FXML
    private TextField cardHolderField;

    @FXML
    private TextField expiryField;

    @FXML
    private TextField cvvField;

    @FXML
    private TextField walletIdField;

    @FXML
    private TextField accountNumberField;

    @FXML
    private TextField bankNameField;

    @FXML
    private javafx.scene.control.Label totalAmountLabel;

    @FXML
    private TextField promoCodeField;

    @FXML
    private Label discountLabel;

    @FXML
    private Label finalAmountLabel;

    private int bookingId;
    private int scheduleId;
    private double totalAmount;
    private double discountedAmount;
    private List<String> selectedSeats;
    private BookingService bookingService;
    private PromoCodeDAO promoCodeDAO;
    private PromoCode appliedPromo;
    private ToggleGroup paymentMethodGroup;

    public PaymentController() {
        this.bookingService = new BookingService();
        this.promoCodeDAO = new PromoCodeDAO();
    }

    @FXML
    public void initialize() {
        paymentMethodGroup = new ToggleGroup();
        cardRadio.setToggleGroup(paymentMethodGroup);
        walletRadio.setToggleGroup(paymentMethodGroup);
        bankTransferRadio.setToggleGroup(paymentMethodGroup);

        // Set default selection
        cardRadio.setSelected(true);
        showCardDetails();

        // Add listeners to show/hide payment details
        cardRadio.setOnAction(e -> showCardDetails());
        walletRadio.setOnAction(e -> showWalletDetails());
        bankTransferRadio.setOnAction(e -> showBankDetails());
    }

    public void setBookingDetails(int bookingId, int scheduleId, double totalAmount, List<String> selectedSeats) {
        this.bookingId = bookingId;
        this.scheduleId = scheduleId;
        this.totalAmount = totalAmount;
        this.discountedAmount = totalAmount;
        this.selectedSeats = selectedSeats;
        if (totalAmountLabel != null) {
            totalAmountLabel.setText("Total Amount: $" + String.format("%.2f", totalAmount));
        }
    }

    @FXML
    private void handleApplyPromo() {
        String code = promoCodeField.getText();
        if (code == null || code.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Invalid Input", "Please enter a promo code.");
            return;
        }

        PromoCode promo = promoCodeDAO.validatePromoCode(code);
        if (promo != null) {
            appliedPromo = promo;
            double discount = totalAmount * (promo.getDiscountPercent() / 100.0);
            discountedAmount = totalAmount - discount;

            discountLabel.setText(String.format("Discount Applied: %.0f%% OFF (-$%.2f)",
                    promo.getDiscountPercent(), discount));
            finalAmountLabel.setText(String.format("Final Amount: $%.2f", discountedAmount));

            showAlert(Alert.AlertType.INFORMATION, "Success",
                    String.format("Promo code '%s' applied! You save $%.2f", promo.getCode(), discount));
        } else {
            showAlert(Alert.AlertType.ERROR, "Invalid Promo Code",
                    "The promo code you entered is invalid or expired.");
            discountLabel.setText("");
            finalAmountLabel.setText("");
            appliedPromo = null;
            discountedAmount = totalAmount;
        }
    }

    private void showCardDetails() {
        cardDetailsBox.setVisible(true);
        cardDetailsBox.setManaged(true);
        walletDetailsBox.setVisible(false);
        walletDetailsBox.setManaged(false);
        bankDetailsBox.setVisible(false);
        bankDetailsBox.setManaged(false);
    }

    private void showWalletDetails() {
        cardDetailsBox.setVisible(false);
        cardDetailsBox.setManaged(false);
        walletDetailsBox.setVisible(true);
        walletDetailsBox.setManaged(true);
        bankDetailsBox.setVisible(false);
        bankDetailsBox.setManaged(false);
    }

    private void showBankDetails() {
        cardDetailsBox.setVisible(false);
        cardDetailsBox.setManaged(false);
        walletDetailsBox.setVisible(false);
        walletDetailsBox.setManaged(false);
        bankDetailsBox.setVisible(true);
        bankDetailsBox.setManaged(true);
    }

    @FXML
    private void handlePayNow() {
        String paymentMethod = "";
        boolean isValid = false;

        if (cardRadio.isSelected()) {
            paymentMethod = "CARD";
            isValid = validateCardDetails();
        } else if (walletRadio.isSelected()) {
            paymentMethod = "WALLET";
            isValid = validateWalletDetails();
        } else if (bankTransferRadio.isSelected()) {
            paymentMethod = "BANK_TRANSFER";
            isValid = validateBankDetails();
        }

        if (!isValid) {
            return;
        }

        // Process payment and reserve seats
        boolean paymentSuccess = bookingService.completeBooking(bookingId, scheduleId, selectedSeats, discountedAmount,
                paymentMethod);
        if (paymentSuccess) {
            String message = "Your booking has been confirmed!\n" +
                    "Booking ID: " + bookingId + "\n" +
                    "Seats: " + String.join(", ", selectedSeats) + "\n";

            if (appliedPromo != null) {
                message += String.format("Original Amount: $%.2f\n", totalAmount);
                message += String.format("Discount: %.0f%% OFF\n", appliedPromo.getDiscountPercent());
            }
            message += String.format("Amount Paid: $%.2f", discountedAmount);

            showAlert(Alert.AlertType.INFORMATION, "Payment Successful", message);
            navigateToDashboard();
        } else {
            showAlert(Alert.AlertType.ERROR, "Payment Failed", "Could not process payment. Please try again.");
        }
    }

    private boolean validateCardDetails() {
        if (cardNumberField.getText().trim().isEmpty() ||
                cardHolderField.getText().trim().isEmpty() ||
                expiryField.getText().trim().isEmpty() ||
                cvvField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Please fill in all card details.");
            return false;
        }
        return true;
    }

    private boolean validateWalletDetails() {
        if (walletIdField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Please enter your wallet ID.");
            return false;
        }
        return true;
    }

    private boolean validateBankDetails() {
        if (accountNumberField.getText().trim().isEmpty() ||
                bankNameField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Please fill in all bank transfer details.");
            return false;
        }
        return true;
    }

    @FXML
    private void handleCancel() {
        navigateToDashboard();
    }

    private void navigateToDashboard() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/resources/fxml/dashboard.fxml"));
            Stage stage = (Stage) cardRadio.getScene().getWindow();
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
