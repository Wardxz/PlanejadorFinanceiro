module com.ward.planejador503020 {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok;
    requires com.fasterxml.jackson.databind;

    opens com.ward.planejador503020 to javafx.fxml;

    opens com.ward.planejador503020.controller to javafx.fxml;

    opens com.ward.planejador503020.model to javafx.base;

    exports com.ward.planejador503020;
}