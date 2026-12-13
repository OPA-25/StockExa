//
//
//
//
//package com.stockexa.service;
//
//import com.stockexa.config.AngelOneConfig;
//import com.stockexa.entity.AngelOneSession;
//import com.stockexa.entity.HistoricalCandle;
//import com.stockexa.entity.WatchlistItem;
//import com.stockexa.repository.HistoricalCandleRepository;
//import com.stockexa.repository.WatchlistRepository;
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
//import java.time.Duration;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//@Service
//public class HistoricalDataService {
//
//    private static final DateTimeFormatter ANGEL_DATE_FORMAT =
//            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
//
//    private static final int HISTORY_DAYS = 750;
//
//    private final WebClient webClient;
//    private final WatchlistRepository watchlistRepository;
//    private final HistoricalCandleRepository candleRepository;
//    private final AngelOneAuthService angelOneAuthService;
//    private final AngelOneConfig angelOneConfig;
//
//    public HistoricalDataService(WatchlistRepository watchlistRepository,
//                                  HistoricalCandleRepository candleRepository,
//                                  AngelOneAuthService angelOneAuthService,
//                                  AngelOneConfig angelOneConfig) {
//        this.watchlistRepository = watchlistRepository;
//        this.candleRepository = candleRepository;
//        this.angelOneAuthService = angelOneAuthService;
//        this.angelOneConfig = angelOneConfig;
//
//        HttpClient httpClient = HttpClient.create().responseTimeout(Duration.ofSeconds(30));
//        this.webClient = WebClient.builder()
//                .baseUrl("https://apiconnect.angelone.in")
//                .clientConnector(new ReactorClientHttpConnector(httpClient))
//                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(5 * 1024 * 1024))
//                .build();
//    }
//
//    /** Fetches ~750 days of daily candles for every watchlist stock and replaces
//     *  whatever was stored before for that stock. Used by the daily scheduler
//     *  and the manual "Fetch Historical Data" button. */
//    @Transactional
//    public String refreshAllHistoricalData() {
//        List<WatchlistItem> watchlist = watchlistRepository.findAll();
//        if (watchlist.isEmpty()) {
//            return "Watchlist is empty — nothing to fetch.";
//        }
//
//        AngelOneSession session = angelOneAuthService.getCurrentSession();
//        if (session == null || session.getJwtToken() == null) {
//            return "Angel One session not connected — login first.";
//        }
//
//        int successCount = 0;
//        StringBuilder errors = new StringBuilder();
//
//        for (WatchlistItem item : watchlist) {
//            try {
//                int candles = fetchAndStoreForStock(item, session.getJwtToken());
//                successCount++;
//                System.out.println("[HistoricalDataService] " + item.getTradingSymbol() + ": " + candles + " candles stored");
//            } catch (Exception e) {
//                errors.append(item.getTradingSymbol()).append(": ").append(e.getMessage()).append("; ");
//            }
//
//            // Angel One's historical API has a strict rate limit (a handful of
//            // requests/second). Without this pause, back-to-back calls across a
//            // watchlist get rejected with 403 partway through.
//            try {
//                Thread.sleep(400);
//            } catch (InterruptedException ignored) {
//                Thread.currentThread().interrupt();
//            }
//        }
//
//        String result = "Historical data refreshed for " + successCount + "/" + watchlist.size() + " stocks.";
//        if (errors.length() > 0) {
//            result += " Errors: " + errors;
//        }
//        return result;
//    }
//
//    /** Fetches historical candles for a SINGLE stock only — called right after
//     *  a stock is added to the watchlist, so it doesn't sit invisible on the
//     *  dashboard (indicators skip stocks with <20 stored candles) waiting for
//     *  the next full/daily refresh. */
//    @Transactional
//    public String fetchHistoricalForSingleStock(WatchlistItem item) {
//        AngelOneSession session = angelOneAuthService.getCurrentSession();
//        if (session == null || session.getJwtToken() == null) {
//            return "Angel One session not connected — skipped historical fetch for " + item.getTradingSymbol();
//        }
//
//        try {
//            int candles = fetchAndStoreForStock(item, session.getJwtToken());
//            return "Historical data loaded for " + item.getTradingSymbol() + " (" + candles + " candles).";
//        } catch (Exception e) {
//            return "Failed to load historical data for " + item.getTradingSymbol() + ": " + e.getMessage();
//        }
//    }
//
//    private int fetchAndStoreForStock(WatchlistItem item, String jwtToken) {
//        LocalDateTime to = LocalDateTime.now();
//        LocalDateTime from = to.minusDays(HISTORY_DAYS);
//
//        Map<String, String> body = new HashMap<>();
//        body.put("exchange", "NSE");
//        body.put("symboltoken", item.getToken());
//        body.put("interval", "ONE_DAY");
//        body.put("fromdate", from.format(ANGEL_DATE_FORMAT));
//        body.put("todate", to.format(ANGEL_DATE_FORMAT));
//
//        String rawJson = webClient.post()
//                .uri("/rest/secure/angelbroking/historical/v1/getCandleData")
//                .header("Authorization", "Bearer " + jwtToken)
//                .header("X-PrivateKey", angelOneConfig.getApiKey())
//                .header("X-UserType", "USER")
//                .header("X-SourceID", "WEB")
//                .header("X-ClientLocalIP", "127.0.0.1")
//                .header("X-ClientPublicIP", "127.0.0.1")
//                .header("X-MACAddress", "00:00:00:00:00:00")
//                .contentType(MediaType.APPLICATION_JSON)
//                .bodyValue(body)
//                .retrieve()
//                .bodyToMono(String.class)
//                .block();
//
//        JSONObject responseObj = new JSONObject(rawJson);
//        if (!responseObj.optBoolean("status", false)) {
//            throw new RuntimeException(responseObj.optString("message", "Unknown Angel One error"));
//        }
//
//        JSONArray dataArray = responseObj.optJSONArray("data");
//        if (dataArray == null || dataArray.isEmpty()) {
//            throw new RuntimeException("No candle data returned");
//        }
//
//        candleRepository.deleteByToken(item.getToken());
//
//        int stored = 0;
//        for (int i = 0; i < dataArray.length(); i++) {
//            JSONArray candle = dataArray.getJSONArray(i);
//            String timestamp = candle.getString(0);
//            LocalDate candleDate = LocalDate.parse(timestamp.substring(0, 10));
//
//            HistoricalCandle entity = new HistoricalCandle();
//            entity.setToken(item.getToken());
//            entity.setTradingSymbol(item.getTradingSymbol());
//            entity.setCandleDate(candleDate);
//            entity.setOpenPrice(BigDecimal.valueOf(candle.getDouble(1)));
//            entity.setHighPrice(BigDecimal.valueOf(candle.getDouble(2)));
//            entity.setLowPrice(BigDecimal.valueOf(candle.getDouble(3)));
//            entity.setClosePrice(BigDecimal.valueOf(candle.getDouble(4)));
//            entity.setVolume(candle.getLong(5));
//
//            candleRepository.save(entity);
//            stored++;
//        }
//
//        return stored;
//    }
//}




