package com.gui.controllers;

import com.gui.services.UserService;
import com.gui.utils.AlertUtil;
import com.gui.utils.Loader;
import com.server.model.entities.Person;
import com.server.model.entities.User;
import com.server.network.Response;
import com.server.network.ServerClient;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class ProfileController {
    private final UserService userService = new UserService();
    private boolean isEditing = false;

    @FXML
    private Label usernameLabel, firstNameLabel, lastNameLabel, emailLabel, passwordLabel;

    @FXML
    private TextField usernameField, firstNameField, lastNameField, emailField, passwordField;

    @FXML
    private Button backButton, editButton;

    @FXML
    public void initialize() {
        User user = ServerClient.getCurrentUser();
        if (user == null) {
            Platform.runLater(() -> Loader.logout(backButton));
            return;
        }
        showUser(user);
    }

    private void showUser(User user) {
        usernameLabel.setText("Имя пользователя: " + user.getUsername());
        passwordLabel.setText("Пароль: ••••••");
        Person person = user.getPerson();
        if (person != null) {
            firstNameLabel.setText("Имя: " + nullToEmpty(person.getFirst_name()));
            lastNameLabel.setText("Фамилия: " + nullToEmpty(person.getLast_name()));
            emailLabel.setText("Почта: " + nullToEmpty(person.getEmail()));
        }
    }

    @FXML
    void onBackButton(ActionEvent event) {
        Loader.goHome(backButton);
    }

    @FXML
    void onEditButton(ActionEvent event) {
        User user = ServerClient.getCurrentUser();
        if (!isEditing) {
            usernameField.setText(user.getUsername());
            passwordField.clear();
            passwordField.setPromptText("Новый пароль (пусто — не менять)");
            Person person = user.getPerson() == null ? new Person() : user.getPerson();
            firstNameField.setText(person.getFirst_name());
            lastNameField.setText(person.getLast_name());
            emailField.setText(person.getEmail());
            setEditMode(true);
            return;
        }

        String username = usernameField.getText().trim();
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        if (username.isEmpty() || firstName.isEmpty() || lastName.isEmpty()) {
            AlertUtil.error("Ошибка", "Логин, имя и фамилия обязательны.");
            return;
        }

        Person person = new Person();
        person.setFirst_name(firstName);
        person.setLast_name(lastName);
        person.setEmail(emailField.getText().trim());

        User changes = new User();
        changes.setId(user.getId());
        changes.setUsername(username);
        changes.setPassword(passwordField.getText().isBlank() ? null : passwordField.getText());
        changes.setPerson(person);

        Response response = userService.updateUser(changes);
        if (response.isSuccess()) {
            AlertUtil.info("Готово", "Профиль обновлён.");
            showUser(ServerClient.getCurrentUser());
            setEditMode(false);
        } else {
            AlertUtil.error("Ошибка", "Не удалось обновить профиль: " + response.getMessage());
        }
    }

    private void setEditMode(boolean editMode) {
        isEditing = editMode;
        editButton.setText(editMode ? "Сохранить" : "Изменить");
        toggle(usernameLabel, usernameField, editMode);
        toggle(passwordLabel, passwordField, editMode);
        toggle(firstNameLabel, firstNameField, editMode);
        toggle(lastNameLabel, lastNameField, editMode);
        toggle(emailLabel, emailField, editMode);
    }

    private static void toggle(Label label, TextField field, boolean editMode) {
        label.setVisible(!editMode);
        label.setManaged(!editMode);
        field.setVisible(editMode);
        field.setManaged(editMode);
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
