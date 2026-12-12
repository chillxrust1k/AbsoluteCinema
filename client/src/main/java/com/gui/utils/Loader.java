package com.gui.utils;

import com.gui.enums.StagePath;
import com.server.network.ServerClient;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Loader {

    public static void loadSceneWithThrowException(Stage stage, StagePath stagePath) throws IOException {
        FXMLLoader loader = new FXMLLoader(Loader.class.getResource(stagePath.getPathToFxml()));
        Parent root = loader.load();
        stage.setResizable(false);
        stage.setScene(new Scene(root));
        stage.sizeToScene();
    }

    public static void loadScene(Stage stage, StagePath stagePath) {
        try {
            loadSceneWithThrowException(stage, stagePath);
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtil.error("Ошибка навигации", "Не удалось открыть экран.");
        }
    }

    public static void loadScene(Node anyNodeOnScreen, StagePath stagePath) {
        loadScene((Stage) anyNodeOnScreen.getScene().getWindow(), stagePath);
    }

    /** Главное меню в зависимости от роли. */
    public static void goHome(Node anyNodeOnScreen) {
        if (ServerClient.getCurrentUser() == null) {
            loadScene(anyNodeOnScreen, StagePath.LOGIN);
        } else {
            loadScene(anyNodeOnScreen, ServerClient.isAdmin() ? StagePath.ADMIN_MENU : StagePath.USER_MENU);
        }
    }

    public static void logout(Node anyNodeOnScreen) {
        ServerClient.disconnect();
        loadScene(anyNodeOnScreen, StagePath.LOGIN);
    }
}
