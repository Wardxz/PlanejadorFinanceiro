package com.finance.services;

import com.finance.models.Transaction;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DataService {

    private final List<Transaction> data = new ArrayList<>();
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");    // ISO 8601 - padrão global

    public void add(Transaction t) {
        data.add(t);
    }

    public List<Transaction> getAll() {
        return data;
    }

    public List<Transaction> filterByMonth(int year, int month) {
        return data.stream()
                .filter(t -> {
                    var parts = t.getDate().split("-");
                    int y = Integer.parseInt(parts[0]);
                    int m = Integer.parseInt(parts[1]);
                    return y == year && m == month;
                })
                .toList();
    }

    public Map<String, Double> expensesByCategory() {
        return data.stream()
                .filter(t -> !t.isIncome())
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.summingDouble(Transaction::getValue)
                ));
    }

    public double totalIncome() {
        return data.stream()
                .filter(Transaction::isIncome)
                .mapToDouble(Transaction::getValue)
                .sum();
    }

    public double totalExpenses() {
        return data.stream()
                .filter(t -> !t.isIncome())
                .mapToDouble(Transaction::getValue)
                .sum();
    }
}
