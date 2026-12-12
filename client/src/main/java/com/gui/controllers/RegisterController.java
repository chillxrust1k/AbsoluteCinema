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

import java.util.regex.Pattern;

public class RegisterController {
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final int MIN_PASSWORD_LENGTH = 6;

    private final UserService userService = new UserService();

    @FXML private Button backButton;
    @FXML private Button registerButton;
    @FXML private TextField usernameField;
    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;

    @FXML
    void onBackButton(ActionEvent event) {
        Loader.loadScene(backButton, StagePath.LOGIN);
    }

    @FXML
    void onRegisterButton(ActionEvent event) {
        String username = usernameField.getText().trim();
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || firstName.isEmpty() || lastName.isEmpty() || password.isEmpty()) {
            AlertUtil.error("Ошибка регистрации", "Заполните логин, имя, фамилию и пароль.");
            return;
        }
        if (!email.isEmpty() && !EMAIL.matcher(email).matches()) {
            AlertUtil.error("Ошибка регистрации", "Некорректный адрес почты.");
            return;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            AlertUtil.error("Ошибка регистрации", "Пароль должен быть не короче " + MIN_PASSWORD_LENGTH + " символов.");
            return;
        }
        if (!password.equals(confirmPasswordField.getText())) {
            AlertUtil.error("Ошибка регистрации", "Пароли не совпадают.");
            return;
        }

        Response response = userService.register(username, password, firstName, lastName, email);
        if (response.isSuccess()) {
            AlertUtil.info("Готово", "Вы успешно зарегистрировались.");
            Loader.goHome(registerButton);
        } else {
            AlertUtil.error("Ошибка регистрации", response.getMessage());
        }
    }
}
