package com.gui.controllers;

import com.gui.services.MovieService;
import com.gui.services.ScreeningService;
import com.gui.utils.AlertUtil;
import com.gui.utils.Formats;
import com.gui.utils.Loader;
import com.server.model.entities.Movie;
import com.server.model.entities.Screening;
import com.server.network.Response;
import com.server.serializer.Deserializer;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;

/**
 * Админ: расписание сеансов.
 */
public class AdminScreeningsController {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    @FXML private TableView<Screening> screeningsTable;
    @FXML private TableColumn<Screening, String> movieColumn;
    @FXML private TableColumn<Screening, String> timeColumn;
    @FXML private TableColumn<Screening, String> priceColumn;
    @FXML private ComboBox<Movie> movieBox;
    @FXML private DatePicker datePicker;
    @FXML private TextField timeField;
    @FXML private TextField priceField;
    @FXML private Button saveButton;
    @FXML private Button deleteButton;
    @FXML private Button backButton;

    private final ScreeningService screeningService = new ScreeningService();
    private final MovieService movieService = new MovieService();
    private final Deserializer deserializer = new Deserializer();
    private Screening editing;

    @FXML
    public void initialize() {
        movieColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMovie().getTitle()));
        timeColumn.setCellValueFactory(c -> new SimpleStringProperty(Formats.dateTime(c.getValue().getStartTime())));
        priceColumn.setCellValueFactory(c -> new SimpleStringProperty(Formats.money(c.getValue().getBasePrice())));
        screeningsTable.getSelectionModel().selectedItemProperty().addListener((obs, o, s) -> edit(s));

        movieBox.setCellFactory(list -> new MovieCell());
        movieBox.setButtonCell(new MovieCell());

        Response movies = movieService.getAll();
        if (movies.isSuccess()) {
            movieBox.setItems(FXCollections.observableArrayList(
                    deserializer.extractListData(movies.getData(), Movie.class)));
        }
        load();
        onClear();
    }

    private void load() {
        Response response = screeningService.getAll();
        if (response.isSuccess()) {
            List<Screening> screenings = deserializer.extractListData(response.getData(), Screening.class);
            screeningsTable.setItems(FXCollections.observableArrayList(screenings));
        } else {
            AlertUtil.error("Ошибка", response.getMessage());
        }
    }

    private void edit(Screening screening) {
        editing = screening;
        if (screening == null) {
            return;
        }
        movieBox.getItems().stream()
                .filter(m -> Objects.equals(m.getId(), screening.getMovie().getId()))
                .findFirst()
                .ifPresent(movieBox::setValue);
        datePicker.setValue(screening.getStartTime().toLocalDate());
        timeField.setText(screening.getStartTime().toLocalTime().format(TIME));
        priceField.setText(screening.getBasePrice().toPlainString());
        saveButton.setText("Сохранить");
        deleteButton.setDisable(false);
    }

    @FXML
    private void onClear() {
        screeningsTable.getSelectionModel().clearSelection();
        editing = null;
        movieBox.setValue(null);
        datePicker.setValue(LocalDate.now().plusDays(1));
        timeField.setText("19:00");
        priceField.clear();
        saveButton.setText("Добавить");
        deleteButton.setDisable(true);
    }

    @FXML
    private void onSave() {
        if (movieBox.getValue() == null || datePicker.getValue() == null) {
            AlertUtil.error("Ошибка", "Выберите фильм и дату.");
            return;
        }
        Screening screening = new Screening();
        screening.setId(editing == null ? null : editing.getId());
        screening.setMovie(movieBox.getValue());
        try {
            screening.setStartTime(datePicker.getValue().atTime(LocalTime.parse(timeField.getText().trim(), TIME)));
            screening.setBasePrice(new BigDecimal(priceField.getText().trim().replace(',', '.')));
        } catch (DateTimeParseException | NumberFormatException e) {
            AlertUtil.error("Ошибка", "Время в формате ЧЧ:ММ, цена числом.");
            return;
        }
        Response response = screeningService.save(screening);
        if (response.isSuccess()) {
            load();
            onClear();
        } else {
            AlertUtil.error("Ошибка", response.getMessage());
        }
    }

    @FXML
    private void onDelete() {
        if (editing == null || ButtonType.OK != AlertUtil.confirmation("Удаление", "Удалить выбранный сеанс?")) {
            return;
        }
        Response response = screeningService.delete(editing);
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

    private static class MovieCell extends ListCell<Movie> {
        @Override
        protected void updateItem(Movie movie, boolean empty) {
            super.updateItem(movie, empty);
            setText(empty || movie == null ? null : movie.getTitle() + " (" + movie.getReleaseYear() + ")");
        }
    }
}
