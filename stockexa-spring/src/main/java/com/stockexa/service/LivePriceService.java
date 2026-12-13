

//package com.stockexa.service;
//
//import com.stockexa.config.AngelOneConfig;
//import com.stockexa.entity.AngelOneSession;
//import com.stockexa.entity.StockDashboard;
//import com.stockexa.entity.WatchlistItem;
//import com.stockexa.repository.StockDashboardRepository;
//import com.stockexa.repository.WatchlistRepository;
//import com.stockexa.util.MarketHoursUtil;
//import org.json.JSONArray;
//import org.json.JSONObject;
//import org.springframework.http.MediaType;
//import org.springframework.http.client.reactive.ReactorClientHttpConnector;
//import org.springframework.stereotype.Service;
//import org.springframework.web.reactive.function.client.WebClient;
//import reactor.netty.http.client.HttpClient;
//
//import java.math.BigDecimal;
//import java.math.RoundingMode;
//import java.time.Duration;
//import java.time.LocalDateTime;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.stream.Collectors;
//
//@Service
//public class LivePriceService {
//
//    private final WebClient webClient;
//    private final WatchlistRepository watchlistRepository;
//    private final StockDashboardRepository stockDashboardRepository;
//    private final AngelOneAuthService angelOneAuthService;
//    private final AngelOneConfig angelOneConfig;
//
//    public LivePriceService(WatchlistRepository watchlistRepository,
//                             StockDashboardRepository stockDashboardRepository,
//                             AngelOneAuthService angelOneAuthService,
//                             AngelOneConfig angelOneConfig) {
//        this.watchlistRepository = watchlistRepository;
//        this.stockDashboardRepository = stockDashboardRepository;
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
//    public String refreshLivePrices() {
//        if (!MarketHoursUtil.isMarketOpen()) {
//            return "Market closed — prices frozen at last traded value.";
//        }
//
//        List<WatchlistItem> watchlist = watchlistRepository.findAll();
//        if (watchlist.isEmpty()) {
//            return "Watchlist is empty — nothing to refresh.";
//        }
//
//        AngelOneSession session = angelOneAuthService.getCurrentSession();
//        if (session == null || session.getJwtToken() == null) {
//            return "Angel One session not connected — login first.";
//        }
//
//        // If the saved session has expired, re-login automatically before fetching quotes.
//        if (session.getExpiryTime() != null && LocalDateTime.now().isAfter(session.getExpiryTime())) {
//            session = angelOneAuthService.login();
//            if (!"CONNECTED".equals(session.getStatus())) {
//                return "Session expired and re-login failed: " + session.getLastError();
//            }
//        }
//
//        List<String> tokens = watchlist.stream().map(WatchlistItem::getToken).collect(Collectors.toList());
//
//        Map<String, Object> body = new HashMap<>();
//        body.put("mode", "FULL");
//        body.put("exchangeTokens", Map.of("NSE", tokens));
//
//        String rawJson;
//        try {
//            rawJson = webClient.post()
//                    .uri("/rest/secure/angelbroking/market/v1/quote/")
//                    .header("Authorization", "Bearer " + session.getJwtToken())
//                    .header("X-PrivateKey", angelOneConfig.getApiKey())
//                    .header("X-UserType", "USER")
//                    .header("X-SourceID", "WEB")
//                    .header("X-ClientLocalIP", "127.0.0.1")
//                    .header("X-ClientPublicIP", "127.0.0.1")
//                    .header("X-MACAddress", "00:00:00:00:00:00")
//                    .contentType(MediaType.APPLICATION_JSON)
//                    .bodyValue(body)
//                    .retrieve()
//                    .bodyToMono(String.class)
//                    .block();
//        } catch (Exception e) {
//            return "Failed to fetch live quotes: " + e.getMessage();
//        }
//
//        JSONObject responseObj;
//        try {
//            responseObj = new JSONObject(rawJson);
//        } catch (Exception e) {
//            return "Could not parse quote response: " + e.getMessage();
//        }
//
//        boolean status = responseObj.optBoolean("status", false);
//        if (!status) {
//            String message = responseObj.optString("message", "Unknown error");
//            String errorCode = responseObj.optString("errorcode", "");
//            return "Angel One quote API error [" + errorCode + "]: " + message;
//        }
//
//        Object dataRaw = responseObj.opt("data");
//        if (!(dataRaw instanceof JSONObject)) {
//            return "Angel One returned no usable data for this request.";
//        }
//
//        JSONObject data = (JSONObject) dataRaw;
//        JSONArray fetched = data.optJSONArray("fetched");
//        if (fetched == null || fetched.isEmpty()) {
//            return "No quotes returned — check watchlist tokens are valid.";
//        }
//
//        int updated = 0;
//        for (int i = 0; i < fetched.length(); i++) {
//            JSONObject q = fetched.getJSONObject(i);
//            String symbolToken = q.optString("symbolToken", "");
//
//            WatchlistItem matchedItem = watchlist.stream()
//                    .filter(w -> w.getToken().equals(symbolToken))
//                    .findFirst()
//                    .orElse(null);
//            if (matchedItem == null) continue;
//
//            StockDashboard stock = stockDashboardRepository.findById(matchedItem.getTradingSymbol())
//                    .orElse(new StockDashboard());
//
//            stock.setNseCode(matchedItem.getTradingSymbol());
//            stock.setCompanyName(matchedItem.getName());
//
//            BigDecimal ltp = parseOrZero(q.opt("ltp"));
//            BigDecimal close = parseOrZero(q.opt("close"));
//            BigDecimal high = parseOrZero(q.opt("high"));
//            BigDecimal low = parseOrZero(q.opt("low"));
//
//            stock.setCmp(ltp);
//            stock.setDayHigh(high);
//            stock.setDayLow(low);
//
//            if (close.compareTo(BigDecimal.ZERO) > 0) {
//                BigDecimal changePct = ltp.subtract(close)
//                        .divide(close, 4, RoundingMode.HALF_UP)
//                        .multiply(BigDecimal.valueOf(100));
//                stock.setDayChangePct(changePct.setScale(2, RoundingMode.HALF_UP));
//            }
//
//            if (high.compareTo(low) > 0) {
//                BigDecimal rangePos = ltp.subtract(low)
//                        .divide(high.subtract(low), 4, RoundingMode.HALF_UP)
//                        .multiply(BigDecimal.valueOf(100));
//                stock.setDayRangePosPct(rangePos.setScale(2, RoundingMode.HALF_UP));
//            }
//
//            try {
//                stock.setVolumeToday(q.optLong("tradeVolume", 0));
//            } catch (Exception ignored) { }
//
//            stock.setUpdatedAt(LocalDateTime.now());
//            stockDashboardRepository.save(stock);
//            updated++;
//        }
//
//        return "Updated " + updated + " stock(s) at " + LocalDateTime.now();
//    }
//
//    private BigDecimal parseOrZero(Object value) {
//        if (value == null) return BigDecimal.ZERO;
//        try {
//            return new BigDecimal(value.toString());
//        } catch (Exception e) {
//            return BigDecimal.ZERO;
//        }
//    }
//}

