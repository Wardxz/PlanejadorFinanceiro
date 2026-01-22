module com.example.financialapp {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;
    requires com.opencsv;
    requires org.apache.pdfbox;
    requires java.desktop;


    opens com.finance to javafx.fxml;
    opens com.finance.controllers to javafx.fxml;
    opens com.finance.models to com.google.gson;

    exports com.finance;
}