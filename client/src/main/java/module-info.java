module com.client {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok;
    requires com.google.gson;

    opens com.gui.controllers to javafx.fxml;
    opens com.server.model.entities to com.google.gson, javafx.base;
    opens com.server.dto to com.google.gson;
    opens com.server.network to com.google.gson;
    exports com.server.enums to com.google.gson;
    exports com;
}