//
//package com.stockexa.service;
//
//import com.stockexa.config.AngelOneConfig;
//import com.stockexa.entity.AngelOneSession;
//import com.stockexa.entity.HistoricalCandle;
//import com.stockexa.entity.StockDashboard;
//import com.stockexa.entity.WatchlistItem;
//import com.stockexa.repository.HistoricalCandleRepository;
//import com.stockexa.repository.StockDashboardRepository;
//import com.stockexa.repository.WatchlistRepository;
//import com.stockexa.util.MarketHoursUtil;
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
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.stream.Collectors;
//
//@Service
//public class LivePriceService {
//
//    private final WebClient webClient;
//    private final WatchlistRepository watchlistRepository;
//    private final StockDashboardRepository stockDashboardRepository;
//    private final HistoricalCandleRepository candleRepository;
//    private final AngelOneAuthService angelOneAuthService;
//    private final AngelOneConfig angelOneConfig;
//
//    public LivePriceService(WatchlistRepository watchlistRepository,
//                             StockDashboardRepository stockDashboardRepository,
//                             HistoricalCandleRepository candleRepository,
//                             AngelOneAuthService angelOneAuthService,
//                             AngelOneConfig angelOneConfig) {
//        this.watchlistRepository = watchlistRepository;
//        this.stockDashboardRepository = stockDashboardRepository;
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
//    public String refreshLivePrices() {
//        if (!MarketHoursUtil.isMarketOpen()) {
//            String fallbackResult = fillMissingCmpFromHistoricalClose();
//            return "Market closed — prices frozen at last traded value. " + fallbackResult;
//        }
//
//        List<WatchlistItem> watchlist = watchlistRepository.findAll();
//        if (watchlist.isEmpty()) {
//            return "Watchlist is empty — nothing to refresh.";
//        }
//
//        AngelOneSession session = angelOneAuthService.getCurrentSession();
//        if (session == null || session.getJwtToken() == null) {
//            return "Angel One session not connected — login first.";
//        }
//
//        // If the saved session has expired, re-login automatically before fetching quotes.
//        if (session.getExpiryTime() != null && LocalDateTime.now().isAfter(session.getExpiryTime())) {
//            session = angelOneAuthService.login();
//            if (!"CONNECTED".equals(session.getStatus())) {
//                return "Session expired and re-login failed: " + session.getLastError();
//            }
//        }
//
//        List<String> tokens = watchlist.stream().map(WatchlistItem::getToken).collect(Collectors.toList());
//
//        Map<String, Object> body = new HashMap<>();
//        body.put("mode", "FULL");
//        body.put("exchangeTokens", Map.of("NSE", tokens));
//
//        String rawJson;
//        try {
//            rawJson = webClient.post()
//                    .uri("/rest/secure/angelbroking/market/v1/quote/")
//                    .header("Authorization", "Bearer " + session.getJwtToken())
//                    .header("X-PrivateKey", angelOneConfig.getApiKey())
//                    .header("X-UserType", "USER")
//                    .header("X-SourceID", "WEB")
//                    .header("X-ClientLocalIP", "127.0.0.1")
//                    .header("X-ClientPublicIP", "127.0.0.1")
//                    .header("X-MACAddress", "00:00:00:00:00:00")
//                    .contentType(MediaType.APPLICATION_JSON)
//                    .bodyValue(body)
//                    .retrieve()
//                    .bodyToMono(String.class)
//                    .block();
//        } catch (Exception e) {
//            return "Failed to fetch live quotes: " + e.getMessage();
//        }
//
//        JSONObject responseObj;
//        try {
//            responseObj = new JSONObject(rawJson);
//        } catch (Exception e) {
//            return "Could not parse quote response: " + e.getMessage();
//        }
//
//        boolean status = responseObj.optBoolean("status", false);
//        if (!status) {
//            String message = responseObj.optString("message", "Unknown error");
//            String errorCode = responseObj.optString("errorcode", "");
//            return "Angel One quote API error [" + errorCode + "]: " + message;
//        }
//
//        Object dataRaw = responseObj.opt("data");
//        if (!(dataRaw instanceof JSONObject)) {
//            return "Angel One returned no usable data for this request.";
//        }
//
//        JSONObject data = (JSONObject) dataRaw;
//        JSONArray fetched = data.optJSONArray("fetched");
//        if (fetched == null || fetched.isEmpty()) {
//            return "No quotes returned — check watchlist tokens are valid.";
//        }
//
//        int updated = 0;
//        for (int i = 0; i < fetched.length(); i++) {
//            JSONObject q = fetched.getJSONObject(i);
//            String symbolToken = q.optString("symbolToken", "");
//
//            WatchlistItem matchedItem = watchlist.stream()
//                    .filter(w -> w.getToken().equals(symbolToken))
//                    .findFirst()
//                    .orElse(null);
//            if (matchedItem == null) continue;
//
//            StockDashboard stock = stockDashboardRepository.findById(matchedItem.getTradingSymbol())
//                    .orElse(new StockDashboard());
//
//            stock.setNseCode(matchedItem.getTradingSymbol());
//            stock.setCompanyName(matchedItem.getName());
//
//            BigDecimal ltp = parseOrZero(q.opt("ltp"));
//            BigDecimal close = parseOrZero(q.opt("close"));
//            BigDecimal high = parseOrZero(q.opt("high"));
//            BigDecimal low = parseOrZero(q.opt("low"));
//
////            stock.setCmp(ltp);
////            stock.setDayHigh(high);
////            stock.setDayLow(low);
//            
//            stock.setCmp(ltp);
//            stock.setDayHigh(high);
//            stock.setDayLow(low);
//
//            // Live (unrealized) P&L for whatever 5-min trade is currently open —
//            // updates on every live price tick (~8s), not just every 5 minutes.
//            // This is what makes "Live 5m P&L" actually move continuously between
//            // the real settlement cycles in IntradayPredictionService.
//            if (stock.getOpenTradeEntryPrice() != null) {
//                BigDecimal unrealizedPnl = ltp.subtract(stock.getOpenTradeEntryPrice())
//                        .setScale(2, RoundingMode.HALF_UP);
//                stock.setSimulatedPnl(unrealizedPnl);
//            }
//
//            if (close.compareTo(BigDecimal.ZERO) > 0) {
//                BigDecimal changePct = ltp.subtract(close)
//                        .divide(close, 4, RoundingMode.HALF_UP)
//                        .multiply(BigDecimal.valueOf(100));
//                stock.setDayChangePct(changePct.setScale(2, RoundingMode.HALF_UP));
//            }
//
//            if (high.compareTo(low) > 0) {
//                BigDecimal rangePos = ltp.subtract(low)
//                        .divide(high.subtract(low), 4, RoundingMode.HALF_UP)
//                        .multiply(BigDecimal.valueOf(100));
//                stock.setDayRangePosPct(rangePos.setScale(2, RoundingMode.HALF_UP));
//            }
//
//            try {
//                stock.setVolumeToday(q.optLong("tradeVolume", 0));
//            } catch (Exception ignored) { }
//
//            stock.setUpdatedAt(LocalDateTime.now());
//            stockDashboardRepository.save(stock);
//            updated++;
//        }
//
//        return "Updated " + updated + " stock(s) at " + LocalDateTime.now();
//    }
//
//    /** When the market is closed, any stock that never got a live quote (e.g.
//     *  added to the watchlist after hours) would otherwise show a blank CMP
//     *  forever. This fills CMP/Day High/Day Low/Change% from the most recent
//     *  stored historical candle instead — the same "last traded value" a real
//     *  broker app shows after close, just sourced from our own daily candle
//     *  data rather than a live tick. */
//    @Transactional
//    public String fillMissingCmpFromHistoricalClose() {
//        List<WatchlistItem> watchlist = watchlistRepository.findAll();
//        int filled = 0;
//
//        for (WatchlistItem item : watchlist) {
//            StockDashboard stock = stockDashboardRepository.findById(item.getTradingSymbol()).orElse(null);
//
//            boolean needsFallback = (stock == null) || stock.getCmp() == null;
//            if (!needsFallback) continue;
//
//            List<HistoricalCandle> candles = candleRepository.findByTokenOrderByCandleDateAsc(item.getToken());
//            if (candles.isEmpty()) continue; // no historical data yet either — nothing to fall back to
//
//            HistoricalCandle latest = candles.get(candles.size() - 1);
//            HistoricalCandle previous = candles.size() >= 2 ? candles.get(candles.size() - 2) : null;
//
//            if (stock == null) {
//                stock = new StockDashboard();
//                stock.setNseCode(item.getTradingSymbol());
//                stock.setCompanyName(item.getName());
//            }
//
//            stock.setCmp(latest.getClosePrice());
//            stock.setDayHigh(latest.getHighPrice());
//            stock.setDayLow(latest.getLowPrice());
//            stock.setVolumeToday(latest.getVolume());
//
//            if (previous != null && previous.getClosePrice().compareTo(BigDecimal.ZERO) > 0) {
//                BigDecimal changePct = latest.getClosePrice().subtract(previous.getClosePrice())
//                        .divide(previous.getClosePrice(), 4, RoundingMode.HALF_UP)
//                        .multiply(BigDecimal.valueOf(100));
//                stock.setDayChangePct(changePct.setScale(2, RoundingMode.HALF_UP));
//            }
//
//            stock.setUpdatedAt(LocalDateTime.now());
//            stockDashboardRepository.save(stock);
//            filled++;
//        }
//
//        return filled > 0 ? "(Filled last-close price for " + filled + " new stock(s).)" : "";
//    }
//
//    private BigDecimal parseOrZero(Object value) {
//        if (value == null) return BigDecimal.ZERO;
//        try {
//            return new BigDecimal(value.toString());
//        } catch (Exception e) {
//            return BigDecimal.ZERO;
//        }
//    }
//}




