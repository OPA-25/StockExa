



//
//package com.stockexa.service;
//
//import com.stockexa.entity.StockDashboard;
//import com.stockexa.repository.StockDashboardRepository;
//import org.json.JSONArray;
//import org.json.JSONObject;
//import org.springframework.http.MediaType;
//import org.springframework.http.client.reactive.ReactorClientHttpConnector;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.web.reactive.function.client.WebClient;
//import reactor.netty.http.client.HttpClient;
//
//import java.math.BigDecimal;
//import java.math.RoundingMode;
//import java.time.Duration;
//import java.time.LocalDateTime;
//import java.util.List;
//
//@Service
//public class MLPredictionService {
//
//    private final WebClient webClient;
//    private final StockDashboardRepository stockDashboardRepository;
//
//    public MLPredictionService(StockDashboardRepository stockDashboardRepository) {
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
//                    .uri("/train")
//                    .retrieve()
//                    .bodyToMono(String.class)
//                    .block();
//
//            JSONObject response = new JSONObject(rawJson);
//            if (response.has("error")) {
//                return "Training failed: " + response.getString("error");
//            }
//            return response.optString("message", "Training completed.") +
//                    " (accuracy on training data: " + response.optDouble("trainAccuracy", 0) + ")";
//        } catch (Exception e) {
//            return "Failed to reach ML service — is app.py running on port 5001? " + e.getMessage();
//        }
//    }
//
//    @Transactional
//    public String recalculatePredictions() {
//        List<StockDashboard> allStocks = stockDashboardRepository.findAll();
//
//        // Build a live-price map from what's already sitting in stock_dashboard
//        // (populated by LivePriceService) so Python can anchor its predictions
//        // to TODAY's actual price instead of yesterday's stored historical
//        // close. No extra API calls needed — this data already exists.
//        JSONObject livePrices = new JSONObject();
//        for (StockDashboard stock : allStocks) {
//            if (stock.getCmp() != null && stock.getCmp().compareTo(BigDecimal.ZERO) > 0) {
//                livePrices.put(stock.getNseCode(), stock.getCmp().doubleValue());
//            }
//        }
//
//        JSONObject requestBody = new JSONObject();
//        requestBody.put("livePrices", livePrices);
//
//        String rawJson;
//        try {
//            rawJson = webClient.post()
//                    .uri("/predict")
//                    .contentType(MediaType.APPLICATION_JSON)
//                    .bodyValue(requestBody.toString())
//                    .retrieve()
//                    .bodyToMono(String.class)
//                    .block();
//        } catch (Exception e) {
//            return "Failed to reach ML service — is app.py running on port 5001? " + e.getMessage();
//        }
//
//        JSONObject possibleError;
//        try {
//            possibleError = new JSONObject(rawJson);
//            if (possibleError.has("error")) {
//                return "ML prediction failed: " + possibleError.getString("error");
//            }
//        } catch (Exception ignored) {
//            // rawJson is actually a JSON array (success case), not an object — expected, ignore.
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
//            double probUp = r.optDouble("probabilityUp", 0.0);
//            double confidence = r.optDouble("confidence", 0.0);
//            double predictedPrice = r.optDouble("predictedPrice", 0.0);
//            double predictedReturnPct = r.optDouble("predictedReturnPct", 0.0);
//
//            // FIX: app.py's /predict route returns "mlRangeLow"/"mlRangeHigh",
//            // not "approxRangeLow"/"approxRangeHigh". The old key names never
//            // matched anything Python actually sends, so this always silently
//            // fell through to the crude 1% fallback band below, discarding
//            // the real statistically-calculated range every single time.
//            double rangeLow = r.optDouble("mlRangeLow", 0.0);
//            double rangeHigh = r.optDouble("mlRangeHigh", 0.0);
//
//            // Fallback for predicted target price if ML service returns 0
//            if (predictedPrice <= 0 && stock.getCmp() != null) {
//                predictedPrice = stock.getCmp().doubleValue();
//            }
//
//            // Fallback calculation if ML service sends 0 for range bounds
//            // (e.g. model not trained yet, or this stock had no valid row)
//            if ((rangeLow <= 0 || rangeHigh <= 0) && predictedPrice > 0) {
//                double delta = predictedPrice * 0.01; // 1% range band default
//                rangeLow = predictedPrice - delta;
//                rangeHigh = predictedPrice + delta;
//            }
//
//            stock.setMlProbabilityUp(BigDecimal.valueOf(probUp).setScale(2, RoundingMode.HALF_UP));
//            stock.setMlConfidence(BigDecimal.valueOf(confidence).setScale(2, RoundingMode.HALF_UP));
//            stock.setMlPredictedPrice(BigDecimal.valueOf(predictedPrice).setScale(2, RoundingMode.HALF_UP));
//            stock.setMlPredictedReturnPct(BigDecimal.valueOf(predictedReturnPct).setScale(2, RoundingMode.HALF_UP));
//            stock.setMlRangeLow(BigDecimal.valueOf(rangeLow).setScale(2, RoundingMode.HALF_UP));
//            stock.setMlRangeHigh(BigDecimal.valueOf(rangeHigh).setScale(2, RoundingMode.HALF_UP));
//            stock.setMlLastTrained(LocalDateTime.now());
//
//            stockDashboardRepository.save(stock);
//            updated++;
//        }
//
//        return "ML predictions updated for " + updated + " stock(s).";
//    }
//}





