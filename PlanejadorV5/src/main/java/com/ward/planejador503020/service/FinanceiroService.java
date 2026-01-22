package com.ward.planejador503020.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.ward.planejador503020.model.Categoria;
import com.ward.planejador503020.model.Transacao;
import lombok.Getter;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class FinanceiroService {

    @Getter
    private List<Transacao> transacoes = new ArrayList<>();

    private final ObjectMapper mapper = new ObjectMapper();
    private final File arquivoDados = new File("dados_financeiros.json");

    public FinanceiroService() {
        mapper.registerModule(new JavaTimeModule());

        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        carregarDados();
    }

    public void adicionarTransacao(Transacao transacao) {
        transacoes.add(transacao);
        salvarDados();
    }

    public void removerTransacao(Transacao transacao) {
        transacoes.remove(transacao);
        salvarDados();
    }

    public double calcularTotalRenda() {
        return transacoes.stream()
                .filter(t -> t.getCategoria() == Categoria.RENDA)
                .mapToDouble(Transacao::getValor)
                .sum();
    }

    public double calcularTotalPorCategoria(Categoria categoria) {
        return transacoes.stream()
                .filter(t -> t.getCategoria() == categoria)
                .mapToDouble(Transacao::getValor)
                .sum();
    }

    public List<Transacao> filtrarPorMês (int mes, int ano) {
        return transacoes.stream()
                .filter(t -> t.getData().getMonthValue() == mes && t.getData().getYear() == ano)
                .collect(Collectors.toList());
    }

    public double calcularSaldoRestante() {
        double renda = calcularTotalRenda();
        double despesas = transacoes.stream()
                .filter(Transacao::isDespesa)
                .mapToDouble(Transacao::getValor)
                .sum();
        return renda - despesas;
    }

    /*
     * Lógica de cálculo na qual demorei muito pra pensar (facilita a fazer previsões com rendas fixas):
     * Quantidade que PODERIA gastar VS quantidade que VERDADEIRAMENTE gastou
     * Exemplo >> "NECESSIDADES" -> { "Ideal": 2500.0, "Gasto": 1000.0 }
     */

    public Map<Categoria, Map<String, Double>> calcularResumo503020(List<Transacao> transacoesFiltradas) {
        double rendaTotal = transacoesFiltradas.stream()
                .filter(t -> t.getCategoria() == Categoria.RENDA)
                .mapToDouble(Transacao::getValor)
                .sum();

        Map<Categoria, Map<String, Double>> resumo = new HashMap<>();

        for (Categoria cat : Categoria.values()) {
            if (cat == Categoria.RENDA) continue;

            double limiteIdeal = rendaTotal * cat.getLimiteSugerido();

            double gastoAtual = transacoesFiltradas.stream()
                    .filter(t -> t.getCategoria() == cat)
                    .mapToDouble(Transacao::getValor)
                    .sum();

            Map<String, Double> dados = new HashMap<>();
            dados.put("Ideal", limiteIdeal);
            dados.put("Gasto", gastoAtual);
            dados.put("Disponível", limiteIdeal - gastoAtual);

            resumo.put(cat, dados);
        }
        return resumo;
    }

    private void salvarDados() {
        try {
            mapper.writeValue(arquivoDados, transacoes);
            System.out.println("Dados salvos com sucesso!");
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Erro ao salvar dados: " + e.getMessage());
        }
    }

    private void carregarDados() {
        if (arquivoDados.exists()) {
            try {
                transacoes = mapper.readValue(arquivoDados, new TypeReference<List<Transacao>>() {});
                System.out.println("Dados Carregados: " + transacoes.size() + " transações.");
            } catch (IOException e) {
                e.printStackTrace();
                System.err.println("Erro ao carregar dados: " + e.getMessage());
                transacoes = new ArrayList<>();
            }
        }
    }
}
