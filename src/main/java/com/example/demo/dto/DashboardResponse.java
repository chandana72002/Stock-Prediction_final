package com.example.demo.dto;

import java.util.List;

public class DashboardResponse {

    private double portfolioValue;
    
    private double dailyPnL;
    
    private double winRate;
    
    private double sharpeRatio;
    
    private List<PredictionSummary> recentPredictions;

    public DashboardResponse(double portfolioValue,
    		
                             double dailyPnL,
                             
                             double winRate,
                             
                             double sharpeRatio,
           
                             List<PredictionSummary> recentPredictions) {

    	
        this.portfolioValue = portfolioValue;
        
        this.dailyPnL = dailyPnL;
        
        this.winRate = winRate;
        
        this.sharpeRatio = sharpeRatio;
        
        this.recentPredictions = recentPredictions;
        
    }

    public double getPortfolioValue() { return portfolioValue; }
    public double getDailyPnL() { return dailyPnL; }
    public double getWinRate() { return winRate; }
    public double getSharpeRatio() { return sharpeRatio; }
    public List<PredictionSummary> getRecentPredictions() { return recentPredictions; }
    	
}