package com.ward.planejador503020.controller;


import com.ward.planejador503020.model.Categoria;
import com.ward.planejador503020.model.Transacao;
import com.ward.planejador503020.service.FinanceiroService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.Map;

// Preciso fazer vários comentários para não me perder
public class PlanejadorController {

    // Componentes da Tela
    @FXML private TextField campoDescricao;
    @FXML private TextField campoValor;
    @FXML private DatePicker campoData;
    @FXML private ComboBox<Categoria> comboCategoria;

    // Tabela
    @FXML private TableView<Transacao> tabelaTransacoes;
    @FXML private TableColumn<Transacao, String> colDescricao;
    @FXML private TableColumn<Transacao, Double> colValor;
    @FXML private TableColumn<Transacao, Categoria> colCategoria;
    @FXML private TableColumn<Transacao, LocalDate> colData;

    // Gráfico e Resumo
    @FXML private PieChart graficosGastos;
    @FXML private Label labelResumo;

    private final FinanceiroService service = new FinanceiroService();

    @FXML
    public void initialize() {
        // Configura o ComboBox com as categorias do Enum
        comboCategoria.setItems(FXCollections.observableArrayList(Categoria.values()));
        comboCategoria.setValue(Categoria.NECESSIDADES);    // Valor padrão
        campoData.setValue(LocalDate.now());                // Data padrão hoje

        // Configura as colunas da tabela para lerem os dados da Transação
        colDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));
        colValor.setCellValueFactory(new PropertyValueFactory<>("valor"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colData.setCellValueFactory(new PropertyValueFactory<>("data"));
    }

    @FXML
    protected void onAdicionarClick() {
        try {
            String descricao = campoDescricao.getText();
            double valor = Double.parseDouble(campoValor.getText());
            Categoria categoria = comboCategoria.getValue();
            LocalDate data = campoData.getValue();

            Transacao novaTransacao = new Transacao(descricao, valor, data, categoria);
            service.adicionarTransacao(novaTransacao);

            tabelaTransacoes.getItems().add(novaTransacao);

            campoDescricao.clear();
            campoValor.clear();

            atualizarDashboard();
        } catch (NumberFormatException e) {
            mostrarAlerta("Erro", "O valor deve ser um número válido");
        }
    }

    private void atualizarDashboard() {
        // Atualiza o Gráfico e os Textos
        Map<Categoria, Map<String, Double>> resumo = service.calcularResumo503020();

        graficosGastos.getData().clear();
        StringBuilder textoResumo = new StringBuilder("Status atual:\n");

        resumo.forEach((cat, dados) -> {
            double gasto = dados.get("Gasto");
            double ideal = dados.get("Ideal");

            graficosGastos.getData().add(new PieChart.Data(cat.toString() + " (" + gasto + ")", gasto));

            textoResumo.append(String.format("%s: Gasto R$ %.2f / Ideal R$ %.2f\n", cat, gasto, ideal));
        });

        labelResumo.setText(textoResumo.toString());
    }

    // Teste experimental com Alerta
    private void mostrarAlerta(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}
