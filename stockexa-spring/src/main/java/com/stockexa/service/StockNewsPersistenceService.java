//package com.stockexa.service;
//
//
//
//import com.stockexa.entity.StockDashboard;
//import com.stockexa.entity.StockNews;
//import com.stockexa.repository.StockDashboardRepository;
//import com.stockexa.repository.StockNewsRepository;
//import org.json.JSONArray;
//import org.json.JSONObject;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//
//@Service
//public class StockNewsPersistenceService {
//
//    private final StockDashboardRepository stockDashboardRepository;
//    private final StockNewsRepository stockNewsRepository;
//
//    public StockNewsPersistenceService(StockDashboardRepository stockDashboardRepository,
//                                        StockNewsRepository stockNewsRepository) {
//        this.stockDashboardRepository = stockDashboardRepository;
//        this.stockNewsRepository = stockNewsRepository;
//    }
//
//    /** Saves the dashboard sentiment fields + replaces stored headlines for
//     *  ONE stock, in its own independent transaction. Called via a separate
//     *  Spring-managed bean (not a private method on the same class) so the
//     *  @Transactional proxy actually applies, and so one stock's DB failure
//     *  can never roll back another stock's already-committed work. */
//    @Transactional
//    public void saveNewsForStock(String tradingSymbol, JSONObject response) {
//        StockDashboard stock = stockDashboardRepository.findById(tradingSymbol).orElse(null);
//        if (stock == null) return;
//
//        int headlineCount = response.optInt("headlineCount", 0);
//        String sentimentLabel = response.optString("newsSentimentLabel", "Neutral");
//
//        stock.setNewsSentimentScore(BigDecimal.valueOf(response.optDouble("newsSentimentScore", 0.0)));
//        stock.setNewsSentimentLabel(truncateString(sentimentLabel, 50));
//        stock.setNewsHeadlineCount(headlineCount);
//        stock.setCombinedProbabilityUp(BigDecimal.valueOf(response.optDouble("combinedProbabilityUp", 0.0)));
//        stock.setUpdatedAt(LocalDateTime.now());
//        stockDashboardRepository.save(stock);
//
//        stockNewsRepository.deleteByTradingSymbol(tradingSymbol);
//
//        JSONArray headlines = response.optJSONArray("headlines");
//        if (headlines != null) {
//            for (int i = 0; i < headlines.length(); i++) {
//                JSONObject h = headlines.getJSONObject(i);
//                StockNews news = new StockNews();
//                news.setTradingSymbol(tradingSymbol);
//                news.setHeadline(truncateString(h.optString("headline"), 500));
//                news.setSourceName(truncateString(h.optString("source"), 100));
//                news.setUrl(truncateString(h.optString("url"), 1000));
//                news.setSentimentScore(BigDecimal.valueOf(h.optDouble("sentimentScore", 0.0)));
//                news.setSentimentLabel(truncateString(h.optString("sentimentLabel"), 50));
//                news.setFetchedAt(LocalDateTime.now());
//                stockNewsRepository.save(news);
//            }
//        }
//    }
//
//    private String truncateString(String input, int maxLength) {
//        if (input == null) return null;
//        return input.length() > maxLength ? input.substring(0, maxLength) : input;
//    }
//}



