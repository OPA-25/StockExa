


//
//package com.stockexa.service;
//
//import com.stockexa.entity.StockDashboard;
//import com.stockexa.repository.StockDashboardRepository;
//import org.json.JSONArray;
//import org.json.JSONObject;
//import org.springframework.http.MediaType;
//import org.springframework.http.client.reactive.ReactorClientHttpConnector;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Service;
//import org.springframework.web.reactive.function.client.WebClient;
//import reactor.netty.http.client.HttpClient;
//
//import java.math.BigDecimal;
//import java.math.RoundingMode;
//import java.time.Duration;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//@Service
//public class IntradayPredictionService {
//
//    private final WebClient webClient;
//    private final StockDashboardRepository stockDashboardRepository;
//
//    public IntradayPredictionService(StockDashboardRepository stockDashboardRepository) {
//        this.stockDashboardRepository = stockDashboardRepository;
//
//        HttpClient httpClient = HttpClient.create().responseTimeout(Duration.ofSeconds(30));
//        this.webClient = WebClient.builder()
//                .baseUrl("http://localhost:5001")
//                .clientConnector(new ReactorClientHttpConnector(httpClient))
//                .build();
//    }
//
//    public String trainModel() {
//        try {
//            String rawJson = webClient.post()
//                    .uri("/train-intraday")
//                    .retrieve()
//                    .bodyToMono(String.class)
//                    .block();
//
//            JSONObject response = new JSONObject(rawJson);
//            if (response.has("error")) {
//                return "Intraday training failed: " + response.getString("error");
//            }
//            return response.optString("message", "Intraday model trained.");
//        } catch (Exception e) {
//            return "Failed to reach ML service for intraday training: " + e.getMessage();
//        }
//    }
//
//    // FIX: Genuinely runs every 5 minutes (300,000 ms)
//    @Scheduled(fixedRate = 300000)
//    public void scheduledUpdate() {
//        recalculatePredictions();
//    }
//
//    public String recalculatePredictions() {
//        List<StockDashboard> stocks = stockDashboardRepository.findAll();
//        Map<String, BigDecimal> livePrices = new HashMap<>();
//
//        for (StockDashboard stock : stocks) {
//            if (stock.getCmp() != null && stock.getCmp().compareTo(BigDecimal.ZERO) > 0) {
//                livePrices.put(stock.getNseCode(), stock.getCmp());
//            }
//        }
//
//        String rawJson;
//        try {
//            rawJson = webClient.post()
//                    .uri("/predict-intraday")
//                    .contentType(MediaType.APPLICATION_JSON)
//                    .bodyValue(livePrices)
//                    .retrieve()
//                    .bodyToMono(String.class)
//                    .block();
//        } catch (Exception e) {
//            return "Failed to reach ML service for intraday prediction: " + e.getMessage();
//        }
//
//        try {
//            JSONObject possibleError = new JSONObject(rawJson);
//            if (possibleError.has("error")) {
//                return "Intraday prediction failed: " + possibleError.getString("error");
//            }
//        } catch (Exception ignored) {
//            // Valid response is a JSON array — expected, ignore.
//        }
//
//        JSONArray results = new JSONArray(rawJson);
//        int updated = 0;
//
//        for (int i = 0; i < results.length(); i++) {
//            JSONObject r = results.getJSONObject(i);
//            String tradingSymbol = r.optString("tradingSymbol");
//
//            StockDashboard stock = stockDashboardRepository.findById(tradingSymbol).orElse(null);
//            if (stock == null) continue;
//
//            stock.setIntradayPredictedPrice(BigDecimal.valueOf(r.optDouble("predictedPrice", 0))
//                    .setScale(2, RoundingMode.HALF_UP));
//            stock.setIntradayProbabilityUp(BigDecimal.valueOf(r.optDouble("probabilityUp", 0))
//                    .setScale(2, RoundingMode.HALF_UP));
//            stock.setIntradayPredictedReturnPct(BigDecimal.valueOf(r.optDouble("predictedReturnPct", 0))
//                    .setScale(3, RoundingMode.HALF_UP));
//            stock.setIntradayRangeLow(BigDecimal.valueOf(r.optDouble("rangeLow", 0))
//                    .setScale(2, RoundingMode.HALF_UP));
//            stock.setIntradayRangeHigh(BigDecimal.valueOf(r.optDouble("rangeHigh", 0))
//                    .setScale(2, RoundingMode.HALF_UP));
//            stock.setIntradayPredictionUpdatedAt(LocalDateTime.now());
//
//            // --- REAL 5-minute trade settlement (5a + 5b) ---
//            settleAndOpenNewTrade(stock);
//
//            stockDashboardRepository.save(stock);
//            updated++;
//        }
//
//        return "Intraday predictions updated for " + updated + " stock(s).";
//    }
//
//    /**
//     * Standardizes trade formatting to explicit sign and 2 decimal places.
//     * Examples: 35 -> "+₹35.00", -5 -> "-₹5.00", 0 -> "+₹0.00"
//     */
//    private String formatTradePnl(BigDecimal pnl) {
//        if (pnl == null) {
//            return "+₹0.00";
//        }
//        BigDecimal scaled = pnl.setScale(2, RoundingMode.HALF_UP);
//        double val = scaled.doubleValue();
//        if (val > 0) {
//            return String.format("+₹%.2f", val);
//        } else if (val < 0) {
//            return String.format("-₹%.2f", Math.abs(val));
//        } else {
//            return "+₹0.00";
//        }
//    }
//
//    /**
//     * Each 5-min cycle:
//     *  1. If a trade is open, settle it using CMP as exit price.
//     *  2. Correctly accounts for directional strategy (Long vs Short).
//     *  3. Appends formatted P&L to history (max 5 trades stored).
//     *  4. Opens a brand new trade using CURRENT cmp as the entry price.
//     */
//    private void settleAndOpenNewTrade(StockDashboard stock) {
//        BigDecimal cmp = stock.getCmp();
//        if (cmp == null || cmp.compareTo(BigDecimal.ZERO) <= 0) return;
//
//        if (stock.getOpenTradeEntryPrice() != null && stock.getOpenTradeEntryPrice().compareTo(BigDecimal.ZERO) > 0) {
//            BigDecimal entryPrice = stock.getOpenTradeEntryPrice();
//
//            boolean isSellTrade = "Sell".equalsIgnoreCase(stock.getAction())
//                    || "Bearish".equalsIgnoreCase(stock.getOverallVerdict());
//
//            BigDecimal rawPnl;
//            if (isSellTrade) {
//                // Short/Sell: Entry Price - Exit Price
//                rawPnl = entryPrice.subtract(cmp);
//            } else {
//                // Long/Buy: Exit Price - Entry Price
//                rawPnl = cmp.subtract(entryPrice);
//            }
//
//            BigDecimal realizedPnl = rawPnl.setScale(2, RoundingMode.HALF_UP);
//
//            JSONArray history = new JSONArray();
//            try {
//                if (stock.getRecent5mTradesJson() != null && !stock.getRecent5mTradesJson().trim().isEmpty()) {
//                    history = new JSONArray(stock.getRecent5mTradesJson());
//                }
//            } catch (Exception ignored) { }
//
//            // Store standardized formatted P&L value
//            String formattedPnl = formatTradePnl(realizedPnl);
//
//            JSONObject settledTrade = new JSONObject();
//            settledTrade.put("buyPrice", entryPrice.doubleValue());
//            settledTrade.put("exitPrice", cmp.doubleValue());
//            settledTrade.put("pnlPerShare", realizedPnl.doubleValue());
//            settledTrade.put("formattedPnl", formattedPnl);
//            settledTrade.put("entryTime", stock.getOpenTradeEntryTime() != null
//                    ? stock.getOpenTradeEntryTime().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
//                    : "-");
//            settledTrade.put("exitTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
//
//            history.put(settledTrade);
//
//            // Keep strictly the last 5 trades
//            while (history.length() > 5) {
//                history.remove(0);
//            }
//
//            stock.setRecent5mTradesJson(history.toString());
//        }
//
//        // Open the next trade for this cycle
//        stock.setOpenTradeEntryPrice(cmp);
//        stock.setOpenTradeEntryTime(LocalDateTime.now());
//
//        // Unrealized P&L resets to zero at trade entry
//        stock.setSimulatedPnl(BigDecimal.ZERO);
//    }
//}




