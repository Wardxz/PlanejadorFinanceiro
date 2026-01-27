package com.ward.planejador503020.controller;


import com.ward.planejador503020.model.Categoria;
import com.ward.planejador503020.model.Transacao;
import com.ward.planejador503020.service.FinanceiroService;
import com.ward.planejador503020.service.RelatorioService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Preciso fazer vários comentários para não me perder
public class PlanejadorController {

    // Componentes da Tela
    @FXML private TextField campoDescricao;
    @FXML private TextField campoValor;
    @FXML private DatePicker campoData;
    @FXML private ComboBox<Categoria> comboCategoria;

    // Tabela
    @FXML private ComboBox<String> comboMes;
    @FXML private ComboBox<Integer> comboAno;
    private final String[] mesesNome = {"Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho", "Julho", "Agosto",
            "Setembro", "Outubro", "Novembro", "Dezembro"};
    @FXML private TableView<Transacao> tabelaTransacoes;
    @FXML private TableColumn<Transacao, String> colDescricao;
    @FXML private TableColumn<Transacao, Double> colValor;
    @FXML private TableColumn<Transacao, Categoria> colCategoria;
    @FXML private TableColumn<Transacao, LocalDate> colData;

    // Gráfico e Resumo
    @FXML private PieChart graficoGastos;
    @FXML private Label labelResumo;

    private final FinanceiroService service = new FinanceiroService();
    private final RelatorioService relatorioService = new RelatorioService();

    // Formatador para BRL
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    @FXML
    public void initialize() {
        // Configura o ComboBox com as categorias do Enum
        comboCategoria.setItems(FXCollections.observableArrayList(Categoria.values()));
        comboCategoria.setValue(Categoria.NECESSIDADES);    // Valor padrão
        campoData.setValue(LocalDate.now());                // Data padrão hoje

        configurarTabela();
        configurarFiltros();

        tabelaTransacoes.getItems().addAll(service.getTransacoes());
        atualizarDashboard();
    }

    private void configurarTabela() {
        colDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colData.setCellValueFactory(new PropertyValueFactory<>("data"));

        // Formata a data para dia/mês/ano visualmente
        colData.setCellFactory(column -> new TableCell<Transacao, LocalDate>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                }
            }
        });

        // Formata o valor para R$
        colValor.setCellValueFactory(new PropertyValueFactory<>("valor"));
        colValor.setCellFactory(column -> new TableCell<Transacao, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(currencyFormat.format(item));
                }
            }
        });
    }

    @FXML
    protected void onAdicionarClick() {
        try {
            String descricao = campoDescricao.getText();
            double valor = Double.parseDouble(campoValor.getText());
            Categoria categoria = comboCategoria.getValue();
            LocalDate data = campoData.getValue();

            if (descricao.isEmpty()) {
                mostrarAlerta("Erro", "A descrição não pode ser vazia.");
                return;
            }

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

    @FXML
    protected void onRemoverClick() {
        Transacao transacaoSelecionada = tabelaTransacoes.getSelectionModel().getSelectedItem();

        if (transacaoSelecionada != null) {
            service.removerTransacao(transacaoSelecionada);
            tabelaTransacoes.getItems().remove(transacaoSelecionada);
            atualizarDashboard();

            System.out.println("Transação removida: " + transacaoSelecionada.getDescricao());
        } else {
            mostrarAlerta("Atenção", "Selecione uma transação na tabela para remover.");
        }
    }

    @FXML
    protected void onGerarPdfClick() {
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Salvar Relatório PDF");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Arquivos PDF", "*.pdf"));

        int mesIndex = comboMes.getSelectionModel().getSelectedIndex() + 1;
        int ano = comboAno.getValue();
        fileChooser.setInitialFileName("Relatório_" + mesIndex + "_" + ano + ".pdf");

        java.io.File arquivo = fileChooser.showSaveDialog(tabelaTransacoes.getScene().getWindow());

        if (arquivo != null) {
            try {
                List<Transacao> dadosFiltrados = service.filtrarPorMês(mesIndex, ano);

                Map<Categoria, Map<String, Double>> resumoFiltrado = service.calcularResumo503020(dadosFiltrados);

                relatorioService.gerarRelatorio(arquivo, dadosFiltrados, resumoFiltrado);

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Sucesso");
                alert.setHeaderText(null);
                alert.setContentText("Relatorio salvo com sucesso em:\n" + arquivo.getAbsolutePath());
                alert.showAndWait();

            } catch (Exception e) {
                mostrarAlerta("Erro ao salvar PDF", e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void configurarFiltros() {
        comboMes.setItems(FXCollections.observableArrayList(mesesNome));
        comboMes.getSelectionModel().select(LocalDate.now().getMonthValue() - 1);

        int anoAtual = LocalDate.now().getYear();
        for (int i = anoAtual - 1; i <= anoAtual + 5; i++) {
            comboAno.getItems().add(i);
        }
        comboAno.setValue(anoAtual);

        comboMes.setOnAction(e -> atualizarDashboard());
        comboAno.setOnAction(e -> atualizarDashboard());
    }

    private void atualizarDashboard() {
        int mesIndex = comboMes.getSelectionModel().getSelectedIndex() + 1;
        int ano = comboAno.getValue();

        List<Transacao> dadosFiltrados = service.filtrarPorMês(mesIndex, ano);
        tabelaTransacoes.setItems(FXCollections.observableArrayList(dadosFiltrados));

        // Atualiza o Gráfico e os Textos
        Map<Categoria, Map<String, Double>> resumo = service.calcularResumo503020(dadosFiltrados);

        graficoGastos.getData().clear();
        StringBuilder textoResumo = new StringBuilder("Status atual:\n");

        resumo.forEach((cat, dados) -> {
            double gasto = dados.get("Gasto");
            double ideal = dados.get("Ideal");

            if (gasto > 0) {
                graficoGastos.getData().add(new PieChart.Data(cat.getDescricao(), gasto));
            }

            String status = gasto > ideal ? "ACIMA DO LIMITE" : "Dentro do Limite";
            textoResumo.append(String.format("%s\n   Gasto: %s / Teto: %s\n   Status: %s\n\n",
                    cat.getDescricao(),
                    currencyFormat.format(gasto),
                    currencyFormat.format(ideal),
                    status));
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