//
//package com.stockexa.service;
//
//import com.stockexa.entity.StockDashboard;
//import com.stockexa.entity.StockNews;
//import com.stockexa.repository.StockDashboardRepository;
//import com.stockexa.repository.StockNewsRepository;
//import org.json.JSONArray;
//import org.json.JSONObject;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Propagation;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.lang.reflect.Method;
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//import java.util.Optional;
//
//@Service
//public class StockNewsPersistenceService {
//
//    private static final Logger log = LoggerFactory.getLogger(StockNewsPersistenceService.class);
//
//    private final StockDashboardRepository stockDashboardRepository;
//    private final StockNewsRepository stockNewsRepository;
//
//    public StockNewsPersistenceService(StockDashboardRepository stockDashboardRepository,
//                                        StockNewsRepository stockNewsRepository) {
//        this.stockDashboardRepository = stockDashboardRepository;
//        this.stockNewsRepository = stockNewsRepository;
//    }
//
//    /**
//     * Executes in an isolated transaction so failure on one stock 
//     * won't rollback the entire batch or mark outer transaction as rollback-only.
//     */
//    @Transactional(propagation = Propagation.REQUIRES_NEW)
//    public void saveNewsForStock(String tradingSymbol, JSONObject response) {
//        try {
//            // 1. Primary lookup by Primary Key (tradingSymbol)
//            Optional<StockDashboard> optionalStock = stockDashboardRepository.findById(tradingSymbol);
//
//            // Fallback 1: Custom findByNseCode query if present
//            if (optionalStock.isEmpty()) {
//                optionalStock = stockDashboardRepository.findByNseCode(tradingSymbol);
//            }
//
//            // Fallback 2: Strip "-EQ" suffix and try finding by ID / NSE Code
//            if (optionalStock.isEmpty() && tradingSymbol.endsWith("-EQ")) {
//                String cleanSymbol = tradingSymbol.replace("-EQ", "");
//                optionalStock = stockDashboardRepository.findById(cleanSymbol);
//                if (optionalStock.isEmpty()) {
//                    optionalStock = stockDashboardRepository.findByNseCode(cleanSymbol);
//                }
//            }
//
//            if (optionalStock.isEmpty()) {
//                log.warn("StockDashboard entity not found for symbol: [{}]", tradingSymbol);
//                return;
//            }
//
//            StockDashboard stock = optionalStock.get();
//
//            // 2. Extract values with fallbacks
//            int headlineCount = response.optInt("headlineCount", response.optInt("headline_count", 0));
//            double score = extractSentimentScore(response);
//            String sentimentLabel = extractSentimentLabel(response, score);
//
//            // 3. Populate dashboard entity
//            stock.setNewsSentimentScore(BigDecimal.valueOf(score));
//            stock.setNewsSentimentLabel(truncateString(sentimentLabel, 50));
//            stock.setNewsHeadlineCount(headlineCount);
//
//            setNewsSentimentSafely(stock, sentimentLabel);
//
//            double combinedProb = response.optDouble("combinedProbabilityUp", 
//                                  response.optDouble("combined_probability_up", 
//                                  response.optDouble("combinedProb", 0.0)));
//            if (combinedProb > 0) {
//                stock.setCombinedProbabilityUp(BigDecimal.valueOf(combinedProb));
//            }
//
//            stock.setUpdatedAt(LocalDateTime.now());
//            stockDashboardRepository.save(stock);
//
//            // 4. Update news table
//            stockNewsRepository.deleteByTradingSymbol(tradingSymbol);
//            if (tradingSymbol.endsWith("-EQ")) {
//                stockNewsRepository.deleteByTradingSymbol(tradingSymbol.replace("-EQ", ""));
//            }
//
//            JSONArray headlines = response.optJSONArray("headlines");
//            if (headlines != null) {
//                for (int i = 0; i < headlines.length(); i++) {
//                    JSONObject h = headlines.getJSONObject(i);
//                    StockNews news = new StockNews();
//                    news.setTradingSymbol(tradingSymbol);
//                    news.setHeadline(truncateString(h.optString("headline", h.optString("title")), 500));
//                    news.setSourceName(truncateString(h.optString("source", h.optString("source_name")), 100));
//                    
//                    // Increased truncation limit to 2048 to prevent data truncation
//                    news.setUrl(truncateString(h.optString("url", h.optString("link")), 2048));
//                    
//                    double itemScore = h.optDouble("sentimentScore", h.optDouble("sentiment_score", 0.0));
//                    news.setSentimentScore(BigDecimal.valueOf(itemScore));
//                    
//                    String itemLabel = h.optString("sentimentLabel", h.optString("sentiment_label", "Neutral"));
//                    news.setSentimentLabel(truncateString(itemLabel, 50));
//                    
//                    news.setFetchedAt(LocalDateTime.now());
//                    stockNewsRepository.save(news);
//                }
//            }
//        } catch (Exception e) {
//            log.error("Error persisting news for stock [{}]: {}", tradingSymbol, e.getMessage(), e);
//            throw e; // rethrow so REQUIRES_NEW rolls back ONLY this stock's transaction
//        }
//    }
//
//    private double extractSentimentScore(JSONObject response) {
//        if (response.has("newsSentimentScore")) return response.optDouble("newsSentimentScore", 0.0);
//        if (response.has("news_sentiment_score")) return response.optDouble("news_sentiment_score", 0.0);
//        if (response.has("sentiment_score")) return response.optDouble("sentiment_score", 0.0);
//        if (response.has("score")) return response.optDouble("score", 0.0);
//        return 0.0;
//    }
//
//    private String extractSentimentLabel(JSONObject response, double score) {
//        String rawLabel = response.optString("newsSentimentLabel", 
//                          response.optString("news_sentiment", 
//                          response.optString("sentiment_label", "Neutral")));
//
//        if (rawLabel.equalsIgnoreCase("null") || rawLabel.isBlank()) {
//            rawLabel = "Neutral";
//        }
//
//        // Clean out pre-existing parentheses from previous formatting
//        if (rawLabel.contains("(")) {
//            rawLabel = rawLabel.substring(0, rawLabel.indexOf("(")).trim();
//        }
//
//        int scoreInt = (int) Math.round(score);
//        if (scoreInt > 0) {
//            return rawLabel + " (+" + scoreInt + ")";
//        } else if (scoreInt < 0) {
//            return rawLabel + " (" + scoreInt + ")";
//        } else {
//            return rawLabel + " (0)";
//        }
//    }
//
//    private void setNewsSentimentSafely(StockDashboard stock, String label) {
//        for (Method m : stock.getClass().getMethods()) {
//            if ("setNewsSentiment".equals(m.getName()) || "setNewsSentimentLabel".equals(m.getName())) {
//                if (m.getParameterCount() == 1 && m.getParameterTypes()[0].equals(String.class)) {
//                    try {
//                        m.invoke(stock, label);
//                    } catch (Exception ignored) {}
//                }
//            }
//        }
//    }
//
//    private String truncateString(String input, int maxLength) {
//        if (input == null) return null;
//        return input.length() > maxLength ? input.substring(0, maxLength) : input;
//    }
//}