package com.stockexa.service;

import com.stockexa.config.AngelOneConfig;
import com.stockexa.entity.AngelOneSession;
import com.stockexa.entity.HistoricalCandle;
import com.stockexa.entity.StockDashboard;
import com.stockexa.entity.WatchlistItem;
import com.stockexa.repository.HistoricalCandleRepository;
import com.stockexa.repository.StockDashboardRepository;
import com.stockexa.repository.WatchlistRepository;
import com.stockexa.util.MarketHoursUtil;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class LivePriceService {

    private final WebClient webClient;
    private final WatchlistRepository watchlistRepository;
    private final StockDashboardRepository stockDashboardRepository;
    private final HistoricalCandleRepository candleRepository;
    private final AngelOneAuthService angelOneAuthService;
    private final AngelOneConfig angelOneConfig;

    public LivePriceService(WatchlistRepository watchlistRepository,
                             StockDashboardRepository stockDashboardRepository,
                             HistoricalCandleRepository candleRepository,
                             AngelOneAuthService angelOneAuthService,
                             AngelOneConfig angelOneConfig) {
        this.watchlistRepository = watchlistRepository;
        this.stockDashboardRepository = stockDashboardRepository;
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

    public String refreshLivePrices() {
        if (!MarketHoursUtil.isMarketOpen()) {
            String fallbackResult = fillMissingCmpFromHistoricalClose();
            return "Market closed — prices frozen at last traded value. " + fallbackResult;
        }

        List<WatchlistItem> watchlist = watchlistRepository.findAll();
        if (watchlist.isEmpty()) {
            return "Watchlist is empty — nothing to refresh.";
        }

        AngelOneSession session = angelOneAuthService.getCurrentSession();
        if (session == null || session.getJwtToken() == null) {
            return "Angel One session not connected — login first.";
        }

        // If the saved session has expired, re-login automatically before fetching quotes.
        if (session.getExpiryTime() != null && LocalDateTime.now().isAfter(session.getExpiryTime())) {
            session = angelOneAuthService.login();
            if (!"CONNECTED".equals(session.getStatus())) {
                return "Session expired and re-login failed: " + session.getLastError();
            }
        }

        List<String> tokens = watchlist.stream().map(WatchlistItem::getToken).collect(Collectors.toList());

        Map<String, Object> body = new HashMap<>();
        body.put("mode", "FULL");
        body.put("exchangeTokens", Map.of("NSE", tokens));

        String rawJson;
        try {
            rawJson = webClient.post()
                    .uri("/rest/secure/angelbroking/market/v1/quote/")
                    .header("Authorization", "Bearer " + session.getJwtToken())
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
        } catch (Exception e) {
            return "Failed to fetch live quotes: " + e.getMessage();
        }

        JSONObject responseObj;
        try {
            responseObj = new JSONObject(rawJson);
        } catch (Exception e) {
            return "Could not parse quote response: " + e.getMessage();
        }

        boolean status = responseObj.optBoolean("status", false);
        if (!status) {
            String message = responseObj.optString("message", "Unknown error");
            String errorCode = responseObj.optString("errorcode", "");
            return "Angel One quote API error [" + errorCode + "]: " + message;
        }

        Object dataRaw = responseObj.opt("data");
        if (!(dataRaw instanceof JSONObject)) {
            return "Angel One returned no usable data for this request.";
        }

        JSONObject data = (JSONObject) dataRaw;
        JSONArray fetched = data.optJSONArray("fetched");
        if (fetched == null || fetched.isEmpty()) {
            return "No quotes returned — check watchlist tokens are valid.";
        }

        int updated = 0;
        for (int i = 0; i < fetched.length(); i++) {
            JSONObject q = fetched.getJSONObject(i);
            String symbolToken = q.optString("symbolToken", "");

            WatchlistItem matchedItem = watchlist.stream()
                    .filter(w -> w.getToken().equals(symbolToken))
                    .findFirst()
                    .orElse(null);
            if (matchedItem == null) continue;

            StockDashboard stock = stockDashboardRepository.findById(matchedItem.getTradingSymbol())
                    .orElse(new StockDashboard());

            stock.setNseCode(matchedItem.getTradingSymbol());
            stock.setCompanyName(matchedItem.getName());

            BigDecimal ltp = parseOrZero(q.opt("ltp"));
            BigDecimal close = parseOrZero(q.opt("close"));
            BigDecimal high = parseOrZero(q.opt("high"));
            BigDecimal low = parseOrZero(q.opt("low"));

            stock.setCmp(ltp);
            stock.setDayHigh(high);
            stock.setDayLow(low);

            // Live (unrealized) P&L for whatever 5-min trade is currently open —
            // updates on every live price tick (~8s), not just every 5 minutes.
            if (stock.getOpenTradeEntryPrice() != null && stock.getOpenTradeEntryPrice().compareTo(BigDecimal.ZERO) > 0) {
                boolean isSellTrade = "Sell".equalsIgnoreCase(stock.getAction())
                        || "Bearish".equalsIgnoreCase(stock.getOverallVerdict());

                BigDecimal rawPnl;
                if (isSellTrade) {
                    // Short/Sell position: Profit when price drops below entry
                    rawPnl = stock.getOpenTradeEntryPrice().subtract(ltp);
                } else {
                    // Long/Buy position: Profit when price rises above entry
                    rawPnl = ltp.subtract(stock.getOpenTradeEntryPrice());
                }

                BigDecimal unrealizedPnl = rawPnl.setScale(2, RoundingMode.HALF_UP);
                stock.setSimulatedPnl(unrealizedPnl);
            } else {
                stock.setSimulatedPnl(BigDecimal.ZERO);
            }

            if (close.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal changePct = ltp.subtract(close)
                        .divide(close, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                stock.setDayChangePct(changePct.setScale(2, RoundingMode.HALF_UP));
            }

            if (high.compareTo(low) > 0) {
                BigDecimal rangePos = ltp.subtract(low)
                        .divide(high.subtract(low), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                stock.setDayRangePosPct(rangePos.setScale(2, RoundingMode.HALF_UP));
            }

            try {
                stock.setVolumeToday(q.optLong("tradeVolume", 0));
            } catch (Exception ignored) { }

            stock.setUpdatedAt(LocalDateTime.now());
            stockDashboardRepository.save(stock);
            updated++;
        }

        return "Updated " + updated + " stock(s) at " + LocalDateTime.now();
    }

    /** When the market is closed, any stock that never got a live quote (e.g.
     *  added to the watchlist after hours) would otherwise show a blank CMP
     *  forever. This fills CMP/Day High/Day Low/Change% from the most recent
     *  stored historical candle instead — the same "last traded value" a real
     *  broker app shows after close, just sourced from our own daily candle
     *  data rather than a live tick. */
    @Transactional
    public String fillMissingCmpFromHistoricalClose() {
        List<WatchlistItem> watchlist = watchlistRepository.findAll();
        int filled = 0;

        for (WatchlistItem item : watchlist) {
            StockDashboard stock = stockDashboardRepository.findById(item.getTradingSymbol()).orElse(null);

            boolean needsFallback = (stock == null) || stock.getCmp() == null;
            if (!needsFallback) continue;

            List<HistoricalCandle> candles = candleRepository.findByTokenOrderByCandleDateAsc(item.getToken());
            if (candles.isEmpty()) continue; // no historical data yet either — nothing to fall back to

            HistoricalCandle latest = candles.get(candles.size() - 1);
            HistoricalCandle previous = candles.size() >= 2 ? candles.get(candles.size() - 2) : null;

            if (stock == null) {
                stock = new StockDashboard();
                stock.setNseCode(item.getTradingSymbol());
                stock.setCompanyName(item.getName());
            }

            stock.setCmp(latest.getClosePrice());
            stock.setDayHigh(latest.getHighPrice());
            stock.setDayLow(latest.getLowPrice());
            stock.setVolumeToday(latest.getVolume());

            if (previous != null && previous.getClosePrice().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal changePct = latest.getClosePrice().subtract(previous.getClosePrice())
                        .divide(previous.getClosePrice(), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                stock.setDayChangePct(changePct.setScale(2, RoundingMode.HALF_UP));
            }

            stock.setUpdatedAt(LocalDateTime.now());
            stockDashboardRepository.save(stock);
            filled++;
        }

        return filled > 0 ? "(Filled last-close price for " + filled + " new stock(s).)" : "";
    }

    private BigDecimal parseOrZero(Object value) {
        if (value == null) return BigDecimal.ZERO;
        try {
            return new BigDecimal(value.toString());
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }
}