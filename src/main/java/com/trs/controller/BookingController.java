package com.trs.controller;

import com.trs.model.Movie;
import com.trs.service.BookingService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class BookingController {

    @FXML
    private Label movieTitleLabel;

    @FXML
    private TextField seatCountField;

    private Movie movie;
    private BookingService bookingService;

    public BookingController() {
        this.bookingService = new BookingService();
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
        movieTitleLabel.setText("Booking for: " + movie.getTitle());
    }

    @FXML
    private void handleConfirmBooking() {
        try {
            int seatCount = Integer.parseInt(seatCountField.getText());
            double pricePerTicket = 10.0; // Base price
            double totalAmount = seatCount * pricePerTicket;

            // Simplified booking process: assume schedule ID 1 for demo
            int scheduleId = 1;

            int bookingId = bookingService.createBooking(scheduleId, totalAmount);
            if (bookingId != -1) {
                // Process Payment (Mock)
                boolean paymentSuccess = bookingService.processPayment(bookingId, totalAmount, "CARD");
                if (paymentSuccess) {
                    showAlert(Alert.AlertType.INFORMATION, "Booking Successful", "Your booking ID is: " + bookingId);
                    handleBack();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Payment Failed", "Could not process payment.");
                }
            } else {
                showAlert(Alert.AlertType.ERROR, "Booking Failed", "Could not create booking.");
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid Input", "Please enter a valid number of seats.");
        }
    }

    @FXML
    private void handleBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/resources/fxml/dashboard.fxml"));
            Stage stage = (Stage) movieTitleLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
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
