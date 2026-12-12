package com.gui.controllers;

import com.gui.services.TicketService;
import com.gui.utils.AlertUtil;
import com.gui.utils.Formats;
import com.gui.utils.Loader;
import com.server.model.entities.Ticket;
import com.server.network.Response;
import com.server.serializer.Deserializer;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.time.LocalDateTime;
import java.util.List;

public class UserBookingsController {
    @FXML private VBox ticketsContainer;
    @FXML private Button backButton;

    private final TicketService ticketService = new TicketService();

    @FXML
    public void initialize() {
        load();
    }

    private void load() {
        ticketsContainer.getChildren().clear();
        Response response = ticketService.myTickets();
        if (!response.isSuccess()) {
            AlertUtil.error("Ошибка", response.getMessage());
            return;
        }
        List<Ticket> tickets = new Deserializer().extractListData(response.getData(), Ticket.class);
        if (tickets.isEmpty()) {
            Text empty = new Text("У вас пока нет билетов");
            empty.setStyle("-fx-fill: #cccccc; -fx-font-size: 16px;");
            ticketsContainer.getChildren().add(empty);
            return;
        }
        tickets.forEach(t -> ticketsContainer.getChildren().add(card(t)));
    }

    private HBox card(Ticket ticket) {
        VBox info = new VBox(4);
        Text title = new Text(ticket.getScreening().getMovie().getTitle());
        title.setStyle("-fx-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        info.getChildren().addAll(
                title,
                line("🕒 " + Formats.dateTime(ticket.getScreening().getStartTime())),
                line("💺 Ряд " + ticket.getSeat().getRowNum() + ", место " + ticket.getSeat().getSeatNum()),
                line("💳 " + Formats.money(ticket.getFinalPrice())));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox card = new HBox(10, info, spacer);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(12));
        card.setPrefWidth(460);
        card.setStyle("-fx-background-color: #2d2d2d; -fx-background-radius: 10; "
                + "-fx-border-color: #6495ED; -fx-border-radius: 10;");

        boolean upcoming = ticket.getScreening().getStartTime().isAfter(LocalDateTime.now());
        if (upcoming) {
            Button cancel = new Button("Вернуть");
            cancel.getStyleClass().add("button-logout");
            cancel.setOnAction(e -> cancel(ticket));
            card.getChildren().add(cancel);
        } else {
            card.setOpacity(0.6);
        }
        return card;
    }

    private void cancel(Ticket ticket) {
        if (ButtonType.OK != AlertUtil.confirmation("Возврат билета", "Вернуть билет?")) {
            return;
        }
        Response response = ticketService.cancel(ticket.getId());
        if (response.isSuccess()) {
            load();
        } else {
            AlertUtil.error("Ошибка", response.getMessage());
        }
    }

    private static Text line(String text) {
        Text t = new Text(text);
        t.setStyle("-fx-fill: #cccccc; -fx-font-size: 13px;");
        return t;
    }

    @FXML
    private void onBackClick() {
        Loader.goHome(backButton);
    }
}
