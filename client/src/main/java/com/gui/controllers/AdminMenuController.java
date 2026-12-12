package com.gui.controllers;

import com.gui.enums.StagePath;
import com.gui.utils.AlertUtil;
import com.gui.utils.Loader;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;

public class AdminMenuController {

    @FXML private Button usersButton;
    @FXML private Button moviesButton;
    @FXML private Button sessionsButton;
    @FXML private Button profileButton;
    @FXML private Button logoutButton;

    @FXML
    void onUsersButton(ActionEvent event) {
        Loader.loadScene(usersButton, StagePath.USERS);
    }

    @FXML
    void onMoviesButton(ActionEvent event) {
        Loader.loadScene(moviesButton, StagePath.ADMIN_MOVIES);
    }

    @FXML
    void onSessionsButton(ActionEvent event) {
        Loader.loadScene(sessionsButton, StagePath.ADMIN_SCREENINGS);
    }

    @FXML
    void onProfileButton(ActionEvent event) {
        Loader.loadScene(profileButton, StagePath.PROFILE);
    }

    @FXML
    void onLogoutButton(ActionEvent event) {
        if (ButtonType.OK == AlertUtil.confirmation("Выход", "Выйти из аккаунта?")) {
            Loader.logout(logoutButton);
        }
    }
}
