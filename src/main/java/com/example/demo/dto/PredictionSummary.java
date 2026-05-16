package com.example.demo.dto;

public class PredictionSummary {

    private String stockSymbol;
    private double amount;
    private String trend;

    public PredictionSummary(String stockSymbol, double amount, String trend) {
        this.stockSymbol = stockSymbol;
        this.amount = amount;
        this.trend = trend;
    }

    public String getStockSymbol() {
        return stockSymbol;
    }

    public double getAmount() {
        return amount;
    }

    public String getTrend() {
        return trend;
    }
}