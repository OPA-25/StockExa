//package com.stockexa.service;
//
//
//
//import com.stockexa.config.AngelOneConfig;
//import com.stockexa.entity.AngelOneSession;
//import com.stockexa.entity.OptionInstrument;
//import com.stockexa.entity.StockDashboard;
//import com.stockexa.repository.OptionInstrumentRepository;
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
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//@Service
//public class OptionAnalysisService {
//
//    private final WebClient webClient;
//    private final OptionInstrumentRepository optionRepository;
//    private final StockDashboardRepository stockDashboardRepository;
//    private final AngelOneAuthService angelOneAuthService;
//    private final AngelOneConfig angelOneConfig;
//
//    public OptionAnalysisService(OptionInstrumentRepository optionRepository,
//                                  StockDashboardRepository stockDashboardRepository,
//                                  AngelOneAuthService angelOneAuthService,
//                                  AngelOneConfig angelOneConfig) {
//        this.optionRepository = optionRepository;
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
//    /** For every stock with a Buy/Sell verdict, finds the ATM option contract
//     *  (nearest expiry, strike closest to CMP), fetches its live premium,
//     *  and fills in the F&O columns in stock_dashboard.
//     *  Call for Buy verdicts, Put for Sell verdicts — this mirrors direction,
//     *  it is not the only valid options strategy for a given view. */
//    @Transactional
//    public String recalculateAllOptionAnalysis() {
//        List<StockDashboard> stocks = stockDashboardRepository.findAll();
//
//        AngelOneSession session = angelOneAuthService.getCurrentSession();
//        if (session == null || session.getJwtToken() == null) {
//            return "Angel One session not connected — login first.";
//        }
//
//        int updated = 0;
//        int skipped = 0;
//
//        for (StockDashboard stock : stocks) {
////            boolean isBuy = "Buy".equals(stock.getAction());
////            boolean isSell = "Sell".equals(stock.getAction());
//        	boolean isBuy = "Buy".equals(stock.getOverallVerdict());
//        	boolean isSell = "Sell".equals(stock.getOverallVerdict());
//
//            if (!isBuy && !isSell) {
//                stock.setFnoAvailable("No");
//                stockDashboardRepository.save(stock);
//                skipped++;
//                continue;
//            }
//
//            String underlyingBase = stock.getNseCode().replace("-EQ", "");
//            String optionType = isBuy ? "CE" : "PE";
//
//            List<OptionInstrument> candidates = optionRepository
//                    .findByUnderlyingAndOptionTypeOrderByExpiryAsc(underlyingBase, optionType);
//
//            if (candidates.isEmpty()) {
//                stock.setFnoAvailable("No");
//                stockDashboardRepository.save(stock);
//                skipped++;
//                continue;
//            }
//
//            String nearestExpiry = candidates.get(0).getExpiry();
//            List<OptionInstrument> sameExpiry = candidates.stream()
//                    .filter(o -> nearestExpiry.equals(o.getExpiry()))
//                    .toList();
//
//            OptionInstrument atmOption = findClosestStrike(sameExpiry, stock.getCmp());
//            if (atmOption == null) {
//                stock.setFnoAvailable("No");
//                stockDashboardRepository.save(stock);
//                skipped++;
//                continue;
//            }
//
//            BigDecimal premium = fetchOptionPremium(atmOption.getToken(), session.getJwtToken());
//            if (premium == null || premium.compareTo(BigDecimal.ZERO) <= 0) {
//                stock.setFnoAvailable("Yes");
//                stock.setOptionTradeSuggestion("Premium unavailable — check manually");
//                stockDashboardRepository.save(stock);
//                skipped++;
//                continue;
//            }
//
//            stock.setFnoAvailable("Yes");
//            stock.setOptionType(isBuy ? "Call" : "Put");
//            stock.setOptionLotSize(atmOption.getLotSize());
//            stock.setOptionAtmStrike(atmOption.getStrikePrice());
//            stock.setOptionPremiumLtp(premium);
//
//            BigDecimal target = premium.multiply(BigDecimal.valueOf(1.5)).setScale(2, RoundingMode.HALF_UP);
//            BigDecimal stopLoss = premium.multiply(BigDecimal.valueOf(0.7)).setScale(2, RoundingMode.HALF_UP);
//            stock.setSuggestedPremiumTarget(target);
//            stock.setSuggestedPremiumStopLoss(stopLoss);
//
//            int lotSize = atmOption.getLotSize() != null ? atmOption.getLotSize() : 1;
//            BigDecimal investment = premium.multiply(BigDecimal.valueOf(lotSize));
//            stock.setOptionInvestment(investment);
//
//            BigDecimal estProfit = target.subtract(premium).multiply(BigDecimal.valueOf(lotSize));
//            stock.setOptionEstProfitLoss(estProfit.setScale(2, RoundingMode.HALF_UP));
//
//            // Volatility category from ATR relative to CMP
//            if (stock.getAtr14() != null && stock.getCmp() != null && stock.getCmp().compareTo(BigDecimal.ZERO) > 0) {
//                BigDecimal atrPct = stock.getAtr14().divide(stock.getCmp(), 4, RoundingMode.HALF_UP)
//                        .multiply(BigDecimal.valueOf(100));
//                if (atrPct.doubleValue() >= 3) {
//                    stock.setVolatilityCategory("High");
//                } else if (atrPct.doubleValue() >= 1.5) {
//                    stock.setVolatilityCategory("Medium");
//                } else {
//                    stock.setVolatilityCategory("Low");
//                }
//            }
//
//            // Liquidity proxy — real open interest data needs a separate API call;
//            // for now, using today's traded volume vs 20-day average as a rough proxy.
//            if (stock.getVolumeToday() != null && stock.getAvgVolume20d() != null && stock.getAvgVolume20d() > 0) {
//                stock.setLiquidityCheck(stock.getVolumeToday() >= stock.getAvgVolume20d() ? "Good" : "Low");
//            } else {
//                stock.setLiquidityCheck("Check manually");
//            }
//
//            boolean goodLiquidity = "Good".equals(stock.getLiquidityCheck());
//            boolean reasonableConfidence = stock.getConfidenceScore() != null && stock.getConfidenceScore() >= 2;
//            stock.setOptionTradeSuggestion(goodLiquidity && reasonableConfidence ? "Consider" : "Avoid / Low conviction");
//
//            stock.setUpdatedAt(LocalDateTime.now());
//            stockDashboardRepository.save(stock);
//            updated++;
//        }
//
//        return "Option analysis updated for " + updated + " stock(s), skipped " + skipped + " (Hold verdict or no F&O contract).";
//    }
//
//    private OptionInstrument findClosestStrike(List<OptionInstrument> options, BigDecimal cmp) {
//        if (cmp == null) return null;
//
//        OptionInstrument closest = null;
//        BigDecimal smallestDiff = null;
//
//        for (OptionInstrument o : options) {
//            if (o.getStrikePrice() == null) continue;
//            BigDecimal diff = o.getStrikePrice().subtract(cmp).abs();
//            if (smallestDiff == null || diff.compareTo(smallestDiff) < 0) {
//                smallestDiff = diff;
//                closest = o;
//            }
//        }
//        return closest;
//    }
//
//    private BigDecimal fetchOptionPremium(String token, String jwtToken) {
//        Map<String, Object> body = new HashMap<>();
//        body.put("mode", "LTP");
//        body.put("exchangeTokens", Map.of("NFO", List.of(token)));
//
//        try {
//            String rawJson = webClient.post()
//                    .uri("/rest/secure/angelbroking/market/v1/quote/")
//                    .header("Authorization", "Bearer " + jwtToken)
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
//
//            JSONObject responseObj = new JSONObject(rawJson);
//            if (!responseObj.optBoolean("status", false)) return null;
//
//            JSONObject data = responseObj.optJSONObject("data");
//            if (data == null) return null;
//
//            JSONArray fetched = data.optJSONArray("fetched");
//            if (fetched == null || fetched.isEmpty()) return null;
//
//            double ltp = fetched.getJSONObject(0).optDouble("ltp", 0);
//            return ltp > 0 ? BigDecimal.valueOf(ltp) : null;
//
//        } catch (Exception e) {
//            return null;
//        }
//    }
//}





