module com.ward.planejador503020 {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;
    requires com.github.librepdf.openpdf;
    requires java.desktop;


    opens com.ward.planejador503020 to javafx.fxml;

    opens com.ward.planejador503020.controller to javafx.fxml;

    opens com.ward.planejador503020.model to javafx.base, com.fasterxml.jackson.databind;

    exports com.ward.planejador503020;
}