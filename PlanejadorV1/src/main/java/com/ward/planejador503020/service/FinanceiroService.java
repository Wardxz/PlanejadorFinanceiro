package com.ward.planejador503020.service;

import com.ward.planejador503020.model.Categoria;
import com.ward.planejador503020.model.Transacao;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FinanceiroService {

    // Lista em memória >> talvez eu troque para Arquivo
    @Getter
    private final List<Transacao> transacoes = new ArrayList<>();

    public void adicionarTransacao(Transacao transacao) {
        transacoes.add(transacao);
    }

    public void removerTransacao(Transacao transacao) {
        transacoes.remove(transacao);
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

    public Map<Categoria, Map<String, Double>> calcularResumo503020() {
        double rendaTotal = calcularTotalRenda();
        Map<Categoria, Map<String, Double>> resumo = new HashMap<>();

        for (Categoria cat : Categoria.values()) {
            if (cat == Categoria.RENDA) continue;

            double limiteIdeal = rendaTotal * cat.getLimiteSugerido();
            double gastoAtual = calcularTotalPorCategoria(cat);

            Map<String, Double> dados = new HashMap<>();
            dados.put("Ideal", limiteIdeal);
            dados.put("Gasto", gastoAtual);
            dados.put("Disponível", limiteIdeal - gastoAtual);

            resumo.put(cat, dados);
        }
        return resumo;
    }
}
