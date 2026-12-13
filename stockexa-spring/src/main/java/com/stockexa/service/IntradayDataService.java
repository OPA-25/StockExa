//package com.stockexa.service;
//
//import com.stockexa.config.AngelOneConfig;
//import com.stockexa.entity.AngelOneSession;
//import com.stockexa.entity.WatchlistItem;
//import com.stockexa.repository.WatchlistRepository;
//import org.json.JSONArray;
//import org.json.JSONObject;
//import org.springframework.http.MediaType;
//import org.springframework.http.client.reactive.ReactorClientHttpConnector;
//import org.springframework.stereotype.Service;
//import org.springframework.web.reactive.function.client.WebClient;
//import reactor.netty.http.client.HttpClient;
//
//import java.time.Duration;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//@Service
//public class IntradayDataService {
//
//    private static final DateTimeFormatter ANGEL_DATE_FORMAT =
//            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
//
//    private static final int LOOKBACK_DAYS = 10;
//
//    // Widened from 400ms — 403s on ICICIBANK/RELIANCE suggest Angel One's
//    // rate limit was still being hit, likely because this fetch can run
//    // close together with the daily historical fetch. 800ms gives more room.
//    private static final long RATE_LIMIT_DELAY_MS = 800;
//
//    private final WebClient webClient;
//    private final WatchlistRepository watchlistRepository;
//    private final IntradayCandlePersistenceService persistenceService;
//    private final AngelOneAuthService angelOneAuthService;
//    private final AngelOneConfig angelOneConfig;
//
//    public IntradayDataService(WatchlistRepository watchlistRepository,
//                                IntradayCandlePersistenceService persistenceService,
//                                AngelOneAuthService angelOneAuthService,
//                                AngelOneConfig angelOneConfig) {
//        this.watchlistRepository = watchlistRepository;
//        this.persistenceService = persistenceService;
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
//    public String refreshAllIntradayData() {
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
//                int candles = fetchForStock(item, session.getJwtToken());
//                successCount++;
//                System.out.println("[IntradayDataService] " + item.getTradingSymbol() + ": " + candles + " 5-min candles stored");
//            } catch (Exception e) {
//                errors.append(item.getTradingSymbol()).append(": ").append(e.getMessage()).append("; ");
//            }
//
//            try {
//                Thread.sleep(RATE_LIMIT_DELAY_MS);
//            } catch (InterruptedException ignored) {
//                Thread.currentThread().interrupt();
//            }
//        }
//
//        String result = "Intraday data refreshed for " + successCount + "/" + watchlist.size() + " stocks.";
//        if (errors.length() > 0) {
//            result += " Errors: " + errors;
//        }
//        return result;
//    }
//
//    // No @Transactional here — this only makes the HTTP call and parses the
//    // response. The actual DB write is delegated to persistenceService,
//    // which is a separate bean with its own properly-proxied @Transactional
//    // method (see IntradayCandlePersistenceService).
//    private int fetchForStock(WatchlistItem item, String jwtToken) {
//        LocalDateTime to = LocalDateTime.now();
//        LocalDateTime from = to.minusDays(LOOKBACK_DAYS);
//
//        Map<String, String> body = new HashMap<>();
//        body.put("exchange", "NSE");
//        body.put("symboltoken", item.getToken());
//        body.put("interval", "FIVE_MINUTE");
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
//            throw new RuntimeException("No intraday candle data returned");
//        }
//
//        return persistenceService.replaceCandlesForStock(item, dataArray);
//    }
//}




package com.stockexa.service;

import com.stockexa.config.AngelOneConfig;
import com.stockexa.entity.AngelOneSession;
import com.stockexa.entity.WatchlistItem;
import com.stockexa.repository.WatchlistRepository;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class IntradayDataService {

    private static final DateTimeFormatter ANGEL_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static final int LOOKBACK_DAYS = 10;

    // 1200ms delay gives high speed while keeping API usage at ~83% of Angel One's max
    private static final long SAFE_RATE_LIMIT_DELAY_MS = 1200;
    private static final int MAX_RETRIES = 3;

    private final WebClient webClient;
    private final WatchlistRepository watchlistRepository;
    private final IntradayCandlePersistenceService persistenceService;
    private final AngelOneAuthService angelOneAuthService;
    private final AngelOneConfig angelOneConfig;

    public IntradayDataService(WatchlistRepository watchlistRepository,
                                IntradayCandlePersistenceService persistenceService,
                                AngelOneAuthService angelOneAuthService,
                                AngelOneConfig angelOneConfig) {
        this.watchlistRepository = watchlistRepository;
        this.persistenceService = persistenceService;
        this.angelOneAuthService = angelOneAuthService;
        this.angelOneConfig = angelOneConfig;

        HttpClient httpClient = HttpClient.create().responseTimeout(Duration.ofSeconds(30));
        this.webClient = WebClient.builder()
                .baseUrl("https://apiconnect.angelone.in")
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(5 * 1024 * 1024))
                .build();
    }

    public String refreshAllIntradayData() {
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
            boolean success = false;
            
            for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
                try {
                    int candles = fetchForStock(item, session.getJwtToken());
                    successCount++;
                    success = true;
                    System.out.println("[IntradayDataService] " + item.getTradingSymbol() + ": " + candles + " 5-min candles stored");
                    break;
                } catch (Exception e) {
                    if (attempt == MAX_RETRIES) {
                        errors.append(item.getTradingSymbol()).append(": ").append(e.getMessage()).append("; ");
                    } else {
                        try {
                            // On rate limit encounter, wait 12s for the minute bucket to clear
                            Thread.sleep(12000L * attempt);
                        } catch (InterruptedException ignored) {
                            Thread.currentThread().interrupt();
                        }
                    }
                }
            }

            try {
                Thread.sleep(SAFE_RATE_LIMIT_DELAY_MS);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }

        String result = "Intraday data refreshed for " + successCount + "/" + watchlist.size() + " stocks.";
        if (errors.length() > 0) {
            result += " Errors: " + errors;
        }
        return result;
    }

    private int fetchForStock(WatchlistItem item, String jwtToken) {
        LocalDateTime to = LocalDateTime.now();
        LocalDateTime from = to.minusDays(LOOKBACK_DAYS);

        Map<String, String> body = new HashMap<>();
        body.put("exchange", "NSE");
        body.put("symboltoken", item.getToken());
        body.put("interval", "FIVE_MINUTE");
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
            throw new RuntimeException("No intraday candle data returned");
        }

        return persistenceService.replaceCandlesForStock(item, dataArray);
    }
}