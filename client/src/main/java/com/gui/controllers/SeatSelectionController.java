package com.gui.controllers;

import com.gui.enums.StagePath;
import com.gui.services.TicketService;
import com.gui.utils.AlertUtil;
import com.gui.utils.AppState;
import com.gui.utils.Formats;
import com.gui.utils.Loader;
import com.server.dto.SeatMap;
import com.server.model.entities.Screening;
import com.server.model.entities.Seat;
import com.server.network.Response;
import com.server.serializer.Deserializer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.HPos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Схема зала: свободные места можно выбрать, занятые отмечены красным.
 */
public class SeatSelectionController {
    @FXML private Text movieTitleText;
    @FXML private Text screeningInfoText;
    @FXML private Text totalText;
    @FXML private GridPane seatsGrid;
    @FXML private Button backButton;
    @FXML private Button bookButton;

    private final TicketService ticketService = new TicketService();
    private final List<ToggleButton> seatButtons = new ArrayList<>();
    private Screening screening;

    @FXML
    public void initialize() {
        screening = AppState.getSelectedScreening();
        if (screening == null) {
            Platform.runLater(() -> Loader.loadScene(backButton, StagePath.SESSIONS));
            return;
        }
        movieTitleText.setText(screening.getMovie().getTitle());
        screeningInfoText.setText(Formats.dateTime(screening.getStartTime())
                + " · " + Formats.money(screening.getBasePrice()) + " за место");
        loadSeats();
    }

    private void loadSeats() {
        Response response = ticketService.seatMap(screening.getId());
        if (!response.isSuccess()) {
            AlertUtil.error("Ошибка", response.getMessage());
            return;
        }
        SeatMap map = new Deserializer().extractData(response.getData(), SeatMap.class);
        Set<Integer> taken = new HashSet<>(map.getTakenSeatIds());

        seatsGrid.getChildren().clear();
        seatButtons.clear();
        Set<Integer> rows = new HashSet<>();
        for (Seat seat : map.getSeats()) {
            if (rows.add(seat.getRowNum())) {
                Text rowLabel = new Text(String.valueOf(seat.getRowNum()));
                rowLabel.setStyle("-fx-fill: #888888; -fx-font-size: 12px;");
                seatsGrid.add(rowLabel, 0, seat.getRowNum());
                GridPane.setHalignment(rowLabel, HPos.CENTER);
            }
            ToggleButton button = new ToggleButton();
            button.getStyleClass().add("seat-button");
            button.setUserData(seat);
            button.setTooltip(new Tooltip("Ряд " + seat.getRowNum() + ", место " + seat.getSeatNum()));
            if (taken.contains(seat.getId())) {
                button.getStyleClass().add("taken");
                button.setDisable(true);
            }
            button.selectedProperty().addListener((obs, was, is) -> updateTotal());
            seatButtons.add(button);
            seatsGrid.add(button, seat.getSeatNum(), seat.getRowNum());
        }
        updateTotal();
    }

    private List<Seat> selectedSeats() {
        return seatButtons.stream()
                .filter(ToggleButton::isSelected)
                .map(b -> (Seat) b.getUserData())
                .toList();
    }

    private void updateTotal() {
        int count = selectedSeats().size();
        BigDecimal total = screening.getBasePrice().multiply(BigDecimal.valueOf(count));
        totalText.setText(count == 0 ? "Выберите места" : "Выбрано мест: " + count + " · Итого " + Formats.money(total));
        bookButton.setDisable(count == 0);
    }

    @FXML
    private void onBookClick() {
        List<Seat> seats = selectedSeats();
        if (seats.isEmpty()) {
            return;
        }
        String list = String.join(", ", seats.stream()
                .map(s -> "ряд " + s.getRowNum() + " место " + s.getSeatNum()).toList());
        if (ButtonType.OK != AlertUtil.confirmation("Покупка билетов", "Купить: " + list + "?")) {
            return;
        }
        Response response = ticketService.buy(screening.getId(), seats.stream().map(Seat::getId).toList());
        if (response.isSuccess()) {
            AlertUtil.info("Готово", "Билеты куплены. Их можно найти в разделе «Мои билеты».");
            Loader.loadScene(bookButton, StagePath.USER_BOOKINGS);
        } else {
            AlertUtil.error("Не получилось", response.getMessage());
            loadSeats();
        }
    }

    @FXML
    private void onBackClick() {
        Loader.loadScene(backButton, StagePath.SESSIONS);
    }
}
