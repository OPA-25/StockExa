//package com.stockexa.service;
//
//import com.stockexa.entity.StockDashboard;
//import com.stockexa.entity.StockNews;
//import com.stockexa.entity.WatchlistItem;
//import com.stockexa.repository.StockDashboardRepository;
//import com.stockexa.repository.StockNewsRepository;
//import com.stockexa.repository.WatchlistRepository;
//import org.json.JSONArray;
//import org.json.JSONObject;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.http.client.reactive.ReactorClientHttpConnector;
//import org.springframework.stereotype.Service;
//import org.springframework.web.reactive.function.client.WebClient;
//import reactor.netty.http.client.HttpClient;
//
//import java.math.BigDecimal;
//import java.net.URLEncoder;
//import java.nio.charset.StandardCharsets;
//import java.time.Duration;
//import java.time.LocalDateTime;
//import java.util.List;
//
//@Service
//public class NewsPredictionService {
//
//    private static final Logger log = LoggerFactory.getLogger(NewsPredictionService.class);
//
//    private final WebClient webClient;
//    private final WatchlistRepository watchlistRepository;
//    private final StockDashboardRepository stockDashboardRepository;
//    private final StockNewsRepository stockNewsRepository;
//
//    public NewsPredictionService(WatchlistRepository watchlistRepository,
//                                  StockDashboardRepository stockDashboardRepository,
//                                  StockNewsRepository stockNewsRepository) {
//        this.watchlistRepository = watchlistRepository;
//        this.stockDashboardRepository = stockDashboardRepository;
//        this.stockNewsRepository = stockNewsRepository;
//
//        HttpClient httpClient = HttpClient.create().responseTimeout(Duration.ofSeconds(30));
//        this.webClient = WebClient.builder()
//                .baseUrl("http://localhost:5001")
//                .clientConnector(new ReactorClientHttpConnector(httpClient))
//                .build();
//    }
//
//    public String refreshAllNewsSentiment() {
//        List<WatchlistItem> watchlist = watchlistRepository.findAll();
//        int updated = 0;
//        StringBuilder errors = new StringBuilder();
//
//        for (WatchlistItem item : watchlist) {
//            try {
//                String tradingSymbol = item.getTradingSymbol();
//                String companyName = URLEncoder.encode(item.getName(), StandardCharsets.UTF_8);
//
//                String rawJson = webClient.get()
//                        .uri("/predict-with-news/" + tradingSymbol + "/" + companyName)
//                        .retrieve()
//                        .bodyToMono(String.class)
//                        .block();
//
//                if (rawJson == null || rawJson.trim().isEmpty()) {
//                    errors.append(tradingSymbol).append(": Empty response from Python service; ");
//                    continue;
//                }
//
//                JSONObject response = new JSONObject(rawJson);
//                if (response.has("error")) {
//                    errors.append(tradingSymbol).append(": ").append(response.getString("error")).append("; ");
//                    continue;
//                }
//
//                StockDashboard stock = stockDashboardRepository.findById(tradingSymbol).orElse(null);
//                if (stock == null) {
//                    log.warn("Stock dashboard entry not found for symbol: {}", tradingSymbol);
//                    continue;
//                }
//
//                stock.setNewsSentimentScore(BigDecimal.valueOf(response.optDouble("newsSentimentScore", 0.0)));
//                
//                String sentimentLabel = response.optString("newsSentimentLabel", "Neutral");
//                stock.setNewsSentimentLabel(truncateString(sentimentLabel, 50));
//                
//                stock.setCombinedProbabilityUp(BigDecimal.valueOf(response.optDouble("combinedProbabilityUp", 0.0)));
//                stock.setUpdatedAt(LocalDateTime.now());
//                
//                stockDashboardRepository.save(stock);
//
//                // Fetch and store individual news headlines
//                fetchAndStoreHeadlines(tradingSymbol, item.getName());
//
//                updated++;
//
//                // Rate-limit buffer
//                Thread.sleep(500);
//
//            } catch (Exception e) {
//                log.error("Failed news sentiment processing for symbol [{}]: {}", item.getTradingSymbol(), e.getMessage(), e);
//                errors.append(item.getTradingSymbol()).append(": ").append(e.getMessage()).append("; ");
//            }
//        }
//
//        String result = "News sentiment updated for " + updated + "/" + watchlist.size() + " stock(s).";
//        if (errors.length() > 0) {
//            result += " Errors: " + errors;
//        }
//        return result;
//    }
//
//    private void fetchAndStoreHeadlines(String tradingSymbol, String companyName) {
//        try {
//            String encodedName = URLEncoder.encode(companyName, StandardCharsets.UTF_8);
//            String rawJson = webClient.get()
//                    .uri("/news-sentiment/" + tradingSymbol + "/" + encodedName)
//                    .retrieve()
//                    .bodyToMono(String.class)
//                    .block();
//
//            if (rawJson == null || rawJson.trim().isEmpty()) {
//                return;
//            }
//
//            JSONObject response = new JSONObject(rawJson);
//            JSONArray headlines = response.optJSONArray("headlines");
//            if (headlines == null) return;
//
//            stockNewsRepository.deleteByTradingSymbol(tradingSymbol);
//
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
//
//            StockDashboard stock = stockDashboardRepository.findById(tradingSymbol).orElse(null);
//            if (stock != null) {
//                stock.setNewsHeadlineCount(headlines.length());
//                stockDashboardRepository.save(stock);
//            }
//        } catch (Exception ex) {
//            log.warn("Supplementary headline fetch failed for symbol [{}]: {}", tradingSymbol, ex.getMessage());
//        }
//    }
//
//    private String truncateString(String input, int maxLength) {
//        if (input == null) return null;
//        return input.length() > maxLength ? input.substring(0, maxLength) : input;
//    }
//}





