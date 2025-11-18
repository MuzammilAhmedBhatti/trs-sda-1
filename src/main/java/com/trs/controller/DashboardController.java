package com.trs.controller;

import com.trs.dao.ExperienceTypeDAO;
import com.trs.dao.ScheduleDAO;
import com.trs.model.ExperienceType;
import com.trs.model.MovieSchedule;
import com.trs.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Date;
import java.util.List;

public class DashboardController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private TextField movieNameField;

    @FXML
    private DatePicker datePicker;

    @FXML
    private ComboBox<ExperienceType> experienceComboBox;

    @FXML
    private CheckBox availableOnlyCheckBox;

    @FXML
    private ListView<MovieSchedule> scheduleListView;

    private ScheduleDAO scheduleDAO;
    private ExperienceTypeDAO experienceTypeDAO;

    public DashboardController() {
        this.scheduleDAO = new ScheduleDAO();
        this.experienceTypeDAO = new ExperienceTypeDAO();
    }

    @FXML
    public void initialize() {
        if (SessionManager.getInstance().isLoggedIn()) {
            welcomeLabel.setText("Welcome, " + SessionManager.getInstance().getCurrentUser().getName());
        }

        // Populate experience types
        List<ExperienceType> experienceTypes = experienceTypeDAO.getAllExperienceTypes();
        ObservableList<ExperienceType> observableExperiences = FXCollections.observableArrayList(experienceTypes);
        experienceComboBox.setItems(observableExperiences);

        // Custom cell factory to display date in schedule list
        scheduleListView.setCellFactory(param -> new ListCell<MovieSchedule>() {
            @Override
            protected void updateItem(MovieSchedule schedule, boolean empty) {
                super.updateItem(schedule, empty);
                if (empty || schedule == null) {
                    setText(null);
                } else {
                    setText(String.format("%s - %s (%s) | Date: %s | Time: %s | Hall: %s",
                            schedule.getMovieTitle(),
                            schedule.getExperienceName(),
                            schedule.getGenre(),
                            schedule.getShowDate(),
                            schedule.getShowTime(),
                            schedule.getHallName()));
                }
            }
        });

        // Load all schedules initially
        loadSchedules();
    }

    private void loadSchedules() {
        List<MovieSchedule> schedules = scheduleDAO.searchMovieSchedules(null, null, null, null, false);
        ObservableList<MovieSchedule> observableSchedules = FXCollections.observableArrayList(schedules);
        scheduleListView.setItems(observableSchedules);
    }

    @FXML
    private void handleSearch() {
        Date date = null;
        if (datePicker.getValue() != null) {
            date = Date.valueOf(datePicker.getValue());
        }

        String movieName = movieNameField.getText();
        if (movieName != null && movieName.trim().isEmpty()) {
            movieName = null;
        }

        Integer experienceId = null;
        ExperienceType selectedExperience = experienceComboBox.getValue();
        if (selectedExperience != null) {
            experienceId = selectedExperience.getExperienceId();
        }

        boolean onlyAvailable = availableOnlyCheckBox.isSelected();

        List<MovieSchedule> schedules = scheduleDAO.searchMovieSchedules(
                date, null, movieName, experienceId, onlyAvailable);
        ObservableList<MovieSchedule> observableSchedules = FXCollections.observableArrayList(schedules);
        scheduleListView.setItems(observableSchedules);

        if (schedules.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "No Results", "No showtimes found matching your criteria.");
        }
    }

    @FXML
    private void handleClearFilters() {
        movieNameField.clear();
        datePicker.setValue(null);
        experienceComboBox.setValue(null);
        availableOnlyCheckBox.setSelected(false);
        loadSchedules();
    }

    @FXML
    private void handleBookTicket() {
        MovieSchedule selectedSchedule = scheduleListView.getSelectionModel().getSelectedItem();
        if (selectedSchedule != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/resources/fxml/seat_selection.fxml"));
                Parent root = loader.load();

                SeatSelectionController controller = loader.getController();

                // Create a Movie object from the schedule
                com.trs.model.Movie movie = new com.trs.model.Movie();
                movie.setMovieId(selectedSchedule.getMovieId());
                movie.setTitle(selectedSchedule.getMovieTitle());
                movie.setGenre(selectedSchedule.getGenre());
                movie.setDuration(selectedSchedule.getDuration());
                movie.setRating(selectedSchedule.getRating());

                controller.setMovieAndSchedule(movie, selectedSchedule.getScheduleId());

                Stage stage = (Stage) welcomeLabel.getScene().getWindow();
                stage.setScene(new Scene(root, 800, 600));
                stage.setTitle("Ticket Reservation System - Seat Selection");
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a showtime first.");
        }
    }

    @FXML
    private void handleMyProfile() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/resources/fxml/profile.fxml"));
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(new Scene(root, 600, 700));
            stage.setTitle("Ticket Reservation System - My Profile");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleMyBookings() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/resources/fxml/booking_history.fxml"));
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("Ticket Reservation System - My Booking History");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleHelp() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/resources/fxml/customer_support.fxml"));
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 700));
            stage.setTitle("Ticket Reservation System - Customer Support");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogout() {
        SessionManager.getInstance().clearSession();
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/resources/fxml/login.fxml"));
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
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