package com.stockexa.service;

import com.stockexa.config.AngelOneConfig;
import com.stockexa.entity.AngelOneSession;
import com.stockexa.entity.HistoricalCandle;
import com.stockexa.entity.WatchlistItem;
import com.stockexa.repository.HistoricalCandleRepository;
import com.stockexa.repository.WatchlistRepository;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class HistoricalDataService {

    private static final DateTimeFormatter ANGEL_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static final int HISTORY_DAYS = 750;

    // 1200ms delay keeps API calls safely below Angel One rate limits (~50 req/min)
    private static final long SAFE_RATE_LIMIT_DELAY_MS = 1200;
    private static final int MAX_RETRIES = 3;

    private final WebClient webClient;
    private final WatchlistRepository watchlistRepository;
    private final HistoricalCandleRepository candleRepository;
    private final AngelOneAuthService angelOneAuthService;
    private final AngelOneConfig angelOneConfig;

    public HistoricalDataService(WatchlistRepository watchlistRepository,
                                  HistoricalCandleRepository candleRepository,
                                  AngelOneAuthService angelOneAuthService,
                                  AngelOneConfig angelOneConfig) {
        this.watchlistRepository = watchlistRepository;
        this.candleRepository = candleRepository;
        this.angelOneAuthService = angelOneAuthService;
        this.angelOneConfig = angelOneConfig;

        HttpClient httpClient = HttpClient.create().responseTimeout(Duration.ofSeconds(30));
        this.webClient = WebClient.builder()
                .baseUrl("https://apiconnect.angelone.in")
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(5 * 1024 * 1024))
                .build();
    }

    /** Fetches ~750 days of daily candles for every stock in the watchlist. */
    public String refreshAllHistoricalData() {
        List<WatchlistItem> watchlist = watchlistRepository.findAll();
        if (watchlist.isEmpty()) {
            return "Watchlist is empty — nothing to fetch.";
        }

        AngelOneSession session = angelOneAuthService.getCurrentSession();
        if (session == null || session.getJwtToken() == null) {
            return "Angel One session not connected — login first.";
        }

        int successCount = 0;
        StringBuilder errors = new StringBuilder();

        for (WatchlistItem item : watchlist) {
            try {
                int candles = fetchAndStoreForStockWithRetry(item, session.getJwtToken());
                successCount++;
                System.out.println("[HistoricalDataService] " + item.getTradingSymbol() + ": " + candles + " candles stored");
            } catch (Exception e) {
                errors.append(item.getTradingSymbol()).append(": ").append(e.getMessage()).append("; ");
            }

            try {
                Thread.sleep(SAFE_RATE_LIMIT_DELAY_MS);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }

        String result = "Historical data refreshed for " + successCount + "/" + watchlist.size() + " stocks.";
        if (errors.length() > 0) {
            result += " Errors: " + errors;
        }
        return result;
    }

    /**
     * Fetches historical candles for a SINGLE stock (used when adding a new stock to watchlist).
     */
    public String fetchHistoricalForSingleStock(WatchlistItem item) {
        AngelOneSession session = angelOneAuthService.getCurrentSession();
        if (session == null || session.getJwtToken() == null) {
            return "Angel One session not connected — skipped historical fetch for " + item.getTradingSymbol();
        }

        try {
            int candles = fetchAndStoreForStockWithRetry(item, session.getJwtToken());
            return "Historical data loaded for " + item.getTradingSymbol() + " (" + candles + " candles).";
        } catch (Exception e) {
            return "Failed to load historical data for " + item.getTradingSymbol() + ": " + e.getMessage();
        }
    }

    private int fetchAndStoreForStockWithRetry(WatchlistItem item, String jwtToken) {
        Exception lastException = null;

        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                // 1. Fetch raw API response from Angel One
                JSONArray dataArray = fetchCandlesFromApi(item, jwtToken);

                // 2. Persist in DB inside transactional boundaries
                return replaceCandlesInDb(item, dataArray);
            } catch (Exception e) {
                lastException = e;
                if (attempt < MAX_RETRIES) {
                    try {
                        // On 403 or rate limit, pause 12s to clear Angel One's minute window
                        Thread.sleep(12000L * attempt);
                    } catch (InterruptedException ignored) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }
        throw new RuntimeException(lastException != null ? lastException.getMessage() : "Unknown retry error");
    }

    private JSONArray fetchCandlesFromApi(WatchlistItem item, String jwtToken) {
        LocalDateTime to = LocalDateTime.now();
        LocalDateTime from = to.minusDays(HISTORY_DAYS);

        Map<String, String> body = new HashMap<>();
        body.put("exchange", "NSE");
        body.put("symboltoken", item.getToken());
        body.put("interval", "ONE_DAY");
        body.put("fromdate", from.format(ANGEL_DATE_FORMAT));
        body.put("todate", to.format(ANGEL_DATE_FORMAT));

        String rawJson = webClient.post()
                .uri("/rest/secure/angelbroking/historical/v1/getCandleData")
                .header("Authorization", "Bearer " + jwtToken)
                .header("X-PrivateKey", angelOneConfig.getApiKey())
                .header("X-UserType", "USER")
                .header("X-SourceID", "WEB")
                .header("X-ClientLocalIP", "127.0.0.1")
                .header("X-ClientPublicIP", "127.0.0.1")
                .header("X-MACAddress", "00:00:00:00:00:00")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        JSONObject responseObj = new JSONObject(rawJson);
        if (!responseObj.optBoolean("status", false)) {
            throw new RuntimeException(responseObj.optString("message", "Unknown Angel One error"));
        }

        JSONArray dataArray = responseObj.optJSONArray("data");
        if (dataArray == null || dataArray.isEmpty()) {
            throw new RuntimeException("No candle data returned");
        }

        return dataArray;
    }

    @Transactional
    public int replaceCandlesInDb(WatchlistItem item, JSONArray dataArray) {
        candleRepository.deleteByToken(item.getToken());

        List<HistoricalCandle> candlesToSave = new ArrayList<>();
        for (int i = 0; i < dataArray.length(); i++) {
            JSONArray candle = dataArray.getJSONArray(i);
            String timestamp = candle.getString(0);
            LocalDate candleDate = LocalDate.parse(timestamp.substring(0, 10));

            HistoricalCandle entity = new HistoricalCandle();
            entity.setToken(item.getToken());
            entity.setTradingSymbol(item.getTradingSymbol());
            entity.setCandleDate(candleDate);
            entity.setOpenPrice(BigDecimal.valueOf(candle.getDouble(1)));
            entity.setHighPrice(BigDecimal.valueOf(candle.getDouble(2)));
            entity.setLowPrice(BigDecimal.valueOf(candle.getDouble(3)));
            entity.setClosePrice(BigDecimal.valueOf(candle.getDouble(4)));
            entity.setVolume(candle.getLong(5));

            candlesToSave.add(entity);
        }

        candleRepository.saveAll(candlesToSave);
        return candlesToSave.size();
    }
}