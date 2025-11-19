package com.trs.controller;

import com.trs.dao.SeatDAO;
import com.trs.model.Movie;
import com.trs.service.BookingService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class SeatSelectionController {

    @FXML
    private Label movieTitleLabel;

    @FXML
    private Label selectedSeatsLabel;

    @FXML
    private Label totalPriceLabel;

    @FXML
    private GridPane seatGrid;

    private Movie movie;
    private int scheduleId;
    private List<String> selectedSeats = new ArrayList<>();
    private double pricePerSeat = 10.0; // Will be calculated based on experience type
    private BookingService bookingService;
    private SeatDAO seatDAO;
    private com.trs.dao.ScheduleDAO scheduleDAO;
    private com.trs.dao.TicketPriceDAO priceDAO;

    public SeatSelectionController() {
        this.bookingService = new BookingService();
        this.seatDAO = new SeatDAO();
        this.scheduleDAO = new com.trs.dao.ScheduleDAO();
        this.priceDAO = new com.trs.dao.TicketPriceDAO();
    }

    public void setMovieAndSchedule(Movie movie, int scheduleId) {
        this.movie = movie;
        this.scheduleId = scheduleId;

        // Calculate price based on schedule's experience type
        com.trs.model.Schedule schedule = scheduleDAO.getScheduleById(scheduleId);
        if (schedule != null) {
            this.pricePerSeat = priceDAO.calculatePrice(schedule.getExperienceId());
        }

        if (movieTitleLabel != null) {
            movieTitleLabel.setText("Select Seats for: " + movie.getTitle());
        }
        // Load seats after scheduleId is set
        createSeatLayout();
        updateSelectedSeatsDisplay();
    }

    @FXML
    public void initialize() {
        // Initialize will be called first, but we'll create seats in
        // setMovieAndSchedule
        // after scheduleId is set
    }

    private void createSeatLayout() {
        // Clear existing seats
        seatGrid.getChildren().clear();

        // Fetch seat availability from database for this specific schedule
        java.util.Map<String, Boolean> seatAvailability = seatDAO.getSeatAvailability(scheduleId);

        // If no seats exist, create them
        if (seatAvailability.isEmpty()) {
            seatDAO.createSeatsForSchedule(scheduleId);
            seatAvailability = seatDAO.getSeatAvailability(scheduleId);
        }

        // Create a 8x10 seat grid (8 rows, 10 seats per row)
        int rows = 8;
        int seatsPerRow = 10;

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < seatsPerRow; col++) {
                String seatNumber = (char) ('A' + row) + String.valueOf(col + 1);
                boolean isAvailable = seatAvailability.getOrDefault(seatNumber, true);
                Button seatButton = createSeatButton(seatNumber, isAvailable);
                seatGrid.add(seatButton, col, row);
            }
        }
    }

    private Button createSeatButton(String seatNumber, boolean isAvailable) {
        Button button = new Button(seatNumber);
        button.setPrefSize(50, 40);

        if (!isAvailable) {
            // Seat is already booked
            button.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white; -fx-font-weight: bold;");
            button.setDisable(true);
        } else {
            // Seat is available
            button.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");

            button.setOnAction(e -> {
                if (selectedSeats.contains(seatNumber)) {
                    // Deselect seat
                    selectedSeats.remove(seatNumber);
                    button.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
                } else {
                    // Select seat
                    selectedSeats.add(seatNumber);
                    button.setStyle("-fx-background-color: #FF5722; -fx-text-fill: white; -fx-font-weight: bold;");
                }
                updateSelectedSeatsDisplay();
            });
        }

        return button;
    }

    private void updateSelectedSeatsDisplay() {
        if (selectedSeatsLabel != null) {
            selectedSeatsLabel.setText(
                    "Selected Seats: " + (selectedSeats.isEmpty() ? "None" : String.join(", ", selectedSeats)));
        }
        if (totalPriceLabel != null) {
            double total = selectedSeats.size() * pricePerSeat;
            totalPriceLabel.setText("Total Price: $" + String.format("%.2f", total));
        }
    }

    @FXML
    private void handleConfirmBooking() {
        if (selectedSeats.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "No Seats Selected", "Please select at least one seat.");
            return;
        }

        double totalAmount = selectedSeats.size() * pricePerSeat;

        int bookingId = bookingService.createBooking(scheduleId, totalAmount);
        if (bookingId != -1) {
            // Navigate to payment page
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/resources/fxml/payment.fxml"));
                Parent root = loader.load();

                PaymentController controller = loader.getController();
                controller.setBookingDetails(bookingId, scheduleId, totalAmount, selectedSeats);

                Stage stage = (Stage) movieTitleLabel.getScene().getWindow();
                stage.setScene(new Scene(root, 600, 700));
                stage.setTitle("Ticket Reservation System - Payment");
            } catch (IOException e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Error", "Could not load payment page.");
            }
        } else {
            showAlert(Alert.AlertType.ERROR, "Booking Failed", "Could not create booking.");
        }
    }

    @FXML
    private void handleBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/resources/fxml/dashboard.fxml"));
            Stage stage = (Stage) movieTitleLabel.getScene().getWindow();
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
