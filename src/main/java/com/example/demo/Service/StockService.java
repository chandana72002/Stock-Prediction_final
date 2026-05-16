package com.example.demo.Service;

import java.util.Map;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.example.demo.UserEntity.Prediction;

@Service
public class StockService {

    @Value("${finnhub.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    // ===============================
    // COMMON METHOD (Single API Call)
    // ===============================
    public Map<String, Object> getStockPriceMap(String symbol) {
        try {
            symbol = symbol.toUpperCase().trim();

            String url = "https://finnhub.io/api/v1/quote?symbol="
                    + symbol + "&token=" + apiKey;

            return restTemplate.getForObject(url, Map.class);

        } catch (Exception e) {
            System.out.println("API Error: " + e.getMessage());
            return null;
        }
    }

    // ===============================
    // GET CURRENT PRICE
    // ===============================
    public double getCurrentPrice(Map<String, Object> data) {

        if (data == null || data.get("c") == null) {
            return -1;
        }

        double price = Double.parseDouble(data.get("c").toString());
        return price > 0 ? price : -1;
    }

    // ===============================
    // GET PREVIOUS PRICE
    // ===============================
    public double getPreviousPrice(Map<String, Object> data) {

        if (data == null || data.get("pc") == null) {
            return -1;
        }

        return Double.parseDouble(data.get("pc").toString());
    }

    // ===============================
    // GET TREND (USING PREVIOUS + CURRENT)
    // ===============================
    public String getTrend(Map<String, Object> data) {

        if (data == null || data.get("c") == null || data.get("pc") == null) {
            return "NO_DATA";
        }

        double current = Double.parseDouble(data.get("c").toString());
        double previous = Double.parseDouble(data.get("pc").toString());

        double diff = current - previous;

        // threshold-based logic (realistic)
        if (diff > 0.5) {
            return "UPTREND";
        } else if (diff < -0.5) {
            return "DOWNTREND";
        } else {
            return "STABLE";
        }
    }

    // ===============================
    // SAVE PREDICTION TO DATASET (CSV)
    // ===============================
    public void savePredictionToDataset(Prediction p) {

        if (p == null) return;

        // ✅ CSV in project root
        String filePath =
                System.getProperty("user.dir") + "/stock_dataset_1000.csv";
        File file = new File(filePath);

        try (FileWriter writer = new FileWriter(file, true)) {

            // write header only once
            if (file.length() == 0) {
                writer.append("StockSymbol,CurrentPrice,Amount,Trend\n");
            }

            // clean trend for ML (UP / DOWN)
            String trend =
                    p.getTrend().contains("UP") ? "UP" : "DOWN";

            writer.append(p.getStockSymbol()).append(",")
                  .append(String.valueOf(p.getCurrentPrice())).append(",")
                  .append(String.valueOf(p.getAmount())).append(",")
                  .append(trend).append("\n");

        } catch (IOException e) {
            System.out.println("CSV Write Error: " + e.getMessage());
        }
    }
}