package com.stockexa.service;

import com.stockexa.entity.StockDashboard;
import com.stockexa.entity.StockNews;
import com.stockexa.repository.StockDashboardRepository;
import com.stockexa.repository.StockNewsRepository;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class StockNewsPersistenceService {

    private static final Logger log = LoggerFactory.getLogger(StockNewsPersistenceService.class);

    private final StockDashboardRepository stockDashboardRepository;
    private final StockNewsRepository stockNewsRepository;

    public StockNewsPersistenceService(StockDashboardRepository stockDashboardRepository,
                                        StockNewsRepository stockNewsRepository) {
        this.stockDashboardRepository = stockDashboardRepository;
        this.stockNewsRepository = stockNewsRepository;
    }

    /**
     * Executes in an isolated transaction so failure on one stock 
     * won't rollback the entire batch or mark outer transaction as rollback-only.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveNewsForStock(String tradingSymbol, JSONObject response) {
        try {
            // 1. Primary lookup by Primary Key (tradingSymbol)
            Optional<StockDashboard> optionalStock = stockDashboardRepository.findById(tradingSymbol);

            // Fallback 1: Custom findByNseCode query if present
            if (optionalStock.isEmpty()) {
                optionalStock = stockDashboardRepository.findByNseCode(tradingSymbol);
            }

            // Fallback 2: Strip "-EQ" suffix and try finding by ID / NSE Code
            if (optionalStock.isEmpty() && tradingSymbol.endsWith("-EQ")) {
                String cleanSymbol = tradingSymbol.replace("-EQ", "");
                optionalStock = stockDashboardRepository.findById(cleanSymbol);
                if (optionalStock.isEmpty()) {
                    optionalStock = stockDashboardRepository.findByNseCode(cleanSymbol);
                }
            }

            if (optionalStock.isEmpty()) {
                log.warn("StockDashboard entity not found for symbol: [{}]", tradingSymbol);
                return;
            }

            StockDashboard stock = optionalStock.get();

            // 2. Extract news values with fallbacks
            int headlineCount = response.optInt("headlineCount", response.optInt("headline_count", 0));
            double score = extractSentimentScore(response);
            String sentimentLabel = extractSentimentLabel(response, score);

            // 3. Populate dashboard entity news sentiment
            stock.setNewsSentimentScore(BigDecimal.valueOf(score));
            stock.setNewsSentimentLabel(truncateString(sentimentLabel, 50));
            stock.setNewsHeadlineCount(headlineCount);

            setNewsSentimentSafely(stock, sentimentLabel);

            double combinedProb = response.optDouble("combinedProbabilityUp", 
                                  response.optDouble("combined_probability_up", 
                                  response.optDouble("combinedProb", 0.0)));
            if (combinedProb > 0) {
                stock.setCombinedProbabilityUp(BigDecimal.valueOf(combinedProb));
            }

            // =========================================================
            // 4. Extract ML Predictions & Expected Range
            // =========================================================
            double techProb = response.optDouble("technicalProbabilityUp", response.optDouble("ml_probability_up", 0.0));
            if (techProb > 0) {
                stock.setMlProbabilityUp(BigDecimal.valueOf(techProb));
            }

            double confidence = response.optDouble("mlConfidence", response.optDouble("ml_confidence", 0.0));
            if (confidence > 0) {
                stock.setMlConfidence(BigDecimal.valueOf(confidence));
            }

            double predPrice = response.optDouble("mlPredictedPrice", response.optDouble("ml_predicted_price", 0.0));
            if (predPrice > 0) {
                stock.setMlPredictedPrice(BigDecimal.valueOf(predPrice));
            }

            double predReturn = response.optDouble("mlPredictedReturnPct", response.optDouble("ml_predicted_return_pct", 0.0));
            stock.setMlPredictedReturnPct(BigDecimal.valueOf(predReturn));

            double rangeLow = response.optDouble("mlRangeLow", response.optDouble("ml_range_low", 0.0));
            double rangeHigh = response.optDouble("mlRangeHigh", response.optDouble("ml_range_high", 0.0));

            // Java Fallback in case Python microservice returns 0 for range bounds
            if ((rangeLow == 0.0 || rangeHigh == 0.0) && stock.getCmp() != null) {
                double cmp = stock.getCmp().doubleValue();
                double target = predPrice > 0 ? predPrice : cmp;
                double moveMargin = Math.abs(target - cmp);
                
                // Minimum volatility margin fallback (0.5% of CMP)
                if (moveMargin == 0) {
                    moveMargin = cmp * 0.005;
                }
                
                rangeLow = Math.min(cmp, target) - moveMargin;
                rangeHigh = Math.max(cmp, target) + moveMargin;
            }

            stock.setMlRangeLow(BigDecimal.valueOf(rangeLow));
            stock.setMlRangeHigh(BigDecimal.valueOf(rangeHigh));
            
            
            
            
            // =================================new ml logics====================================
         // =========================================================
            // 4b. New prediction-quality & dynamic news-weight fields
            // =========================================================
            if (response.has("newsWeight") && !response.isNull("newsWeight")) {
                stock.setNewsWeight(BigDecimal.valueOf(response.optDouble("newsWeight")));
            }
            if (response.has("expectedError") && !response.isNull("expectedError")) {
                stock.setMlExpectedError(BigDecimal.valueOf(response.optDouble("expectedError")));
            }
            if (response.has("riskLevel")) {
                stock.setMlRiskLevel(response.optString("riskLevel", stock.getMlRiskLevel()));
            }
            if (response.has("trend")) {
                stock.setMlTrend(response.optString("trend", stock.getMlTrend()));
            }
            if (response.has("momentum") && !response.isNull("momentum")) {
                stock.setMlMomentum(BigDecimal.valueOf(response.optDouble("momentum")));
            }
            if (response.has("volatility") && !response.isNull("volatility")) {
                stock.setMlVolatility(BigDecimal.valueOf(response.optDouble("volatility")));
            }
            if (response.has("modelAgreement") && !response.isNull("modelAgreement")) {
                stock.setMlModelAgreement(BigDecimal.valueOf(response.optDouble("modelAgreement")));
            }
            if (response.has("predictionQuality")) {
                stock.setMlPredictionQuality(response.optString("predictionQuality", stock.getMlPredictionQuality()));
            }
            if (response.has("signal")) {
                stock.setMlSignal(response.optString("signal", stock.getMlSignal()));
            }
            if (response.has("signalStrength") && !response.isNull("signalStrength")) {
                stock.setMlSignalStrength(BigDecimal.valueOf(response.optDouble("signalStrength")));
            }
            if (response.has("buyStrength") && !response.isNull("buyStrength")) {
                stock.setMlBuyStrength(BigDecimal.valueOf(response.optDouble("buyStrength")));
            }
            if (response.has("sellStrength") && !response.isNull("sellStrength")) {
                stock.setMlSellStrength(BigDecimal.valueOf(response.optDouble("sellStrength")));
            }
            
         // =================================new ml logics====================================

            stock.setUpdatedAt(LocalDateTime.now());
            stockDashboardRepository.save(stock);

            // 5. Update news table
            stockNewsRepository.deleteByTradingSymbol(tradingSymbol);
            if (tradingSymbol.endsWith("-EQ")) {
                stockNewsRepository.deleteByTradingSymbol(tradingSymbol.replace("-EQ", ""));
            }

            JSONArray headlines = response.optJSONArray("headlines");
            if (headlines != null) {
                for (int i = 0; i < headlines.length(); i++) {
                    JSONObject h = headlines.getJSONObject(i);
                    StockNews news = new StockNews();
                    news.setTradingSymbol(tradingSymbol);
                    news.setHeadline(truncateString(h.optString("headline", h.optString("title")), 500));
                    news.setSourceName(truncateString(h.optString("source", h.optString("source_name")), 100));
                    
                    news.setUrl(truncateString(h.optString("url", h.optString("link")), 2048));
                    
                    double itemScore = h.optDouble("sentimentScore", h.optDouble("sentiment_score", 0.0));
                    news.setSentimentScore(BigDecimal.valueOf(itemScore));
                    
                    String itemLabel = h.optString("sentimentLabel", h.optString("sentiment_label", "Neutral"));
                    news.setSentimentLabel(truncateString(itemLabel, 50));
                    
                    news.setFetchedAt(LocalDateTime.now());
                    stockNewsRepository.save(news);
                }
            }
        } catch (Exception e) {
            log.error("Error persisting news for stock [{}]: {}", tradingSymbol, e.getMessage(), e);
            throw e; // rethrow so REQUIRES_NEW rolls back ONLY this stock's transaction
        }
    }

    private double extractSentimentScore(JSONObject response) {
        if (response.has("newsSentimentScore")) return response.optDouble("newsSentimentScore", 0.0);
        if (response.has("news_sentiment_score")) return response.optDouble("news_sentiment_score", 0.0);
        if (response.has("sentiment_score")) return response.optDouble("sentiment_score", 0.0);
        if (response.has("score")) return response.optDouble("score", 0.0);
        return 0.0;
    }

    private String extractSentimentLabel(JSONObject response, double score) {
        String rawLabel = response.optString("newsSentimentLabel", 
                          response.optString("news_sentiment", 
                          response.optString("sentiment_label", "Neutral")));

        if (rawLabel.equalsIgnoreCase("null") || rawLabel.isBlank()) {
            rawLabel = "Neutral";
        }

        // Clean out pre-existing parentheses from previous formatting
        if (rawLabel.contains("(")) {
            rawLabel = rawLabel.substring(0, rawLabel.indexOf("(")).trim();
        }

        int scoreInt = (int) Math.round(score);
        if (scoreInt > 0) {
            return rawLabel + " (+" + scoreInt + ")";
        } else if (scoreInt < 0) {
            return rawLabel + " (" + scoreInt + ")";
        } else {
            return rawLabel + " (0)";
        }
    }

    private void setNewsSentimentSafely(StockDashboard stock, String label) {
        for (Method m : stock.getClass().getMethods()) {
            if ("setNewsSentiment".equals(m.getName()) || "setNewsSentimentLabel".equals(m.getName())) {
                if (m.getParameterCount() == 1 && m.getParameterTypes()[0].equals(String.class)) {
                    try {
                        m.invoke(stock, label);
                    } catch (Exception ignored) {}
                }
            }
        }
    }

    private String truncateString(String input, int maxLength) {
        if (input == null) return null;
        return input.length() > maxLength ? input.substring(0, maxLength) : input;
    }
}