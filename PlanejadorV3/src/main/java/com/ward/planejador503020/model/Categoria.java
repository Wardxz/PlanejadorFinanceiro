package com.ward.planejador503020.model;

public enum Categoria {
    NECESSIDADES("Necessidades (50%)", 0.50),
    DESEJOS("Desejos Pessoais(30%)", 0.30),
    INVESTIMENTOS("Investimentos/Dívidas (20%)", 0.20),
    RENDA("Entrada de Dinheiro", 0.0);

    private final String descricao;
    private final double limiteSugerido;

    Categoria(String descricao, double limiteSugerido) {
        this.descricao = descricao;
        this.limiteSugerido = limiteSugerido;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getLimiteSugerido() {
        return limiteSugerido;
    }
}
