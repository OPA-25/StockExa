//package com.stockexa.dto;
//
//
//import java.util.List;
//
//public class IntradayPredictionDto {
//    private String tradingSymbol;
//    private Double currentPrice;
//    private Double probabilityUp;
//    private Double predictedReturnPct;
//    private Double predictedPrice;
//    private Double rangeLow;
//    private Double rangeHigh;
//    private Double simulatedPnl;
//    private List<PnlTradeRecord> last5PnlTrades;
//
//    // Getters and Setters
//    public String getTradingSymbol() { return tradingSymbol; }
//    public void setTradingSymbol(String tradingSymbol) { this.tradingSymbol = tradingSymbol; }
//
//    public Double getCurrentPrice() { return currentPrice; }
//    public void setCurrentPrice(Double currentPrice) { this.currentPrice = currentPrice; }
//
//    public Double getProbabilityUp() { return probabilityUp; }
//    public void setProbabilityUp(Double probabilityUp) { this.probabilityUp = probabilityUp; }
//
//    public Double getPredictedReturnPct() { return predictedReturnPct; }
//    public void setPredictedReturnPct(Double predictedReturnPct) { this.predictedReturnPct = predictedReturnPct; }
//
//    public Double getPredictedPrice() { return predictedPrice; }
//    public void setPredictedPrice(Double predictedPrice) { this.predictedPrice = predictedPrice; }
//
//    public Double getRangeLow() { return rangeLow; }
//    public void setRangeLow(Double rangeLow) { this.rangeLow = rangeLow; }
//
//    public Double getRangeHigh() { return rangeHigh; }
//    public void setRangeHigh(Double rangeHigh) { this.rangeHigh = rangeHigh; }
//
//    public Double getSimulatedPnl() { return simulatedPnl; }
//    public void setSimulatedPnl(Double simulatedPnl) { this.simulatedPnl = simulatedPnl; }
//
//    public List<PnlTradeRecord> getLast5PnlTrades() { return last5PnlTrades; }
//    public void setLast5PnlTrades(List<PnlTradeRecord> last5PnlTrades) { this.last5PnlTrades = last5PnlTrades; }
//
//    // Inner class representing individual trade history entries
//    public static class PnlTradeRecord {
//        private String timestamp;
//        private Double buyPrice;
//        private Double exitPrice;
//        private Double pnlPerShare;
//
//        public String getTimestamp() { return timestamp; }
//        public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
//
//        public Double getBuyPrice() { return buyPrice; }
//        public void setBuyPrice(Double buyPrice) { this.buyPrice = buyPrice; }
//
//        public Double getExitPrice() { return exitPrice; }
//        public void setExitPrice(Double exitPrice) { this.exitPrice = exitPrice; }
//
//        public Double getPnlPerShare() { return pnlPerShare; }
//        public void setPnlPerShare(Double pnlPerShare) { this.pnlPerShare = pnlPerShare; }
//    }
//}























// ================= new ml logics================


package com.stockexa.dto;

import java.util.List;

public class IntradayPredictionDto {
    private String tradingSymbol;
    private Double currentPrice;
    private Double probabilityUp;
    private Double probabilityDown;
    private Double confidence;
    private Double predictedReturnPct;
    private Double predictedPrice;
    private Double rangeLow;
    private Double rangeHigh;
    private Double expectedError;
    private String riskLevel;
    private String trend;
    private Double momentum;
    private Double volatility;
    private Double modelAgreement;
    private String predictionQuality;
    private String signal;
    private Double signalStrength;
    private Double buyStrength;
    private Double sellStrength;
    private Double simulatedPnl;
    private List<PnlTradeRecord> last5PnlTrades;

    // Getters and Setters
    public String getTradingSymbol() { return tradingSymbol; }
    public void setTradingSymbol(String tradingSymbol) { this.tradingSymbol = tradingSymbol; }

    public Double getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(Double currentPrice) { this.currentPrice = currentPrice; }

    public Double getProbabilityUp() { return probabilityUp; }
    public void setProbabilityUp(Double probabilityUp) { this.probabilityUp = probabilityUp; }

    public Double getProbabilityDown() { return probabilityDown; }
    public void setProbabilityDown(Double probabilityDown) { this.probabilityDown = probabilityDown; }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    public Double getPredictedReturnPct() { return predictedReturnPct; }
    public void setPredictedReturnPct(Double predictedReturnPct) { this.predictedReturnPct = predictedReturnPct; }

    public Double getPredictedPrice() { return predictedPrice; }
    public void setPredictedPrice(Double predictedPrice) { this.predictedPrice = predictedPrice; }

    public Double getRangeLow() { return rangeLow; }
    public void setRangeLow(Double rangeLow) { this.rangeLow = rangeLow; }

    public Double getRangeHigh() { return rangeHigh; }
    public void setRangeHigh(Double rangeHigh) { this.rangeHigh = rangeHigh; }

    public Double getExpectedError() { return expectedError; }
    public void setExpectedError(Double expectedError) { this.expectedError = expectedError; }

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

    public String getTrend() { return trend; }
    public void setTrend(String trend) { this.trend = trend; }

    public Double getMomentum() { return momentum; }
    public void setMomentum(Double momentum) { this.momentum = momentum; }

    public Double getVolatility() { return volatility; }
    public void setVolatility(Double volatility) { this.volatility = volatility; }

    public Double getModelAgreement() { return modelAgreement; }
    public void setModelAgreement(Double modelAgreement) { this.modelAgreement = modelAgreement; }

    public String getPredictionQuality() { return predictionQuality; }
    public void setPredictionQuality(String predictionQuality) { this.predictionQuality = predictionQuality; }

    public String getSignal() { return signal; }
    public void setSignal(String signal) { this.signal = signal; }

    public Double getSignalStrength() { return signalStrength; }
    public void setSignalStrength(Double signalStrength) { this.signalStrength = signalStrength; }

    public Double getBuyStrength() { return buyStrength; }
    public void setBuyStrength(Double buyStrength) { this.buyStrength = buyStrength; }

    public Double getSellStrength() { return sellStrength; }
    public void setSellStrength(Double sellStrength) { this.sellStrength = sellStrength; }

    public Double getSimulatedPnl() { return simulatedPnl; }
    public void setSimulatedPnl(Double simulatedPnl) { this.simulatedPnl = simulatedPnl; }

    public List<PnlTradeRecord> getLast5PnlTrades() { return last5PnlTrades; }
    public void setLast5PnlTrades(List<PnlTradeRecord> last5PnlTrades) { this.last5PnlTrades = last5PnlTrades; }

    public static class PnlTradeRecord {
        private String timestamp;
        private Double buyPrice;
        private Double exitPrice;
        private Double pnlPerShare;

        public String getTimestamp() { return timestamp; }
        public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

        public Double getBuyPrice() { return buyPrice; }
        public void setBuyPrice(Double buyPrice) { this.buyPrice = buyPrice; }

        public Double getExitPrice() { return exitPrice; }
        public void setExitPrice(Double exitPrice) { this.exitPrice = exitPrice; }

        public Double getPnlPerShare() { return pnlPerShare; }
        public void setPnlPerShare(Double pnlPerShare) { this.pnlPerShare = pnlPerShare; }
    }
}