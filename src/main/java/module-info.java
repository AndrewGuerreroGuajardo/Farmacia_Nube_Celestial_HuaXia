module com.example.farmacia {
    requires java.sql;
    requires mysql.connector.j;
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.bootstrapfx.core;

    opens com.example.farmacia to javafx.fxml;
    exports com.example.farmacia;
    exports com.example.farmacia.app;
    exports com.example.farmacia.model;
    opens com.example.farmacia.model to javafx.base;
    exports com.example.farmacia.repository;
    opens com.example.farmacia.app to javafx.fxml;
    exports com.example.farmacia.controller;
    opens com.example.farmacia.controller to javafx.fxml;
}
