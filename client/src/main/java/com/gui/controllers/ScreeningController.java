package com.gui.controllers;

import com.gui.enums.StagePath;
import com.gui.services.ScreeningService;
import com.gui.utils.AlertUtil;
import com.gui.utils.AppState;
import com.gui.utils.Formats;
import com.gui.utils.Loader;
import com.server.model.entities.Movie;
import com.server.model.entities.Screening;
import com.server.network.Response;
import com.server.serializer.Deserializer;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Афиша: список ближайших сеансов, поиск и сортировка. Клик по карточке открывает выбор мест.
 */
public class ScreeningController {
    private static final String CARD_STYLE = "-fx-background-color: #2d2d2d; -fx-background-radius: 10; "
            + "-fx-border-color: #6495ED; -fx-border-radius: 10;";
    private static final String CARD_HOVER_STYLE = "-fx-background-color: #34363a; -fx-background-radius: 10; "
            + "-fx-border-color: #7B68EE; -fx-border-radius: 10; -fx-border-width: 2;";

    @FXML private GridPane moviesGrid;
    @FXML private TextField searchField;
    @FXML private Button sortRatingButton;
    @FXML private Button backButton;

    private final ScreeningService screeningService = new ScreeningService();
    private List<Screening> allScreenings = List.of();
    private boolean sortByRating = false;

    @FXML
    public void initialize() {
        Response response = screeningService.getAll();
        if (response.isSuccess()) {
            allScreenings = new Deserializer().extractListData(response.getData(), Screening.class);
        } else {
            AlertUtil.error("Ошибка", "Не удалось загрузить сеансы: " + response.getMessage());
        }
        searchField.textProperty().addListener((obs, oldValue, newValue) -> refresh());
        sortRatingButton.setOnAction(event -> {
            sortByRating = !sortByRating;
            sortRatingButton.setText(sortByRating ? "Сортировать по времени" : "Сортировать по рейтингу");
            refresh();
        });
        refresh();
    }

    private void refresh() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        List<Screening> visible = new ArrayList<>(allScreenings.stream()
                .filter(s -> s.getMovie() != null)
                .filter(s -> query.isEmpty() || s.getMovie().getTitle().toLowerCase(Locale.ROOT).contains(query))
                .toList());

        Comparator<Screening> byTime = Comparator.comparing(Screening::getStartTime);
        if (sortByRating) {
            visible.sort(Comparator.comparing(
                    (Screening s) -> s.getMovie().getRating() == null ? BigDecimal.ZERO : s.getMovie().getRating(),
                    Comparator.reverseOrder()).thenComparing(byTime));
        } else {
            visible.sort(byTime);
        }
        render(visible);
    }

    private void render(List<Screening> screenings) {
        moviesGrid.getChildren().clear();
        if (screenings.isEmpty()) {
            Text empty = new Text("Нет доступных сеансов");
            empty.setStyle("-fx-fill: #cccccc; -fx-font-size: 16px;");
            moviesGrid.add(empty, 0, 0);
            return;
        }
        for (int i = 0; i < screenings.size(); i++) {
            moviesGrid.add(createCard(screenings.get(i)), i % 2, i / 2);
        }
    }

    private VBox createCard(Screening screening) {
        Movie movie = screening.getMovie();
        VBox box = new VBox(6);
        box.setPadding(new Insets(12));
        box.setPrefWidth(215);
        box.setStyle(CARD_STYLE);
        box.setCursor(Cursor.HAND);
        box.setOnMouseEntered(e -> box.setStyle(CARD_HOVER_STYLE));
        box.setOnMouseExited(e -> box.setStyle(CARD_STYLE));
        box.setOnMouseClicked(e -> openSeatSelection(screening));

        Text title = new Text(movie.getTitle());
        title.setWrappingWidth(200);
        title.setStyle("-fx-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        box.getChildren().addAll(
                title,
                info(movie.getReleaseYear() + " · " + movie.getDurationMinutes() + " мин"
                        + (movie.getRating() == null ? "" : " · ★ " + movie.getRating())),
                info("🕒 " + Formats.dateTime(screening.getStartTime())),
                info("💳 " + Formats.money(screening.getBasePrice())));
        return box;
    }

    private static Text info(String text) {
        Text t = new Text(text);
        t.setStyle("-fx-fill: #cccccc; -fx-font-size: 13px;");
        return t;
    }

    private void openSeatSelection(Screening screening) {
        AppState.setSelectedScreening(screening);
        Loader.loadScene(moviesGrid, StagePath.SEAT_SELECTION);
    }

    @FXML
    private void onBackClick() {
        Loader.goHome(backButton);
    }
}
