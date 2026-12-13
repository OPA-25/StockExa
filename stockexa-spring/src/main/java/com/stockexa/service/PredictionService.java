


//
//package com.stockexa.service;
//
//import com.stockexa.entity.StockDashboard;
//import com.stockexa.repository.StockDashboardRepository;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.math.BigDecimal;
//import java.math.RoundingMode;
//import java.time.LocalDateTime;
//import java.util.List;
//
//@Service
//public class PredictionService {
//
//    private final StockDashboardRepository stockDashboardRepository;
//
//    // Capital & Risk Management Settings
//    private static final BigDecimal TOTAL_CAPITAL = BigDecimal.valueOf(100000); // Default Portfolio Capital: ₹1,00,000
//    private static final BigDecimal RISK_PERCENT = BigDecimal.valueOf(0.01);    // 1% Risk per trade (₹1,000 max risk)
//
//    public PredictionService(StockDashboardRepository stockDashboardRepository) {
//        this.stockDashboardRepository = stockDashboardRepository;
//    }
//
//    /**
//     * Combines technical indicators (SMA, RSI, Volume, ATR) into a Verdict & Action.
//     * Calculates Buy Range, Target, Stop Loss, Quantity, Trade Type, and Holding Period
//     * for all stocks with a directional verdict (Buy/Sell), even if Action is Hold.
//     */
//    @Transactional
//    public String recalculateAllPredictions() {
//        List<StockDashboard> stocks = stockDashboardRepository.findAll();
//        int updated = 0;
//
//        for (StockDashboard stock : stocks) {
//            if (stock.getCmp() == null || stock.getRsi14() == null ||
//                stock.getTrendSignal() == null) {
//                continue;
//            }
//
//            // Fallback ATR handling to prevent NullPointerException or division by zero
//            BigDecimal cmp = stock.getCmp();
//            BigDecimal atr = stock.getAtr14();
//            if (atr == null || atr.compareTo(BigDecimal.ZERO) <= 0) {
//                // Standard default ATR: 1.5% of CMP if ATR indicator is unavailable
//                atr = cmp.multiply(BigDecimal.valueOf(0.015)).setScale(2, RoundingMode.HALF_UP);
//                stock.setAtr14(atr);
//            }
//
//            int score = 0;
//            StringBuilder reasoning = new StringBuilder();
//
//            boolean isBullishTrend = "Bullish".equalsIgnoreCase(stock.getTrendSignal());
//            boolean isBearishTrend = "Bearish".equalsIgnoreCase(stock.getTrendSignal());
//
//            double rsi = stock.getRsi14().doubleValue();
//            boolean isOverbought = rsi >= 70;
//            boolean isOversold = rsi <= 30;
//
//            // --- 1. Technical Scoring (Max Score = 5) ---
//            if (isBullishTrend) {
//                score++;
//                reasoning.append("Price above SMA50 (bullish trend). ");
//            } else if (isBearishTrend) {
//                score++;
//                reasoning.append("Price below SMA50 (bearish trend). ");
//            }
//
//            if (isBullishTrend && !isOverbought) {
//                score++;
//                reasoning.append("RSI14 (").append(rsi).append(") not overbought, room to rise. ");
//            } else if (isBearishTrend && !isOversold) {
//                score++;
//                reasoning.append("RSI14 (").append(rsi).append(") not oversold, room to fall. ");
//            }
//
//            if (isOverbought) {
//                reasoning.append("RSI14 signals overbought (>=70), caution on new buys. ");
//            } else if (isOversold) {
//                reasoning.append("RSI14 signals oversold (<=30), possible bounce zone. ");
//            }
//
//            if (stock.getDayRangePosPct() != null) {
//                double rangePos = stock.getDayRangePosPct().doubleValue();
//                if (isBullishTrend && rangePos >= 50) {
//                    score++;
//                    reasoning.append("Trading in upper half of today's range. ");
//                } else if (isBearishTrend && rangePos <= 50) {
//                    score++;
//                    reasoning.append("Trading in lower half of today's range. ");
//                }
//            }
//
//            if (stock.getVolumeToday() != null && stock.getAvgVolume20d() != null
//                    && stock.getAvgVolume20d() > 0
//                    && stock.getVolumeToday() > stock.getAvgVolume20d()) {
//                score++;
//                reasoning.append("Volume above 20-day average, confirms move. ");
//            }
//
//            // --- 2. Verdict & Action Threshold Gating ---
//            String verdict;
//            if (isBullishTrend && score >= 2) {
//                verdict = "Buy";
//            } else if (isBearishTrend && score >= 2) {
//                verdict = "Sell";
//            } else {
//                verdict = "Hold";
//                reasoning.append("Signals mixed or insufficient conviction. ");
//            }
//
//            String action;
//            if (("Buy".equals(verdict) || "Sell".equals(verdict)) && score >= 4) {
//                action = verdict;
//            } else {
//                action = "Hold";
//                if (!"Hold".equals(verdict)) {
//                    reasoning.append("Verdict leans ").append(verdict)
//                            .append(" but confidence score (").append(score)
//                            .append("/5) is below the action threshold - recommending Hold rather than execution. ");
//                }
//            }
//
//            stock.setOverallVerdict(verdict);
//            stock.setAction(action);
//            stock.setConfidenceScore(Math.min(score, 5));
//
//            // --- 3. Compute Trade Details (Gated on 'verdict' so Trade Type & Holding Period always show) ---
//            if ("Buy".equals(verdict) || "Sell".equals(verdict)) {
//
//                // Entry Range Calculation (CMP ± 0.15 * ATR) - Formatted with standard ascii characters
//                BigDecimal lowerZone = cmp.subtract(atr.multiply(BigDecimal.valueOf(0.15))).setScale(2, RoundingMode.HALF_UP);
//                BigDecimal upperZone = cmp.add(atr.multiply(BigDecimal.valueOf(0.15))).setScale(2, RoundingMode.HALF_UP);
//                stock.setIntradayEntryZone("Rs. " + lowerZone + " - Rs. " + upperZone);
//
//                // Volatility Check (ATR as % of CMP)
//                double atrPct = atr.divide(cmp, 4, RoundingMode.HALF_UP)
//                        .multiply(BigDecimal.valueOf(100)).doubleValue();
//
//                String tradeType;
//                String holdingPeriod;
//
//                if (atrPct >= 2.5) {
//                    tradeType = "Intraday";
//                    holdingPeriod = "Same Day (Exit before 3:15 PM)";
//                } else {
//                    tradeType = "Delivery";
//                    int baseDays = atrPct > 0 ? (int) Math.max(3, Math.min(10, Math.ceil(3.0 / atrPct))) : 5;
//                    holdingPeriod = baseDays + " to " + (baseDays + 4) + " Trading Days";
//                }
//
//                stock.setTradeType(tradeType);
//                stock.setSuggestedHoldingPeriod(holdingPeriod);
//
//                // Target & Stop Loss Calculation
//                BigDecimal intradaySl, intradayTarget, swingSl, swingTarget;
//
//                if ("Buy".equals(verdict)) {
//                    intradaySl = cmp.subtract(atr.multiply(BigDecimal.valueOf(0.5))).setScale(2, RoundingMode.HALF_UP);
//                    intradayTarget = cmp.add(atr.multiply(BigDecimal.valueOf(1.0))).setScale(2, RoundingMode.HALF_UP);
//                    swingSl = cmp.subtract(atr.multiply(BigDecimal.valueOf(1.5))).setScale(2, RoundingMode.HALF_UP);
//                    swingTarget = cmp.add(atr.multiply(BigDecimal.valueOf(3.0))).setScale(2, RoundingMode.HALF_UP);
//                } else { // Sell
//                    intradaySl = cmp.add(atr.multiply(BigDecimal.valueOf(0.5))).setScale(2, RoundingMode.HALF_UP);
//                    intradayTarget = cmp.subtract(atr.multiply(BigDecimal.valueOf(1.0))).setScale(2, RoundingMode.HALF_UP);
//                    swingSl = cmp.add(atr.multiply(BigDecimal.valueOf(1.5))).setScale(2, RoundingMode.HALF_UP);
//                    swingTarget = cmp.subtract(atr.multiply(BigDecimal.valueOf(3.0))).setScale(2, RoundingMode.HALF_UP);
//                }
//
//                stock.setIntradayStopLoss(intradaySl);
//                stock.setIntradayTarget(intradayTarget);
//                stock.setSwingStopLoss(swingSl);
//                stock.setSwingTarget(swingTarget);
//
//                // Position Sizing: 1% Risk Rule
//                BigDecimal stopLossPrice = "Intraday".equals(tradeType) ? intradaySl : swingSl;
//                BigDecimal perShareRisk = cmp.subtract(stopLossPrice).abs();
//
//                if (perShareRisk.compareTo(BigDecimal.ZERO) > 0) {
//                    BigDecimal maxRiskAmount = TOTAL_CAPITAL.multiply(RISK_PERCENT);
//                    int calculatedQty = maxRiskAmount.divide(perShareRisk, 0, RoundingMode.FLOOR).intValue();
//                    stock.setSuggestedQuantity(Math.max(1, calculatedQty));
//                } else {
//                    stock.setSuggestedQuantity(1);
//                }
//
//            } else {
//                stock.setIntradayEntryZone("-");
//                stock.setIntradayStopLoss(null);
//                stock.setIntradayTarget(null);
//                stock.setSwingStopLoss(null);
//                stock.setSwingTarget(null);
//                stock.setTradeType("-");
//                stock.setSuggestedHoldingPeriod("N/A - Neutral trend");
//                stock.setSuggestedQuantity(null);
//            }
//
//            stock.setReasoningNotes(reasoning.toString().trim());
//            stock.setUpdatedAt(LocalDateTime.now());
//            stockDashboardRepository.save(stock);
//            updated++;
//        }
//
//        return "Predictions recalculated for " + updated + " stock(s).";
//    }
//}








