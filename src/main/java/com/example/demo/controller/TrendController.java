package com.example.demo.controller;

import java.time.LocalDateTime;
import java.util.Map;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.example.demo.Repository.PredictionRepository;
import com.example.demo.Service.StockService;
import com.example.demo.UserEntity.Prediction;
import com.example.demo.UserEntity.User;

@Controller
public class TrendController {

    @Autowired
    private StockService stockService;

    @Autowired
    private PredictionRepository predictionRepository;

    private static final String SESSION_USER = "loggedInUser";

    // ===============================
    // OPEN TRENDS PAGE
    // ===============================
    @GetMapping("/trends")
    public String openTrendsPage(HttpSession session) {

        User user = (User) session.getAttribute(SESSION_USER);

        if (user == null) {
            return "redirect:/login";
        }

        return "trends";
    }

    // ===============================
    // CHECK TREND
    // ===============================
    @PostMapping("/trends")
    public String checkTrend(
            @RequestParam("symbol") String symbol,
            @RequestParam("amount") double amount,
            Model model,
            HttpSession session) {

        User user = (User) session.getAttribute(SESSION_USER);

        if (user == null) {
            return "redirect:/login";
        }

        symbol = symbol.toUpperCase().trim();

        // 1️⃣ CALL STOCK API
        Map<String, Object> data = stockService.getStockPriceMap(symbol);

        if (data == null) {
            model.addAttribute("error", "Invalid Stock Symbol");
            return "trends";
        }

        // 2️⃣ EXTRACT DATA
        double currentPrice = stockService.getCurrentPrice(data);
        double previousPrice = stockService.getPreviousPrice(data);

        // 3️⃣ CALCULATE CHANGE %
        double changePercent = ((currentPrice - previousPrice) / previousPrice) * 100;

        // 4️⃣ PREDICT TREND
        String trend;

        if (changePercent > 1) {
            trend = "UPTREND";
        } 
        else if (changePercent < -1) {
            trend = "DOWNTREND";
        } 
        else {
            trend = "SIDEWAYS";
        }

        // 5️⃣ SAVE PREDICTION
        if (currentPrice > 0 && previousPrice > 0) {

            Prediction p = new Prediction();

            p.setStockSymbol(symbol);
            p.setCurrentPrice(currentPrice);
            p.setPreviousPrice(previousPrice);
            p.setChangePercent(changePercent);   // ⭐ NEW
            p.setAmount(amount);
            p.setTrend(trend);
            p.setDateTime(LocalDateTime.now());
            p.setUser(user);

            // 6️⃣ CHECK CORRECTNESS
            boolean correct = false;

            if (trend.equals("UPTREND") && changePercent > 0) {
                correct = true;
            }
            else if (trend.equals("DOWNTREND") && changePercent < 0) {
                correct = true;
            }

            p.setCorrect(correct);

            predictionRepository.save(p);

            stockService.savePredictionToDataset(p);
        }

        // 7️⃣ SEND DATA TO UI
        model.addAttribute("symbol", symbol);
        model.addAttribute("previousPrice", previousPrice);
        model.addAttribute("currentPrice", currentPrice);
        model.addAttribute("changePercent", changePercent);
        model.addAttribute("result", trend);

        return "trends";
    }
}