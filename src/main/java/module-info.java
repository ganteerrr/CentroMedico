module com.example.centromedico {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.centromedico to javafx.fxml;
    opens com.example.centromedico.controller to javafx.fxml;

    exports com.example.centromedico;
    exports com.example.centromedico.controller;
}