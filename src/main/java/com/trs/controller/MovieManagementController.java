package com.trs.controller;

import com.trs.dao.MovieDAO;
import com.trs.model.Movie;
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
import javafx.util.Callback;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class MovieManagementController {

    @FXML
    private TableView<Movie> movieTable;

    private MovieDAO movieDAO;

    public MovieManagementController() {
        this.movieDAO = new MovieDAO();
    }

    @FXML
    public void initialize() {
        setupTableColumns();
        loadMovies();
    }

    private void setupTableColumns() {
        TableColumn<Movie, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setPrefWidth(150);

        Callback<TableColumn<Movie, Void>, TableCell<Movie, Void>> cellFactory = param -> new TableCell<>() {
            private final Button editBtn = new Button("Edit");
            private final Button deleteBtn = new Button("Delete");

            {
                editBtn.setOnAction(event -> {
                    Movie movie = getTableView().getItems().get(getIndex());
                    handleEditMovie(movie);
                });

                deleteBtn.setOnAction(event -> {
                    Movie movie = getTableView().getItems().get(getIndex());
                    handleDeleteMovie(movie);
                });

                editBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
                deleteBtn.setStyle("-fx-background-color: #F44336; -fx-text-fill: white;");
            }

            @Override
            public void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox buttons = new HBox(5, editBtn, deleteBtn);
                    buttons.setAlignment(Pos.CENTER);
                    setGraphic(buttons);
                }
            }
        };

        actionCol.setCellFactory(cellFactory);
        movieTable.getColumns().add(actionCol);
    }

    private void loadMovies() {
        List<Movie> movies = movieDAO.getAllMovies();
        ObservableList<Movie> observableMovies = FXCollections.observableArrayList(movies);
        movieTable.setItems(observableMovies);
    }

    @FXML
    private void handleAddMovie() {
        showMovieDialog(null);
    }

    @FXML
    private void handleRefresh() {
        loadMovies();
    }

    private void handleEditMovie(Movie movie) {
        showMovieDialog(movie);
    }

    private void handleDeleteMovie(Movie movie) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Movie");
        alert.setHeaderText("Delete " + movie.getTitle() + "?");
        alert.setContentText("This will also delete all schedules for this movie. Are you sure?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (movieDAO.deleteMovie(movie.getMovieId())) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Movie deleted successfully!");
                loadMovies();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete movie.");
            }
        }
    }

    private void showMovieDialog(Movie movie) {
        Dialog<Movie> dialog = new Dialog<>();
        dialog.setTitle(movie == null ? "Add Movie" : "Edit Movie");
        dialog.setHeaderText(movie == null ? "Enter movie details" : "Update movie details");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        TextField titleField = new TextField();
        titleField.setPromptText("Title");
        TextField genreField = new TextField();
        genreField.setPromptText("Genre");
        TextField durationField = new TextField();
        durationField.setPromptText("Duration (minutes)");
        TextField ratingField = new TextField();
        ratingField.setPromptText("Rating (e.g., PG-13)");
        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Description");
        descriptionArea.setPrefRowCount(3);

        if (movie != null) {
            titleField.setText(movie.getTitle());
            genreField.setText(movie.getGenre());
            durationField.setText(String.valueOf(movie.getDuration()));
            ratingField.setText(movie.getRating());
            descriptionArea.setText(movie.getDescription());
        }

        grid.add(new Label("Title:"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Genre:"), 0, 1);
        grid.add(genreField, 1, 1);
        grid.add(new Label("Duration:"), 0, 2);
        grid.add(durationField, 1, 2);
        grid.add(new Label("Rating:"), 0, 3);
        grid.add(ratingField, 1, 3);
        grid.add(new Label("Description:"), 0, 4);
        grid.add(descriptionArea, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    Movie m = movie != null ? movie : new Movie();
                    m.setTitle(titleField.getText());
                    m.setGenre(genreField.getText());
                    m.setDuration(Integer.parseInt(durationField.getText()));
                    m.setRating(ratingField.getText());
                    m.setDescription(descriptionArea.getText());
                    return m;
                } catch (NumberFormatException e) {
                    showAlert(Alert.AlertType.ERROR, "Invalid Input", "Duration must be a number.");
                    return null;
                }
            }
            return null;
        });

        Optional<Movie> result = dialog.showAndWait();
        result.ifPresent(m -> {
            boolean success;
            int movieId = -1;
            if (movie == null) {
                success = movieDAO.addMovie(m);
                if (success) {
                    // Get the newly added movie's ID
                    List<Movie> movies = movieDAO.getAllMovies();
                    for (Movie addedMovie : movies) {
                        if (addedMovie.getTitle().equals(m.getTitle())) {
                            movieId = addedMovie.getMovieId();
                            break;
                        }
                    }
                    // Auto-create a default schedule for the new movie
                    if (movieId != -1) {
                        createDefaultSchedule(movieId);
                    }
                }
            } else {
                success = movieDAO.updateMovie(m);
            }

            if (success) {
                showAlert(Alert.AlertType.INFORMATION, "Success",
                        movie == null ? "Movie added successfully with default schedule!"
                                : "Movie updated successfully!");
                loadMovies();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to save movie.");
            }
        });
    }

    private void createDefaultSchedule(int movieId) {
        try {
            com.trs.dao.ScheduleDAO scheduleDAO = new com.trs.dao.ScheduleDAO();
            com.trs.model.Schedule schedule = new com.trs.model.Schedule();
            schedule.setMovieId(movieId);
            schedule.setExperienceId(1); // Default to 2D
            schedule.setShowDate(java.sql.Date.valueOf(java.time.LocalDate.now().plusDays(1))); // Tomorrow
            schedule.setShowTime(java.sql.Time.valueOf("18:00:00")); // 6 PM
            schedule.setHallName("Hall A");
            scheduleDAO.createSchedule(schedule);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/resources/fxml/admin_dashboard.fxml"));
            Stage stage = (Stage) movieTable.getScene().getWindow();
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
