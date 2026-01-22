package com.finance.controllers;

import com.finance.models.Transaction;
import com.finance.services.CsvService;
import com.finance.services.DataService;
import com.finance.services.PdfService;
import com.finance.services.PersistenceService;
import com.finance.utils.ThemeManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;

import java.awt.*;
import java.io.File;
import java.util.List;

public class DashboardController {

    @FXML private TextField dateField;
    @FXML private TextField categoryField;
    @FXML private TextField valueField;
    @FXML private ChoiceBox<String> typeChoice;

    @FXML private TextField yearField;
    @FXML private TextField monthField;

    @FXML private TableView<Transaction> table;
    @FXML private TableColumn<Transaction, String> dateCol;
    @FXML private TableColumn<Transaction, String> categoryCol;
    @FXML private TableColumn<Transaction, String> valueCol;
    @FXML private TableColumn<Transaction, String> typeCol;

    private final DataService dataService = new DataService();
    private final PersistenceService persistence = new PersistenceService();
    private final CsvService csvService = new CsvService();
    private final PdfService pdfService = new PdfService();

    private ObservableList<Transaction> observable = FXCollections.observableArrayList();

    private boolean dark = true;

    @FXML
    public void initialize() {
        typeChoice.getItems().addAll("Income", "Expense");

        dateCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getDate()));
        categoryCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCategory()));
        valueCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(String.valueOf(c.getValue())));
        typeCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().isIncome() ?
                "Income" : "Expense"));

        List<Transaction> loaded = persistence.load();
        loaded.forEach(dataService::add);

        observable.addAll(dataService.getAll());
        table.setItems(observable);
    }

    @FXML
    public void onAdd() {
        try {
            String date = dateField.getText();
            String category = categoryField.getText();
            double value = Double.parseDouble(valueField.getText());
            boolean income = typeChoice.getValue().equals("Income");

            Transaction t = new Transaction(date, category, value, income);
            dataService.add(t);

            observable.add(t);
            persistence.save(dataService.getAll());

            dateField.clear();
            categoryField.clear();
            valueField.clear();
            typeChoice.setValue(null);

        } catch (Exception e) {
            showAlert("Error", "Invalid input.");
        }
    }

    @FXML
    public void onShowPie() {
        var map = dataService.expensesByCategory();
        PieChart pie = new PieChart();

        pie.setTitle("Expenses Distribution");

        for (var entry : map.entrySet()) {
            pie.getData().add(new PieChart.Data(entry.getKey(), entry.getValue()));
        }

        Stage stage = new Stage();
        stage.setTitle("Pie Chart");
        stage.setScene(new Scene(pie, 800, 600));
        stage.show();
    }

    @FXML
    public void onShowBar() {
        var map = dataService.expensesByCategory();

        javafx.scene.chart.CategoryAxis xAxis = new javafx.scene.chart.CategoryAxis();
        javafx.scene.chart.NumberAxis yAxis = new javafx.scene.chart.NumberAxis();
        xAxis.setLabel("Category");
        yAxis.setLabel("Value");

        BarChart<String, Number> bar = new BarChart<>(xAxis, yAxis);
        bar.setTitle("Expenses by Category");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Expenses");

        map.forEach((k, v) -> series.getData().add(new XYChart.Data<>(k, v)));

        bar.getData().add(series);

        Stage stage = new Stage();
        stage.setTitle("Bar Chart");
        stage.setScene(new Scene(bar, 800, 600));
        stage.show();
    }

    @FXML
    public void onToggleTheme() {
        Scene scene = table.getScene();
        if (dark) ThemeManager.applyLight(scene);
        else ThemeManager.applyDark(scene);
        dark = !dark;
    }

    @FXML
    public void onFilter() {
        try {
            int year = Integer.parseInt(yearField.getText());
            int month = Integer.parseInt(monthField.getText());
            observable.setAll(dataService.filterByMonth(year, month));
        } catch (Exception e) {
            showAlert("Error", "Invalid year or month.");
        }
    }

    @FXML
    public void onClearFilter() {
        observable.setAll(dataService.getAll());
    }

    @FXML
    public void onExportCsv() {
        File f = fileChooser("Export CSV", "*.csv");
        if (f != null) csvService.exportCsv(dataService.getAll(), f.getAbsolutePath());
    }

    @FXML
    public void onImportCsv() {
        File f = fileChooser("Import CSV", "*.csv");
        if (f != null) {
            var list = csvService.importCsv(f.getAbsolutePath());
            list.forEach(dataService::add);
            observable.setAll(dataService.getAll());
            persistence.save(dataService.getAll());
        }
    }

    @FXML
    public void onExportPdf() {
        File f = fileChooser("Export PDF", "*.pdf");
        if (f != null) {
            pdfService.generateSummary(
                    dataService.getAll(),
                    dataService.totalIncome(),
                    dataService.totalExpenses(),
                    f.getAbsolutePath()
            );
        }
    }

    private File fileChooser(String title, String ext) {
        java.awt.Frame frame = new java.awt.Frame();
        FileDialog dialog = new FileDialog(frame, title, FileDialog.SAVE);
        dialog.setFile(ext);
        dialog.setVisible(true);

        if (dialog.getFile() != null) {
            return new File(dialog.getDirectory(), dialog.getFile());
        }
        return null;
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(title);
        alert.setContentText(msg);
        alert.showAndWait();
    }

}
