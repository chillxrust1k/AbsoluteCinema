package com.gui.controllers;

import com.gui.enums.StagePath;
import com.gui.services.UserService;
import com.gui.utils.AlertUtil;
import com.gui.utils.Loader;
import com.server.network.Response;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML
    private Button loginButton;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button regButton;

    @FXML
    private TextField usernameField;

    private final UserService userService = new UserService();

    @FXML
    void onLoginButton(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            AlertUtil.error("Ошибка входа", "Введите имя пользователя и пароль.");
            return;
        }

        Response response = userService.login(username, password);
        if (response.isSuccess()) {
            Loader.goHome(loginButton);
        } else {
            AlertUtil.error("Ошибка входа", response.getMessage());
        }
    }

    @FXML
    void onRegButton(ActionEvent event) {
        Loader.loadScene(regButton, StagePath.REGISTRATION);
    }
}