// ========================= new ml logics ===================

package com.stockexa.service;

import com.stockexa.entity.StockDashboard;
import com.stockexa.repository.StockDashboardRepository;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@Service
public class IntradayPredictionService {

    private final WebClient webClient;
    private final StockDashboardRepository stockDashboardRepository;

    public IntradayPredictionService(StockDashboardRepository stockDashboardRepository) {
        this.stockDashboardRepository = stockDashboardRepository;

        HttpClient httpClient = HttpClient.create().responseTimeout(Duration.ofSeconds(30));
        this.webClient = WebClient.builder()
                .baseUrl("http://localhost:5001")
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }

    public String trainModel() {
        try {
            String rawJson = webClient.post()
                    .uri("/train-intraday")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JSONObject response = new JSONObject(rawJson);
            if (response.has("error")) {
                return "Intraday training failed: " + response.getString("error");
            }
            return response.optString("message", "Intraday model trained.");
        } catch (Exception e) {
            return "Failed to reach ML service for intraday training: " + e.getMessage();
        }
    }

    // FIX: Genuinely runs every 5 minutes (300,000 ms)
    @Scheduled(fixedRate = 300000)
    public void scheduledUpdate() {
        recalculatePredictions();
    }

    public String recalculatePredictions() {
        List<StockDashboard> stocks = stockDashboardRepository.findAll();
        Map<String, BigDecimal> livePrices = new HashMap<>();

        for (StockDashboard stock : stocks) {
            if (stock.getCmp() != null && stock.getCmp().compareTo(BigDecimal.ZERO) > 0) {
                livePrices.put(stock.getNseCode(), stock.getCmp());
            }
        }

        String rawJson;
        try {
            rawJson = webClient.post()
                    .uri("/predict-intraday")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(livePrices)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (Exception e) {
            return "Failed to reach ML service for intraday prediction: " + e.getMessage();
        }

        try {
            JSONObject possibleError = new JSONObject(rawJson);
            if (possibleError.has("error")) {
                return "Intraday prediction failed: " + possibleError.getString("error");
            }
        } catch (Exception ignored) {
            // Valid response is a JSON array — expected, ignore.
        }

        JSONArray results = new JSONArray(rawJson);
        int updated = 0;

        for (int i = 0; i < results.length(); i++) {
            JSONObject r = results.getJSONObject(i);
            String tradingSymbol = r.optString("tradingSymbol");

            StockDashboard stock = stockDashboardRepository.findById(tradingSymbol).orElse(null);
            if (stock == null) continue;

            stock.setIntradayPredictedPrice(BigDecimal.valueOf(r.optDouble("predictedPrice", 0))
                    .setScale(2, RoundingMode.HALF_UP));
            stock.setIntradayProbabilityUp(BigDecimal.valueOf(r.optDouble("probabilityUp", 0))
                    .setScale(2, RoundingMode.HALF_UP));
            stock.setIntradayPredictedReturnPct(BigDecimal.valueOf(r.optDouble("predictedReturnPct", 0))
                    .setScale(3, RoundingMode.HALF_UP));
            stock.setIntradayRangeLow(BigDecimal.valueOf(r.optDouble("rangeLow", 0))
                    .setScale(2, RoundingMode.HALF_UP));
            stock.setIntradayRangeHigh(BigDecimal.valueOf(r.optDouble("rangeHigh", 0))
                    .setScale(2, RoundingMode.HALF_UP));
            stock.setIntradayPredictionUpdatedAt(LocalDateTime.now());

            // --- new prediction-quality fields ---
            setIfPresent(r, "confidence", v -> stock.setIntradayConfidence(scaled(v, 2)));
            setIfPresent(r, "probabilityDown", v -> stock.setIntradayProbabilityDown(scaled(v, 2)));
            setIfPresent(r, "expectedError", v -> stock.setIntradayExpectedError(scaled(v, 2)));
            stock.setIntradayRiskLevel(r.optString("riskLevel", stock.getIntradayRiskLevel()));
            stock.setIntradayTrend(r.optString("trend", stock.getIntradayTrend()));
            setIfPresent(r, "momentum", v -> stock.setIntradayMomentum(scaled(v, 3)));
            setIfPresent(r, "volatility", v -> stock.setIntradayVolatility(scaled(v, 3)));
            setIfPresent(r, "modelAgreement", v -> stock.setIntradayModelAgreement(scaled(v, 2)));
            stock.setIntradayPredictionQuality(r.optString("predictionQuality", stock.getIntradayPredictionQuality()));
            stock.setIntradaySignal(r.optString("signal", stock.getIntradaySignal()));
            setIfPresent(r, "signalStrength", v -> stock.setIntradaySignalStrength(scaled(v, 2)));
            setIfPresent(r, "buyStrength", v -> stock.setIntradayBuyStrength(scaled(v, 2)));
            setIfPresent(r, "sellStrength", v -> stock.setIntradaySellStrength(scaled(v, 2)));

            // --- REAL 5-minute trade settlement (5a + 5b) ---
            settleAndOpenNewTrade(stock);

            stockDashboardRepository.save(stock);
            updated++;
        }

        return "Intraday predictions updated for " + updated + " stock(s).";
    }

    /** Only applies the setter if the JSON key is actually present (avoids overwriting with 0.0 on partial payloads). */
    private void setIfPresent(JSONObject r, String key, Consumer<Double> setter) {
        if (r.has(key) && !r.isNull(key)) {
            setter.accept(r.optDouble(key));
        }
    }

    private BigDecimal scaled(double value, int scale) {
        return BigDecimal.valueOf(value).setScale(scale, RoundingMode.HALF_UP);
    }

    /**
     * Standardizes trade formatting to explicit sign and 2 decimal places.
     * Examples: 35 -> "+₹35.00", -5 -> "-₹5.00", 0 -> "+₹0.00"
     */
    private String formatTradePnl(BigDecimal pnl) {
        if (pnl == null) {
            return "+₹0.00";
        }
        BigDecimal scaled = pnl.setScale(2, RoundingMode.HALF_UP);
        double val = scaled.doubleValue();
        if (val > 0) {
            return String.format("+₹%.2f", val);
        } else if (val < 0) {
            return String.format("-₹%.2f", Math.abs(val));
        } else {
            return "+₹0.00";
        }
    }

    /**
     * Each 5-min cycle:
     *  1. If a trade is open, settle it using CMP as exit price.
     *  2. Correctly accounts for directional strategy (Long vs Short).
     *  3. Appends formatted P&L to history (max 5 trades stored).
     *  4. Opens a brand new trade using CURRENT cmp as the entry price.
     */
    private void settleAndOpenNewTrade(StockDashboard stock) {
        BigDecimal cmp = stock.getCmp();
        if (cmp == null || cmp.compareTo(BigDecimal.ZERO) <= 0) return;

        if (stock.getOpenTradeEntryPrice() != null && stock.getOpenTradeEntryPrice().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal entryPrice = stock.getOpenTradeEntryPrice();

            boolean isSellTrade = "Sell".equalsIgnoreCase(stock.getAction())
                    || "Bearish".equalsIgnoreCase(stock.getOverallVerdict());

            BigDecimal rawPnl;
            if (isSellTrade) {
                rawPnl = entryPrice.subtract(cmp);
            } else {
                rawPnl = cmp.subtract(entryPrice);
            }

            BigDecimal realizedPnl = rawPnl.setScale(2, RoundingMode.HALF_UP);

            JSONArray history = new JSONArray();
            try {
                if (stock.getRecent5mTradesJson() != null && !stock.getRecent5mTradesJson().trim().isEmpty()) {
                    history = new JSONArray(stock.getRecent5mTradesJson());
                }
            } catch (Exception ignored) { }

            String formattedPnl = formatTradePnl(realizedPnl);

            JSONObject settledTrade = new JSONObject();
            settledTrade.put("buyPrice", entryPrice.doubleValue());
            settledTrade.put("exitPrice", cmp.doubleValue());
            settledTrade.put("pnlPerShare", realizedPnl.doubleValue());
            settledTrade.put("formattedPnl", formattedPnl);
            settledTrade.put("entryTime", stock.getOpenTradeEntryTime() != null
                    ? stock.getOpenTradeEntryTime().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
                    : "-");
            settledTrade.put("exitTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));

            history.put(settledTrade);

            while (history.length() > 5) {
                history.remove(0);
            }

            stock.setRecent5mTradesJson(history.toString());
        }

        stock.setOpenTradeEntryPrice(cmp);
        stock.setOpenTradeEntryTime(LocalDateTime.now());
        stock.setSimulatedPnl(BigDecimal.ZERO);
    }
}