//================= new ml logics =============================

//package com.stockexa.service;
//
//import com.stockexa.entity.StockDashboard;
//import com.stockexa.repository.StockDashboardRepository;
//import org.json.JSONArray;
//import org.json.JSONObject;
//import org.springframework.http.MediaType;
//import org.springframework.http.client.reactive.ReactorClientHttpConnector;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.web.reactive.function.client.WebClient;
//import reactor.netty.http.client.HttpClient;
//
//import java.math.BigDecimal;
//import java.math.RoundingMode;
//import java.time.Duration;
//import java.time.LocalDateTime;
//import java.util.List;
//
//@Service
//public class MLPredictionService {
//
//    private final WebClient webClient;
//    private final StockDashboardRepository stockDashboardRepository;
//
//    public MLPredictionService(StockDashboardRepository stockDashboardRepository) {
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
//                    .uri("/train")
//                    .retrieve()
//                    .bodyToMono(String.class)
//                    .block();
//
//            JSONObject response = new JSONObject(rawJson);
//            if (response.has("error")) {
//                return "Training failed: " + response.getString("error");
//            }
//            return response.optString("message", "Training completed.") +
//                    " (accuracy on training data: " + response.optDouble("trainAccuracy", 0) + ")";
//        } catch (Exception e) {
//            return "Failed to reach ML service — is app.py running on port 5001? " + e.getMessage();
//        }
//    }
//
//    @Transactional
//    public String recalculatePredictions() {
//        List<StockDashboard> allStocks = stockDashboardRepository.findAll();
//
//        // Build a live-price map from what's already sitting in stock_dashboard
//        // (populated by LivePriceService) so Python can anchor its predictions
//        // to TODAY's actual price instead of yesterday's stored historical
//        // close. No extra API calls needed — this data already exists.
//        JSONObject livePrices = new JSONObject();
//        for (StockDashboard stock : allStocks) {
//            if (stock.getCmp() != null && stock.getCmp().compareTo(BigDecimal.ZERO) > 0) {
//                livePrices.put(stock.getNseCode(), stock.getCmp().doubleValue());
//            }
//        }
//
//        JSONObject requestBody = new JSONObject();
//        requestBody.put("livePrices", livePrices);
//
//        String rawJson;
//        try {
//            rawJson = webClient.post()
//                    .uri("/predict")
//                    .contentType(MediaType.APPLICATION_JSON)
//                    .bodyValue(requestBody.toString())
//                    .retrieve()
//                    .bodyToMono(String.class)
//                    .block();
//        } catch (Exception e) {
//            return "Failed to reach ML service — is app.py running on port 5001? " + e.getMessage();
//        }
//
//        JSONObject possibleError;
//        try {
//            possibleError = new JSONObject(rawJson);
//            if (possibleError.has("error")) {
//                return "ML prediction failed: " + possibleError.getString("error");
//            }
//        } catch (Exception ignored) {
//            // rawJson is actually a JSON array (success case), not an object — expected, ignore.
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
//            double probUp = r.optDouble("probabilityUp", 0.0);
//            double confidence = r.optDouble("confidence", 0.0);
//            double predictedPrice = r.optDouble("predictedPrice", 0.0);
//            double predictedReturnPct = r.optDouble("predictedReturnPct", 0.0);
//
//            // app.py's /predict route returns "mlRangeLow"/"mlRangeHigh".
//            double rangeLow = r.optDouble("mlRangeLow", 0.0);
//            double rangeHigh = r.optDouble("mlRangeHigh", 0.0);
//
//            // Fallback for predicted target price if ML service returns 0
//            if (predictedPrice <= 0 && stock.getCmp() != null) {
//                predictedPrice = stock.getCmp().doubleValue();
//            }
//
//            // Fallback calculation if ML service sends 0 for range bounds
//            // (e.g. model not trained yet, or this stock had no valid row)
//            if ((rangeLow <= 0 || rangeHigh <= 0) && predictedPrice > 0) {
//                double delta = predictedPrice * 0.01; // 1% range band default
//                rangeLow = predictedPrice - delta;
//                rangeHigh = predictedPrice + delta;
//            }
//
//            stock.setMlProbabilityUp(BigDecimal.valueOf(probUp).setScale(2, RoundingMode.HALF_UP));
//            stock.setMlConfidence(BigDecimal.valueOf(confidence).setScale(2, RoundingMode.HALF_UP));
//            stock.setMlPredictedPrice(BigDecimal.valueOf(predictedPrice).setScale(2, RoundingMode.HALF_UP));
//            stock.setMlPredictedReturnPct(BigDecimal.valueOf(predictedReturnPct).setScale(2, RoundingMode.HALF_UP));
//            stock.setMlRangeLow(BigDecimal.valueOf(rangeLow).setScale(2, RoundingMode.HALF_UP));
//            stock.setMlRangeHigh(BigDecimal.valueOf(rangeHigh).setScale(2, RoundingMode.HALF_UP));
//            stock.setMlLastTrained(LocalDateTime.now());
//
//            // --- new prediction-quality fields ---
//            setIfPresent(r, "probabilityDown", v -> stock.setMlProbabilityDown(scaled(v, 2)));
//            setIfPresent(r, "expectedError", v -> stock.setMlExpectedError(scaled(v, 2)));
//            stock.setMlRiskLevel(r.optString("riskLevel", stock.getMlRiskLevel()));
//            stock.setMlTrend(r.optString("trend", stock.getMlTrend()));
//            setIfPresent(r, "momentum", v -> stock.setMlMomentum(scaled(v, 3)));
//            setIfPresent(r, "volatility", v -> stock.setMlVolatility(scaled(v, 3)));
//            setIfPresent(r, "modelAgreement", v -> stock.setMlModelAgreement(scaled(v, 2)));
//            stock.setMlPredictionQuality(r.optString("predictionQuality", stock.getMlPredictionQuality()));
//            stock.setMlSignal(r.optString("signal", stock.getMlSignal()));
//            setIfPresent(r, "signalStrength", v -> stock.setMlSignalStrength(scaled(v, 2)));
//            setIfPresent(r, "buyStrength", v -> stock.setMlBuyStrength(scaled(v, 2)));
//            setIfPresent(r, "sellStrength", v -> stock.setMlSellStrength(scaled(v, 2)));
//
//            stockDashboardRepository.save(stock);
//            updated++;
//        }
//
//        return "ML predictions updated for " + updated + " stock(s).";
//    }
//
//    /** Only applies the setter if the JSON key is actually present (avoids overwriting with 0.0 on partial payloads). */
//    private void setIfPresent(JSONObject r, String key, java.util.function.Consumer<Double> setter) {
//        if (r.has(key) && !r.isNull(key)) {
//            setter.accept(r.optDouble(key));
//        }
//    }
//
//    private BigDecimal scaled(double value, int scale) {
//        return BigDecimal.valueOf(value).setScale(scale, RoundingMode.HALF_UP);
//    }
//}






