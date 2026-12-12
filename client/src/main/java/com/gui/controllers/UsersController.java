package com.gui.controllers;

import com.gui.services.UserService;
import com.gui.utils.AlertUtil;
import com.gui.utils.Loader;
import com.server.model.entities.User;
import com.server.network.Response;
import com.server.network.ServerClient;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.util.List;
import java.util.Locale;

/**
 * Админ: список пользователей с поиском и удалением.
 */
public class UsersController {
    @FXML private GridPane usersGrid;
    @FXML private TextField searchField;
    @FXML private Button backButton;

    private final UserService userService = new UserService();
    private List<User> users = List.of();

    @FXML
    public void initialize() {
        searchField.textProperty().addListener((obs, o, n) -> render());
        load();
    }

    private void load() {
        Response response = userService.getAll();
        if (!response.isSuccess()) {
            AlertUtil.error("Ошибка", response.getMessage());
            return;
        }
        users = userService.getAll(response);
        render();
    }

    private void render() {
        String q = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        List<User> visible = users.stream().filter(u -> q.isEmpty() || matches(u, q)).toList();
        usersGrid.getChildren().clear();
        for (int i = 0; i < visible.size(); i++) {
            usersGrid.add(card(visible.get(i)), i % 2, i / 2);
        }
    }

    private static boolean matches(User user, String q) {
        String text = user.getUsername() + " " + (user.getPerson() == null ? ""
                : user.getPerson().getFirst_name() + " " + user.getPerson().getLast_name() + " " + user.getPerson().getEmail());
        return text.toLowerCase(Locale.ROOT).contains(q);
    }

    private VBox card(User user) {
        VBox box = new VBox(6);
        box.setPadding(new Insets(12));
        box.setPrefWidth(240);
        box.setStyle("-fx-background-color: #2d2d2d; -fx-background-radius: 10; "
                + "-fx-border-color: #6495ED; -fx-border-radius: 10;");

        Text name = new Text(user.getUsername());
        name.setStyle("-fx-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        box.getChildren().add(name);
        if (user.getPerson() != null) {
            box.getChildren().add(line(user.getPerson().getFirst_name() + " " + user.getPerson().getLast_name()));
            if (user.getPerson().getEmail() != null && !user.getPerson().getEmail().isBlank()) {
                box.getChildren().add(line(user.getPerson().getEmail()));
            }
        }
        box.getChildren().add(line("Роль: " + (user.getRole() == null ? "—" : user.getRole().getRole_name())));

        boolean isMe = user.getId().equals(ServerClient.getCurrentUser().getId());
        if (!isMe) {
            Button delete = new Button("Удалить");
            delete.getStyleClass().add("button-logout");
            delete.setOnAction(e -> delete(user));
            box.getChildren().add(delete);
        }
        return box;
    }

    private void delete(User user) {
        if (ButtonType.OK != AlertUtil.confirmation("Удаление",
                "Удалить пользователя " + user.getUsername() + " и все его билеты?")) {
            return;
        }
        Response response = userService.delete(user.getUsername());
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
