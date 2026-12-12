package com.gui.utils;

import com.server.model.entities.Screening;
import lombok.Getter;
import lombok.Setter;

/**
 * Данные, которые передаются между экранами.
 */
public final class AppState {
    @Getter
    @Setter
    private static Screening selectedScreening;

    private AppState() {}
}
