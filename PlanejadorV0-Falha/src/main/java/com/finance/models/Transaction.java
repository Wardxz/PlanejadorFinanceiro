package com.finance.models;

public class Transaction {
    private String date;    // yyyy-MM-dd
    private String category;
    private double value;
    private boolean income;

    public Transaction(String date, String category, double value, boolean income) {
        this.date = date;
        this.category = category;
        this.value = value;
        this.income = income;
    }

    public String getDate() { return date; }
    public String getCategory() { return category; }
    public double getValue() { return value; }
    public boolean isIncome() { return income; }
}