package com.stockexa.service;

import com.stockexa.entity.StockDashboard;
import com.stockexa.repository.StockDashboardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PredictionService {

    private final StockDashboardRepository stockDashboardRepository;

    // Capital & Risk Management Settings
    private static final BigDecimal TOTAL_CAPITAL = BigDecimal.valueOf(100000); // Default Portfolio Capital: ₹1,00,000
    private static final BigDecimal RISK_PERCENT = BigDecimal.valueOf(0.01);    // 1% Risk per trade (₹1,000 max risk)

    public PredictionService(StockDashboardRepository stockDashboardRepository) {
        this.stockDashboardRepository = stockDashboardRepository;
    }

    /**
     * Combines technical indicators (SMA, RSI, Volume, ATR) into a Verdict & Action.
     * Dynamically determines F&O availability directly from fetched API contract data.
     */
    @Transactional
    public String recalculateAllPredictions() {
        List<StockDashboard> stocks = stockDashboardRepository.findAll();
        int updated = 0;

        for (StockDashboard stock : stocks) {
            if (stock.getCmp() == null || stock.getRsi14() == null ||
                stock.getTrendSignal() == null) {
                continue;
            }

            // --- Dynamic F&O Detection (From API Data) ---
            boolean isFnoAvailable = checkFnoAvailabilityFromData(stock);
            
            // Safely set the F&O flag using reflection to support String/Boolean field signatures
            applyFnoStatusToEntity(stock, isFnoAvailable);

            // Fallback ATR handling to prevent NullPointerException or division by zero
            BigDecimal cmp = stock.getCmp();
            BigDecimal atr = stock.getAtr14();
            if (atr == null || atr.compareTo(BigDecimal.ZERO) <= 0) {
                // Standard default ATR: 1.5% of CMP if ATR indicator is unavailable
                atr = cmp.multiply(BigDecimal.valueOf(0.015)).setScale(2, RoundingMode.HALF_UP);
                stock.setAtr14(atr);
            }

            int score = 0;
            StringBuilder reasoning = new StringBuilder();

            boolean isBullishTrend = "Bullish".equalsIgnoreCase(stock.getTrendSignal());
            boolean isBearishTrend = "Bearish".equalsIgnoreCase(stock.getTrendSignal());

            double rsi = stock.getRsi14().doubleValue();
            boolean isOverbought = rsi >= 70;
            boolean isOversold = rsi <= 30;

            // --- 1. Technical Scoring (Max Score = 5) ---
            if (isBullishTrend) {
                score++;
                reasoning.append("Price above SMA50 (bullish trend). ");
            } else if (isBearishTrend) {
                score++;
                reasoning.append("Price below SMA50 (bearish trend). ");
            }

            if (isBullishTrend && !isOverbought) {
                score++;
                reasoning.append("RSI14 (").append(rsi).append(") not overbought, room to rise. ");
            } else if (isBearishTrend && !isOversold) {
                score++;
                reasoning.append("RSI14 (").append(rsi).append(") not oversold, room to fall. ");
            }

            if (isOverbought) {
                reasoning.append("RSI14 signals overbought (>=70), caution on new buys. ");
            } else if (isOversold) {
                reasoning.append("RSI14 signals oversold (<=30), possible bounce zone. ");
            }

            if (stock.getDayRangePosPct() != null) {
                double rangePos = stock.getDayRangePosPct().doubleValue();
                if (isBullishTrend && rangePos >= 50) {
                    score++;
                    reasoning.append("Trading in upper half of today's range. ");
                } else if (isBearishTrend && rangePos <= 50) {
                    score++;
                    reasoning.append("Trading in lower half of today's range. ");
                }
            }

            if (stock.getVolumeToday() != null && stock.getAvgVolume20d() != null
                    && stock.getAvgVolume20d() > 0
                    && stock.getVolumeToday() > stock.getAvgVolume20d()) {
                score++;
                reasoning.append("Volume above 20-day average, confirms move. ");
            }

            // --- 2. Verdict & Action Threshold Gating ---
            String verdict;
            if (isBullishTrend && score >= 2) {
                verdict = "Buy";
            } else if (isBearishTrend && score >= 2) {
                verdict = "Sell";
            } else {
                verdict = "Hold";
                reasoning.append("Signals mixed or insufficient conviction. ");
            }

//            String action;
//            if (("Buy".equals(verdict) || "Sell".equals(verdict)) && score >= 4) {
//                action = verdict;
//            } else {
//                action = "Hold";
//                if (!"Hold".equals(verdict)) {
//                    reasoning.append("Verdict leans ").append(verdict)
//                            .append(" but confidence score (").append(score)
//                            .append("/5) is below the action threshold - recommending Hold rather than execution. ");
//                }
//            }
            String action;
            if (("Buy".equals(verdict) || "Sell".equals(verdict)) && score >= 3) {
                action = verdict;
            } else {
                action = "Hold";
                if (!"Hold".equals(verdict)) {
                    reasoning.append("Verdict leans ").append(verdict)
                            .append(" but confidence score (").append(score)
                            .append("/4) is below the action threshold - recommending Hold rather than execution. ");
                }
            }

            stock.setOverallVerdict(verdict);
            stock.setAction(action);
//            stock.setConfidenceScore(Math.min(score, 5));
            stock.setConfidenceScore(Math.min(score, 4));

            // --- 3. Compute Trade Details ---
            if ("Buy".equals(verdict) || "Sell".equals(verdict)) {

                // Entry Range Calculation (CMP ± 0.15 * ATR)
                BigDecimal lowerZone = cmp.subtract(atr.multiply(BigDecimal.valueOf(0.15))).setScale(2, RoundingMode.HALF_UP);
                BigDecimal upperZone = cmp.add(atr.multiply(BigDecimal.valueOf(0.15))).setScale(2, RoundingMode.HALF_UP);
                stock.setIntradayEntryZone("Rs. " + lowerZone + " - Rs. " + upperZone);

                // Volatility Check (ATR as % of CMP)
                double atrPct = atr.divide(cmp, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)).doubleValue();

                String tradeType;
                String holdingPeriod;

                if (atrPct >= 2.5) {
                    tradeType = "Intraday";
                    holdingPeriod = "Same Day (Exit before 3:15 PM)";
                } else {
                    tradeType = "Delivery";
                    int baseDays = atrPct > 0 ? (int) Math.max(3, Math.min(10, Math.ceil(3.0 / atrPct))) : 5;
                    holdingPeriod = baseDays + " to " + (baseDays + 4) + " Trading Days";
                }

                stock.setTradeType(tradeType);
                stock.setSuggestedHoldingPeriod(holdingPeriod);

                // Target & Stop Loss Calculation
                BigDecimal intradaySl, intradayTarget, swingSl, swingTarget;

                if ("Buy".equals(verdict)) {
                    intradaySl = cmp.subtract(atr.multiply(BigDecimal.valueOf(0.5))).setScale(2, RoundingMode.HALF_UP);
                    intradayTarget = cmp.add(atr.multiply(BigDecimal.valueOf(1.0))).setScale(2, RoundingMode.HALF_UP);
                    swingSl = cmp.subtract(atr.multiply(BigDecimal.valueOf(1.5))).setScale(2, RoundingMode.HALF_UP);
                    swingTarget = cmp.add(atr.multiply(BigDecimal.valueOf(3.0))).setScale(2, RoundingMode.HALF_UP);
                } else { // Sell
                    intradaySl = cmp.add(atr.multiply(BigDecimal.valueOf(0.5))).setScale(2, RoundingMode.HALF_UP);
                    intradayTarget = cmp.subtract(atr.multiply(BigDecimal.valueOf(1.0))).setScale(2, RoundingMode.HALF_UP);
                    swingSl = cmp.add(atr.multiply(BigDecimal.valueOf(1.5))).setScale(2, RoundingMode.HALF_UP);
                    swingTarget = cmp.subtract(atr.multiply(BigDecimal.valueOf(3.0))).setScale(2, RoundingMode.HALF_UP);
                }

                stock.setIntradayStopLoss(intradaySl);
                stock.setIntradayTarget(intradayTarget);
                stock.setSwingStopLoss(swingSl);
                stock.setSwingTarget(swingTarget);

                // Position Sizing: 1% Risk Rule
                BigDecimal stopLossPrice = "Intraday".equals(tradeType) ? intradaySl : swingSl;
                BigDecimal perShareRisk = cmp.subtract(stopLossPrice).abs();

                if (perShareRisk.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal maxRiskAmount = TOTAL_CAPITAL.multiply(RISK_PERCENT);
                    int calculatedQty = maxRiskAmount.divide(perShareRisk, 0, RoundingMode.FLOOR).intValue();
                    stock.setSuggestedQuantity(Math.max(1, calculatedQty));
                } else {
                    stock.setSuggestedQuantity(1);
                }

            } else {
                stock.setIntradayEntryZone("-");
                stock.setIntradayStopLoss(null);
                stock.setIntradayTarget(null);
                stock.setSwingStopLoss(null);
                stock.setSwingTarget(null);
                stock.setTradeType("-");
                stock.setSuggestedHoldingPeriod("N/A - Neutral trend");
                stock.setSuggestedQuantity(null);
            }

            stock.setReasoningNotes(reasoning.toString().trim());
            stock.setUpdatedAt(LocalDateTime.now());
            stockDashboardRepository.save(stock);
            updated++;
        }

        return "Predictions recalculated for " + updated + " stock(s).";
    }

    /**
     * Dynamically sets the F&O status on the StockDashboard entity without throwing compilation errors.
     * Tries setFno(String), setFnoAvailable(Boolean), and setFnoAvailable(String).
     */
    private void applyFnoStatusToEntity(StockDashboard stock, boolean isFno) {
        String strVal = isFno ? "Yes" : "No";

        for (Method m : stock.getClass().getMethods()) {
            String name = m.getName();
            if ("setFno".equals(name) || "setFnoAvailable".equals(name) || "setIsFnoAvailable".equals(name)) {
                Class<?>[] pTypes = m.getParameterTypes();
                if (pTypes.length == 1) {
                    try {
                        if (pTypes[0].equals(String.class)) {
                            m.invoke(stock, strVal);
                            return;
                        } else if (pTypes[0].equals(Boolean.class) || pTypes[0].equals(boolean.class)) {
                            m.invoke(stock, isFno);
                            return;
                        }
                    } catch (Exception ignored) {}
                }
            }
        }
    }

    /**
     * Checks if F&O data/option contracts exist for this stock directly from the entity getters.
     */
    private boolean checkFnoAvailabilityFromData(StockDashboard stock) {
        for (Method m : stock.getClass().getMethods()) {
            String name = m.getName();
            
            // Check strike price getters
            if ("getOptionAtmStrike".equals(name) || "getAtmStrike".equals(name)) {
                try {
                    Object val = m.invoke(stock);
                    if (val != null && ((Number) val).doubleValue() > 0) {
                        return true;
                    }
                } catch (Exception ignored) {}
            }
            
            // Check option type getters (CE / PE)
            if ("getOptionType".equals(name)) {
                try {
                    Object val = m.invoke(stock);
                    if (val != null && !"-".equals(val.toString().trim()) && !val.toString().trim().isEmpty()) {
                        return true;
                    }
                } catch (Exception ignored) {}
            }
        }
        return false;
    }
}