package com.gui.controllers;

import com.gui.services.MovieService;
import com.gui.utils.AlertUtil;
import com.gui.utils.Loader;
import com.server.model.entities.Movie;
import com.server.network.Response;
import com.server.serializer.Deserializer;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.math.BigDecimal;

/**
 * Админ: каталог фильмов (добавление, редактирование, удаление).
 */
public class AdminMoviesController {
    @FXML private TableView<Movie> moviesTable;
    @FXML private TableColumn<Movie, String> titleColumn;
    @FXML private TableColumn<Movie, Integer> yearColumn;
    @FXML private TableColumn<Movie, Integer> durationColumn;
    @FXML private TableColumn<Movie, String> ratingColumn;
    @FXML private TextField titleField;
    @FXML private TextField yearField;
    @FXML private TextField durationField;
    @FXML private TextField ratingField;
    @FXML private Button saveButton;
    @FXML private Button deleteButton;
    @FXML private Button backButton;

    private final MovieService movieService = new MovieService();
    private Movie editing;

    @FXML
    public void initialize() {
        titleColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        yearColumn.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getReleaseYear()));
        durationColumn.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDurationMinutes()));
        ratingColumn.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getRating() == null ? "—" : c.getValue().getRating().toPlainString()));
        moviesTable.getSelectionModel().selectedItemProperty().addListener((obs, o, movie) -> edit(movie));
        load();
        onClear();
    }

    private void load() {
        Response response = movieService.getAll();
        if (response.isSuccess()) {
            moviesTable.setItems(FXCollections.observableArrayList(
                    new Deserializer().extractListData(response.getData(), Movie.class)));
        } else {
            AlertUtil.error("Ошибка", response.getMessage());
        }
    }

    private void edit(Movie movie) {
        editing = movie;
        if (movie == null) {
            return;
        }
        titleField.setText(movie.getTitle());
        yearField.setText(String.valueOf(movie.getReleaseYear()));
        durationField.setText(String.valueOf(movie.getDurationMinutes()));
        ratingField.setText(movie.getRating() == null ? "" : movie.getRating().toPlainString());
        saveButton.setText("Сохранить");
        deleteButton.setDisable(false);
    }

    @FXML
    private void onClear() {
        moviesTable.getSelectionModel().clearSelection();
        editing = null;
        titleField.clear();
        yearField.clear();
        durationField.clear();
        ratingField.clear();
        saveButton.setText("Добавить");
        deleteButton.setDisable(true);
    }

    @FXML
    private void onSave() {
        Movie movie = new Movie();
        movie.setId(editing == null ? null : editing.getId());
        movie.setTitle(titleField.getText().trim());
        try {
            movie.setReleaseYear(Integer.parseInt(yearField.getText().trim()));
            movie.setDurationMinutes(Integer.parseInt(durationField.getText().trim()));
            String rating = ratingField.getText().trim().replace(',', '.');
            movie.setRating(rating.isEmpty() ? null : new BigDecimal(rating));
        } catch (NumberFormatException e) {
            AlertUtil.error("Ошибка", "Год, длительность и рейтинг должны быть числами.");
            return;
        }
        Response response = movieService.save(movie);
        if (response.isSuccess()) {
            load();
            onClear();
        } else {
            AlertUtil.error("Ошибка", response.getMessage());
        }
    }

    @FXML
    private void onDelete() {
        if (editing == null || ButtonType.OK != AlertUtil.confirmation("Удаление", "Удалить «" + editing.getTitle() + "»?")) {
            return;
        }
        Response response = movieService.delete(editing);
        if (response.isSuccess()) {
            load();
            onClear();
        } else {
            AlertUtil.error("Ошибка", response.getMessage());
        }
    }

    @FXML
    private void onBackClick() {
        Loader.goHome(backButton);
    }
}
