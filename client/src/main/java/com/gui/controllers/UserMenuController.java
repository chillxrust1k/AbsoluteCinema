package com.gui.controllers;

import com.gui.enums.StagePath;
import com.gui.utils.AlertUtil;
import com.gui.utils.Loader;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;

public class UserMenuController {

    @FXML private Button ticketsButton;
    @FXML private Button sessionsButton;
    @FXML private Button profileButton;
    @FXML private Button logoutButton;

    @FXML
    void onTicketsButton(ActionEvent event) {
        Loader.loadScene(ticketsButton, StagePath.USER_BOOKINGS);
    }

    @FXML
    void onProfileButton(ActionEvent event) {
        Loader.loadScene(profileButton, StagePath.PROFILE);
    }

    @FXML
    void onSessionsButton(ActionEvent event) {
        Loader.loadScene(sessionsButton, StagePath.SESSIONS);
    }

    @FXML
    void onLogoutButton(ActionEvent event) {
        if (ButtonType.OK == AlertUtil.confirmation("Выход", "Выйти из аккаунта?")) {
            Loader.logout(logoutButton);
        }
    }
}