package com.stockexa.service;



import com.stockexa.config.AngelOneConfig;
import com.stockexa.entity.AngelOneSession;
import com.stockexa.entity.OptionInstrument;
import com.stockexa.entity.StockDashboard;
import com.stockexa.repository.OptionInstrumentRepository;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OptionAnalysisService {

    private final WebClient webClient;
    private final OptionInstrumentRepository optionRepository;
    private final StockDashboardRepository stockDashboardRepository;
    private final AngelOneAuthService angelOneAuthService;
    private final AngelOneConfig angelOneConfig;

    public OptionAnalysisService(OptionInstrumentRepository optionRepository,
                                  StockDashboardRepository stockDashboardRepository,
                                  AngelOneAuthService angelOneAuthService,
                                  AngelOneConfig angelOneConfig) {
        this.optionRepository = optionRepository;
        this.stockDashboardRepository = stockDashboardRepository;
        this.angelOneAuthService = angelOneAuthService;
        this.angelOneConfig = angelOneConfig;

        HttpClient httpClient = HttpClient.create().responseTimeout(Duration.ofSeconds(30));
        this.webClient = WebClient.builder()
                .baseUrl("https://apiconnect.angelone.in")
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(5 * 1024 * 1024))
                .build();
    }

    /** For every stock with a Buy/Sell verdict, finds the ATM option contract
     *  (nearest expiry, strike closest to CMP), fetches its live premium,
     *  and fills in the F&O columns in stock_dashboard.
     *  Call for Buy verdicts, Put for Sell verdicts — this mirrors direction,
     *  it is not the only valid options strategy for a given view. */
    @Transactional
    public String recalculateAllOptionAnalysis() {
        List<StockDashboard> stocks = stockDashboardRepository.findAll();

        AngelOneSession session = angelOneAuthService.getCurrentSession();
        if (session == null || session.getJwtToken() == null) {
            return "Angel One session not connected — login first.";
        }

        int updated = 0;
        int skipped = 0;

        for (StockDashboard stock : stocks) {
//            boolean isBuy = "Buy".equals(stock.getAction());
//            boolean isSell = "Sell".equals(stock.getAction());
        	boolean isBuy = "Buy".equals(stock.getOverallVerdict());
        	boolean isSell = "Sell".equals(stock.getOverallVerdict());

            if (!isBuy && !isSell) {
                stock.setFnoAvailable("No");
                clearOptionFields(stock);
                stockDashboardRepository.save(stock);
                skipped++;
                continue;
            }

            String underlyingBase = stock.getNseCode().replace("-EQ", "");
            String optionType = isBuy ? "CE" : "PE";

            List<OptionInstrument> candidates = optionRepository
                    .findByUnderlyingAndOptionTypeOrderByExpiryAsc(underlyingBase, optionType);

            if (candidates.isEmpty()) {
                stock.setFnoAvailable("No");
                clearOptionFields(stock);
                stockDashboardRepository.save(stock);
                skipped++;
                continue;
            }

            String nearestExpiry = candidates.get(0).getExpiry();
            List<OptionInstrument> sameExpiry = candidates.stream()
                    .filter(o -> nearestExpiry.equals(o.getExpiry()))
                    .toList();

            OptionInstrument atmOption = findClosestStrike(sameExpiry, stock.getCmp());
            if (atmOption == null) {
                stock.setFnoAvailable("No");
                clearOptionFields(stock);
                stockDashboardRepository.save(stock);
                skipped++;
                continue;
            }

            BigDecimal premium = fetchOptionPremium(atmOption.getToken(), session.getJwtToken());
            if (premium == null || premium.compareTo(BigDecimal.ZERO) <= 0) {
                stock.setFnoAvailable("Yes");
                stock.setOptionTradeSuggestion("Premium unavailable — check manually");
                stockDashboardRepository.save(stock);
                skipped++;
                continue;
            }

            stock.setFnoAvailable("Yes");
            stock.setOptionType(isBuy ? "Call" : "Put");
            stock.setOptionLotSize(atmOption.getLotSize());
            stock.setOptionAtmStrike(atmOption.getStrikePrice());
            stock.setOptionPremiumLtp(premium);

            BigDecimal target = premium.multiply(BigDecimal.valueOf(1.5)).setScale(2, RoundingMode.HALF_UP);
            BigDecimal stopLoss = premium.multiply(BigDecimal.valueOf(0.7)).setScale(2, RoundingMode.HALF_UP);
            stock.setSuggestedPremiumTarget(target);
            stock.setSuggestedPremiumStopLoss(stopLoss);

            int lotSize = atmOption.getLotSize() != null ? atmOption.getLotSize() : 1;
            BigDecimal investment = premium.multiply(BigDecimal.valueOf(lotSize));
            stock.setOptionInvestment(investment);

            BigDecimal estProfit = target.subtract(premium).multiply(BigDecimal.valueOf(lotSize));
            stock.setOptionEstProfitLoss(estProfit.setScale(2, RoundingMode.HALF_UP));

            // Volatility category from ATR relative to CMP
            if (stock.getAtr14() != null && stock.getCmp() != null && stock.getCmp().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal atrPct = stock.getAtr14().divide(stock.getCmp(), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                if (atrPct.doubleValue() >= 3) {
                    stock.setVolatilityCategory("High");
                } else if (atrPct.doubleValue() >= 1.5) {
                    stock.setVolatilityCategory("Medium");
                } else {
                    stock.setVolatilityCategory("Low");
                }
            }

            // Liquidity proxy — real open interest data needs a separate API call;
            // for now, using today's traded volume vs 20-day average as a rough proxy.
            if (stock.getVolumeToday() != null && stock.getAvgVolume20d() != null && stock.getAvgVolume20d() > 0) {
                stock.setLiquidityCheck(stock.getVolumeToday() >= stock.getAvgVolume20d() ? "Good" : "Low");
            } else {
                stock.setLiquidityCheck("Check manually");
            }

            boolean goodLiquidity = "Good".equals(stock.getLiquidityCheck());
            boolean reasonableConfidence = stock.getConfidenceScore() != null && stock.getConfidenceScore() >= 2;
            stock.setOptionTradeSuggestion(goodLiquidity && reasonableConfidence ? "Consider" : "Avoid / Low conviction");

            stock.setUpdatedAt(LocalDateTime.now());
            stockDashboardRepository.save(stock);
            updated++;
        }

        return "Option analysis updated for " + updated + " stock(s), skipped " + skipped + " (Hold verdict or no F&O contract).";
    }

    /**
     * FIX: Clears out stale option-contract fields whenever a stock is marked
     * fnoAvailable="No" (Hold verdict, no F&O contract for the symbol, or no
     * matching strike found). Previously these branches only flipped the
     * fnoAvailable flag and left optionType/optionAtmStrike/optionPremiumLtp/
     * suggestedPremiumTarget/suggestedPremiumStopLoss/optionInvestment/
     * optionEstProfitLoss holding whatever values were last written on an
     * earlier cycle when the stock *was* F&O-eligible (e.g. PAYTM showing
     * F&O: No but still displaying a stale Call/1600/42.1 from a prior Buy
     * verdict). optionTradeSuggestion is intentionally left untouched here —
     * the Hold-verdict branch never set a special message before, and the
     * no-candidates / no-strike branches are genuine "not F&O eligible"
     * cases, not a suggestion to clear.
     */
    private void clearOptionFields(StockDashboard stock) {
        stock.setOptionType(null);
        stock.setOptionLotSize(null);
        stock.setOptionAtmStrike(null);
        stock.setOptionPremiumLtp(null);
        stock.setSuggestedPremiumTarget(null);
        stock.setSuggestedPremiumStopLoss(null);
        stock.setOptionInvestment(null);
        stock.setOptionEstProfitLoss(null);
    }

    private OptionInstrument findClosestStrike(List<OptionInstrument> options, BigDecimal cmp) {
        if (cmp == null) return null;

        OptionInstrument closest = null;
        BigDecimal smallestDiff = null;

        for (OptionInstrument o : options) {
            if (o.getStrikePrice() == null) continue;
            BigDecimal diff = o.getStrikePrice().subtract(cmp).abs();
            if (smallestDiff == null || diff.compareTo(smallestDiff) < 0) {
                smallestDiff = diff;
                closest = o;
            }
        }
        return closest;
    }

    private BigDecimal fetchOptionPremium(String token, String jwtToken) {
        Map<String, Object> body = new HashMap<>();
        body.put("mode", "LTP");
        body.put("exchangeTokens", Map.of("NFO", List.of(token)));

        try {
            String rawJson = webClient.post()
                    .uri("/rest/secure/angelbroking/market/v1/quote/")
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
            if (!responseObj.optBoolean("status", false)) return null;

            JSONObject data = responseObj.optJSONObject("data");
            if (data == null) return null;

            JSONArray fetched = data.optJSONArray("fetched");
            if (fetched == null || fetched.isEmpty()) return null;

            double ltp = fetched.getJSONObject(0).optDouble("ltp", 0);
            return ltp > 0 ? BigDecimal.valueOf(ltp) : null;

        } catch (Exception e) {
            return null;
        }
    }
}