package com.ward.planejador503020.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Transacao {
    private String descricao;
    private double valor;
    private LocalDate data;
    private Categoria categoria;

    public boolean isDespesa() {
        return categoria != Categoria.RENDA;
    }
}
