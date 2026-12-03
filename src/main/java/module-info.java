
module com.ejemplo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.ejemplo to javafx.fxml;
    opens com.ejemplo.controller to javafx.fxml;

    exports com.ejemplo;
    exports com.ejemplo.controller;
}
