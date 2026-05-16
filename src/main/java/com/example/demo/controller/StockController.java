package com.example.demo.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.example.demo.Repository.PredictionRepository;
import com.example.demo.Service.StockService;
import com.example.demo.UserEntity.Prediction;
import com.example.demo.UserEntity.User;

import jakarta.servlet.http.HttpSession;

@Controller
public class StockController {

    @Autowired
    private PredictionRepository predictionRepository;

    @Autowired
    private StockService service;

    private static final String SESSION_USER = "loggedInUser";

    // ===============================
    // STOCK PREDICTION PAGE
    // ===============================
    @GetMapping("/prediction")
    public String stockPage(HttpSession session) {

        User user = (User) session.getAttribute(SESSION_USER);

        if (user == null) {
            return "redirect:/login";
        }

        return "stock-prediction";
    }

    // ===============================
    // PREDICTION LOGIC
    // ===============================
    @PostMapping("/predict")
    public String predict(
            @RequestParam("stockName") String stockName,
            @RequestParam("amount") double amount,
            Model model,
            HttpSession session) {

        User user = (User) session.getAttribute(SESSION_USER);

        if (user == null) {
            return "redirect:/login";
        }

        stockName = stockName.toUpperCase().trim();

        // 1️⃣ CALL STOCK API
        Map<String, Object> data = service.getStockPriceMap(stockName);

        if (data == null) {
            model.addAttribute("error", "Invalid Stock Symbol");
            return "stock-prediction";
        }

        // 2️⃣ EXTRACT DATA
        double currentPrice = service.getCurrentPrice(data);
        double previousPrice = service.getPreviousPrice(data);

        if (previousPrice == 0) {
            model.addAttribute("error", "Invalid previous price");
            return "stock-prediction";
        }

        // 3️⃣ CALCULATE CHANGE %
        double changePercent =
                ((currentPrice - previousPrice) / previousPrice) * 100;

        changePercent = Math.round(changePercent * 100.0) / 100.0;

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

            p.setStockSymbol(stockName);
            p.setCurrentPrice(currentPrice);
            p.setPreviousPrice(previousPrice);
            p.setChangePercent(changePercent);
            p.setAmount(amount);
            p.setTrend(trend);
            p.setDateTime(LocalDateTime.now());
            p.setUser(user);

            // 6️⃣ CHECK CORRECTNESS
            boolean correct = false;

            if ("UPTREND".equals(trend) && changePercent > 0) {
                correct = true;
            }
            else if ("DOWNTREND".equals(trend) && changePercent < 0) {
                correct = true;
            }
            else if ("SIDEWAYS".equals(trend)
                    && Math.abs(changePercent) <= 1) {
                correct = true;
            }

            p.setCorrect(correct);

            predictionRepository.save(p);

            // Save to ML dataset
            service.savePredictionToDataset(p);
        }

        // 7️⃣ SEND TO UI
        model.addAttribute("stock", stockName);
        model.addAttribute("previousPrice", previousPrice);
        model.addAttribute("currentPrice", currentPrice);
        model.addAttribute("changePercent", changePercent);
        model.addAttribute("result", trend);

        return "prediction-result";
    }

    // ===============================
    // HISTORY
    // ===============================
    @GetMapping("/history")
    public String history(Model model, HttpSession session) {

        User user = (User) session.getAttribute(SESSION_USER);

        if (user == null) {
            return "redirect:/login";
        }

        List<Prediction> list =
                predictionRepository.findByUser(user);

        model.addAttribute("list", list);

        return "history";
    }

    // ===============================
    // LIVE PRICE
    // ===============================
    @GetMapping("/live-price")
    public String livePrice(
            @RequestParam(required = false) String symbol,
            Model model,
            HttpSession session) {

        User user = (User) session.getAttribute(SESSION_USER);

        if (user == null) {
            return "redirect:/login";
        }

        if (symbol != null && !symbol.trim().isEmpty()) {

            try {

                Map<String, Object> data =
                        service.getStockPriceMap(symbol.toUpperCase());

                if (data != null) {

                    model.addAttribute("symbol", symbol.toUpperCase());
                    model.addAttribute("price", data.get("c"));
                    model.addAttribute("high", data.get("h"));
                    model.addAttribute("low", data.get("l"));
                    model.addAttribute("open", data.get("o"));
                    model.addAttribute("prevClose", data.get("pc"));
                    model.addAttribute("change", data.get("d"));
                    model.addAttribute("percent", data.get("dp"));

                } else {

                    model.addAttribute("error",
                            "Invalid Stock Symbol");

                }

            } catch (Exception e) {

                model.addAttribute("error",
                        "Error fetching stock data");

            }
        }

        return "live-price";
    }

    // ===============================
    // CHART PAGE
    // ===============================
    @GetMapping("/chart")
    public String showChart(Model model, HttpSession session) {

        User user = (User) session.getAttribute(SESSION_USER);

        if (user == null) {
            return "redirect:/login";
        }

        List<Prediction> predictions =
                predictionRepository.findByUser(user);

        model.addAttribute("predictions", predictions);

        return "chart";
    }
}