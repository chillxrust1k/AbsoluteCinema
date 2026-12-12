package com.gui.enums;

import lombok.Getter;

@Getter
public enum StagePath {
    LOGIN("/views/login.fxml"),
    REGISTRATION("/views/register.fxml"),
    USER_MENU("/views/user_menu.fxml"),
    ADMIN_MENU("/views/admin_menu.fxml"),
    SESSIONS("/views/screening.fxml"),
    SEAT_SELECTION("/views/seat_selection.fxml"),
    USER_BOOKINGS("/views/user_bookings.fxml"),
    USERS("/views/users.fxml"),
    PROFILE("/views/user_profile.fxml"),
    ADMIN_MOVIES("/views/admin_movies.fxml"),
    ADMIN_SCREENINGS("/views/admin_screenings.fxml");

    private final String pathToFxml;

    StagePath(String pathToFxml) {
        this.pathToFxml = pathToFxml;
    }
}
