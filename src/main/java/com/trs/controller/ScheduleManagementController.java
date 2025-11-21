package com.trs.controller;

import com.trs.dao.ExperienceTypeDAO;
import com.trs.dao.MovieDAO;
import com.trs.dao.ScheduleDAO;
import com.trs.model.ExperienceType;
import com.trs.model.Movie;
import com.trs.model.MovieSchedule;
import com.trs.model.Schedule;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public class ScheduleManagementController {

    @FXML
    private TableView<MovieSchedule> scheduleTable;

    private ScheduleDAO scheduleDAO;
    private MovieDAO movieDAO;
    private ExperienceTypeDAO experienceDAO;

    public ScheduleManagementController() {
        this.scheduleDAO = new ScheduleDAO();
        this.movieDAO = new MovieDAO();
        this.experienceDAO = new ExperienceTypeDAO();
    }

    @FXML
    public void initialize() {
        setupTableColumns();
        loadSchedules();
    }

    private void setupTableColumns() {
        TableColumn<MovieSchedule, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setPrefWidth(100);

        javafx.util.Callback<TableColumn<MovieSchedule, Void>, TableCell<MovieSchedule, Void>> cellFactory = param -> new TableCell<>() {
            private final Button editBtn = new Button("Edit");

            {
                editBtn.setOnAction(event -> {
                    MovieSchedule schedule = getTableView().getItems().get(getIndex());
                    handleEditSchedule(schedule);
                });

                editBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
            }

            @Override
            public void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox buttons = new HBox(5, editBtn);
                    buttons.setAlignment(Pos.CENTER);
                    setGraphic(buttons);
                }
            }
        };

        actionCol.setCellFactory(cellFactory);
        scheduleTable.getColumns().add(actionCol);
    }

    private void loadSchedules() {
        List<MovieSchedule> schedules = scheduleDAO.getAllSchedulesWithDetails();
        ObservableList<MovieSchedule> observableSchedules = FXCollections.observableArrayList(schedules);
        scheduleTable.setItems(observableSchedules);
    }

    @FXML
    private void handleAddSchedule() {
        showAlert(Alert.AlertType.INFORMATION, "Info",
                "Schedules are auto-created when movies are added.\nUse the Edit button to modify existing schedules.");
    }

    private void handleEditSchedule(MovieSchedule movieSchedule) {
        Dialog<Schedule> dialog = new Dialog<>();
        dialog.setTitle("Edit Schedule");
        dialog.setHeaderText("Update schedule for: " + movieSchedule.getMovieTitle());

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        // Experience Type dropdown
        ComboBox<ExperienceType> experienceCombo = new ComboBox<>();
        List<ExperienceType> experiences = experienceDAO.getAllExperienceTypes();
        experienceCombo.setItems(FXCollections.observableArrayList(experiences));
        for (ExperienceType exp : experiences) {
            if (exp.getExperienceId() == movieSchedule.getExperienceId()) {
                experienceCombo.setValue(exp);
                break;
            }
        }

        // Date picker
        DatePicker datePicker = new DatePicker();
        datePicker.setValue(movieSchedule.getShowDate().toLocalDate());

        // Time field
        TextField timeField = new TextField();
        timeField.setText(movieSchedule.getShowTime().toString());
        timeField.setPromptText("HH:MM:SS (e.g., 18:00:00)");

        // Hall field
        TextField hallField = new TextField();
        hallField.setText(movieSchedule.getHallName());
        hallField.setPromptText("Hall name");

        grid.add(new Label("Experience Type:"), 0, 0);
        grid.add(experienceCombo, 1, 0);
        grid.add(new Label("Show Date:"), 0, 1);
        grid.add(datePicker, 1, 1);
        grid.add(new Label("Show Time:"), 0, 2);
        grid.add(timeField, 1, 2);
        grid.add(new Label("Hall:"), 0, 3);
        grid.add(hallField, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    Schedule schedule = new Schedule();
                    schedule.setScheduleId(movieSchedule.getScheduleId());
                    schedule.setMovieId(movieSchedule.getMovieId());
                    schedule.setExperienceId(experienceCombo.getValue().getExperienceId());
                    schedule.setShowDate(Date.valueOf(datePicker.getValue()));
                    schedule.setShowTime(Time.valueOf(timeField.getText()));
                    schedule.setHallName(hallField.getText());
                    return schedule;
                } catch (Exception e) {
                    showAlert(Alert.AlertType.ERROR, "Invalid Input", "Please check your input format.");
                    return null;
                }
            }
            return null;
        });

        Optional<Schedule> result = dialog.showAndWait();
        result.ifPresent(schedule -> {
            if (scheduleDAO.updateSchedule(schedule)) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Schedule updated successfully!");
                loadSchedules();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to update schedule.");
            }
        });
    }

    @FXML
    private void handleRefresh() {
        loadSchedules();
    }

    @FXML
    private void handleBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/resources/fxml/admin_dashboard.fxml"));
            Stage stage = (Stage) scheduleTable.getScene().getWindow();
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