package com.stockexa.service;

import com.stockexa.entity.StockDashboard;
import com.stockexa.repository.StockDashboardRepository;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class MLPredictionService {

    private final WebClient webClient;
    private final StockDashboardRepository stockDashboardRepository;

    public MLPredictionService(StockDashboardRepository stockDashboardRepository) {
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
                    .uri("/train")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JSONObject response = new JSONObject(rawJson);
            if (response.has("error")) {
                return "Training failed: " + response.getString("error");
            }
            return response.optString("message", "Training completed.") +
                    " (accuracy on training data: " + response.optDouble("trainAccuracy", 0) + ")";
        } catch (Exception e) {
            return "Failed to reach ML service — is app.py running on port 5001? " + e.getMessage();
        }
    }

    @Transactional
    public String recalculatePredictions() {
        List<StockDashboard> allStocks = stockDashboardRepository.findAll();

        // Build a live-price map from what's already sitting in stock_dashboard
        // (populated by LivePriceService) so Python can anchor its predictions
        // to TODAY's actual price instead of yesterday's stored historical
        // close. No extra API calls needed — this data already exists.
        JSONObject livePrices = new JSONObject();
        for (StockDashboard stock : allStocks) {
            if (stock.getCmp() != null && stock.getCmp().compareTo(BigDecimal.ZERO) > 0) {
                livePrices.put(stock.getNseCode(), stock.getCmp().doubleValue());
            }
        }

        JSONObject requestBody = new JSONObject();
        requestBody.put("livePrices", livePrices);

        String rawJson;
        try {
            rawJson = webClient.post()
                    .uri("/predict")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody.toString())
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (Exception e) {
            return "Failed to reach ML service — is app.py running on port 5001? " + e.getMessage();
        }

        JSONObject possibleError;
        try {
            possibleError = new JSONObject(rawJson);
            if (possibleError.has("error")) {
                return "ML prediction failed: " + possibleError.getString("error");
            }
        } catch (Exception ignored) {
            // rawJson is actually a JSON array (success case), not an object — expected, ignore.
        }

        JSONArray results = new JSONArray(rawJson);
        int updated = 0;

        // NEW: track stocks where Python couldn't match a live price and fell
        // back to yesterday's historical close (the "priceSource" field added
        // to app.py's /predict response). Purely diagnostic — no new DB
        // columns, no change to existing setters/fields below.
        List<String> fallbackSymbols = new ArrayList<>();

        for (int i = 0; i < results.length(); i++) {
            JSONObject r = results.getJSONObject(i);
            String tradingSymbol = r.optString("tradingSymbol");

            StockDashboard stock = stockDashboardRepository.findById(tradingSymbol).orElse(null);
            if (stock == null) continue;

            // NEW: read (but don't persist) the diagnostic priceSource field.
            String priceSource = r.optString("priceSource", "unknown");
            if ("historical_fallback".equals(priceSource)) {
                fallbackSymbols.add(tradingSymbol);
            }

            double probUp = r.optDouble("probabilityUp", 0.0);
            double confidence = r.optDouble("confidence", 0.0);
            double predictedPrice = r.optDouble("predictedPrice", 0.0);
            double predictedReturnPct = r.optDouble("predictedReturnPct", 0.0);

            // app.py's /predict route returns "mlRangeLow"/"mlRangeHigh".
            double rangeLow = r.optDouble("mlRangeLow", 0.0);
            double rangeHigh = r.optDouble("mlRangeHigh", 0.0);

            // Fallback for predicted target price if ML service returns 0
            if (predictedPrice <= 0 && stock.getCmp() != null) {
                predictedPrice = stock.getCmp().doubleValue();
            }

            // Fallback calculation if ML service sends 0 for range bounds
            // (e.g. model not trained yet, or this stock had no valid row)
            if ((rangeLow <= 0 || rangeHigh <= 0) && predictedPrice > 0) {
                double delta = predictedPrice * 0.01; // 1% range band default
                rangeLow = predictedPrice - delta;
                rangeHigh = predictedPrice + delta;
            }

            stock.setMlProbabilityUp(BigDecimal.valueOf(probUp).setScale(2, RoundingMode.HALF_UP));
            stock.setMlConfidence(BigDecimal.valueOf(confidence).setScale(2, RoundingMode.HALF_UP));
            stock.setMlPredictedPrice(BigDecimal.valueOf(predictedPrice).setScale(2, RoundingMode.HALF_UP));
            stock.setMlPredictedReturnPct(BigDecimal.valueOf(predictedReturnPct).setScale(2, RoundingMode.HALF_UP));
            stock.setMlRangeLow(BigDecimal.valueOf(rangeLow).setScale(2, RoundingMode.HALF_UP));
            stock.setMlRangeHigh(BigDecimal.valueOf(rangeHigh).setScale(2, RoundingMode.HALF_UP));
            stock.setMlLastTrained(LocalDateTime.now());

            // --- new prediction-quality fields ---
            setIfPresent(r, "probabilityDown", v -> stock.setMlProbabilityDown(scaled(v, 2)));
            setIfPresent(r, "expectedError", v -> stock.setMlExpectedError(scaled(v, 2)));
            stock.setMlRiskLevel(r.optString("riskLevel", stock.getMlRiskLevel()));
            stock.setMlTrend(r.optString("trend", stock.getMlTrend()));
            setIfPresent(r, "momentum", v -> stock.setMlMomentum(scaled(v, 3)));
            setIfPresent(r, "volatility", v -> stock.setMlVolatility(scaled(v, 3)));
            setIfPresent(r, "modelAgreement", v -> stock.setMlModelAgreement(scaled(v, 2)));
            stock.setMlPredictionQuality(r.optString("predictionQuality", stock.getMlPredictionQuality()));
            stock.setMlSignal(r.optString("signal", stock.getMlSignal()));
            setIfPresent(r, "signalStrength", v -> stock.setMlSignalStrength(scaled(v, 2)));
            setIfPresent(r, "buyStrength", v -> stock.setMlBuyStrength(scaled(v, 2)));
            setIfPresent(r, "sellStrength", v -> stock.setMlSellStrength(scaled(v, 2)));

            stockDashboardRepository.save(stock);
            updated++;
        }

        String baseMessage = "ML predictions updated for " + updated + " stock(s).";

        // NEW: append a visible warning if any stock's prediction used a
        // stale historical close instead of today's live price, so a bad
        // symbol-format match in app.py can't silently reintroduce the
        // original bug — it'll show up right here in the response text.
        if (!fallbackSymbols.isEmpty()) {
            baseMessage += " WARNING: " + fallbackSymbols.size() +
                    " stock(s) used a stale historical price (no live-price match found): " +
                    String.join(", ", fallbackSymbols);
        }

        return baseMessage;
    }

    /** Only applies the setter if the JSON key is actually present (avoids overwriting with 0.0 on partial payloads). */
    private void setIfPresent(JSONObject r, String key, java.util.function.Consumer<Double> setter) {
        if (r.has(key) && !r.isNull(key)) {
            setter.accept(r.optDouble(key));
        }
    }

    private BigDecimal scaled(double value, int scale) {
        return BigDecimal.valueOf(value).setScale(scale, RoundingMode.HALF_UP);
    }
}