package com.stockexa.service;

import com.stockexa.entity.WatchlistItem;
import com.stockexa.repository.WatchlistRepository;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

@Service
public class NewsPredictionService {

    private static final Logger log = LoggerFactory.getLogger(NewsPredictionService.class);

    private final WebClient webClient;
    private final WatchlistRepository watchlistRepository;
    private final StockNewsPersistenceService persistenceService;

    public NewsPredictionService(WatchlistRepository watchlistRepository,
                                  StockNewsPersistenceService persistenceService) {
        this.watchlistRepository = watchlistRepository;
        this.persistenceService = persistenceService;

        HttpClient httpClient = HttpClient.create().responseTimeout(Duration.ofSeconds(30));
        this.webClient = WebClient.builder()
                .baseUrl("http://localhost:5001")
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }

    // Deliberately NOT @Transactional here — this method only orchestrates
    // the loop and HTTP calls. Each stock's actual DB write happens inside
    // persistenceService.saveNewsForStock(...), which is its own bean with
    // its own @Transactional method, so each stock commits independently.
    public String refreshAllNewsSentiment() {
        List<WatchlistItem> watchlist = watchlistRepository.findAll();
        int updated = 0;
        StringBuilder errors = new StringBuilder();

        for (WatchlistItem item : watchlist) {
            try {
                String tradingSymbol = item.getTradingSymbol();
                String companyName = URLEncoder.encode(item.getName(), StandardCharsets.UTF_8);

                String rawJson = webClient.get()
                        .uri("/predict-with-news/" + tradingSymbol + "/" + companyName)
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();

                if (rawJson == null || rawJson.trim().isEmpty()) {
                    errors.append(tradingSymbol).append(": Empty response from Python service; ");
                    continue;
                }

                JSONObject response = new JSONObject(rawJson);
                if (response.has("error")) {
                    errors.append(tradingSymbol).append(": ").append(response.getString("error")).append("; ");
                    continue;
                }

                persistenceService.saveNewsForStock(tradingSymbol, response);
                updated++;

                Thread.sleep(500);

            } catch (Exception e) {
                log.error("Failed news sentiment processing for symbol [{}]: {}", item.getTradingSymbol(), e.getMessage(), e);
                errors.append(item.getTradingSymbol()).append(": ").append(e.getMessage()).append("; ");
            }
        }

        String result = "News sentiment updated for " + updated + "/" + watchlist.size() + " stock(s).";
        if (errors.length() > 0) {
            result += " Errors: " + errors;
        }
        return result;
    }
}