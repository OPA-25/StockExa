//
//
//
//
//
//package com.stockexa.entity;
//
//import jakarta.persistence.*;
//import lombok.Data;
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//
//@Entity
//@Table(name = "stock_dashboard")
//@Data
//public class StockDashboard {
//
//    @Id
//    @Column(name = "nse_code")
//    private String nseCode;
//
//    @Column(name = "company_name")
//    private String companyName;
//
//    private BigDecimal cmp;
//
//    @Column(name = "day_change_pct")
//    private BigDecimal dayChangePct;
//
//    @Column(name = "day_high")
//    private BigDecimal dayHigh;
//
//    @Column(name = "day_low")
//    private BigDecimal dayLow;
//
//    @Column(name = "day_range_pos_pct")
//    private BigDecimal dayRangePosPct;
//
//    @Column(name = "week52_high")
//    private BigDecimal week52High;
//
//    @Column(name = "week52_low")
//    private BigDecimal week52Low;
//
//    @Column(name = "pct_from_52w_high")
//    private BigDecimal pctFrom52wHigh;
//
//    private BigDecimal sma20;
//    private BigDecimal sma50;
//
//    @Column(name = "trend_signal")
//    private String trendSignal;
//
//    private BigDecimal rsi14;
//
//    @Column(name = "rsi_signal")
//    private String rsiSignal;
//
//    @Column(name = "volume_today")
//    private Long volumeToday;
//
//    @Column(name = "avg_volume_20d")
//    private Long avgVolume20d;
//
//    @Column(name = "volume_signal")
//    private String volumeSignal;
//
//    private BigDecimal atr14;
//
//    @Column(name = "overall_verdict")
//    private String overallVerdict;
//
//    @Column(name = "intraday_entry_zone")
//    private String intradayEntryZone;
//
//    @Column(name = "intraday_stop_loss")
//    private BigDecimal intradayStopLoss;
//
//    @Column(name = "intraday_target")
//    private BigDecimal intradayTarget;
//
//    @Column(name = "swing_stop_loss")
//    private BigDecimal swingStopLoss;
//
//    @Column(name = "swing_target")
//    private BigDecimal swingTarget;
//
//    @Column(name = "reasoning_notes", columnDefinition = "TEXT")
//    private String reasoningNotes;
//
//    private String action;
//
//    @Column(name = "trade_type")
//    private String tradeType;
//
//    @Column(name = "suggested_holding_period")
//    private String suggestedHoldingPeriod;
//
//    @Column(name = "min_investment_intraday")
//    private BigDecimal minInvestmentIntraday;
//
//    @Column(name = "min_investment_delivery")
//    private BigDecimal minInvestmentDelivery;
//
//    @Column(name = "intraday_risk_reward")
//    private String intradayRiskReward;
//
//    @Column(name = "delivery_risk_reward")
//    private String deliveryRiskReward;
//
//    @Column(name = "action_memory")
//    private String actionMemory;
//
//    @Column(name = "action_last_changed_at")
//    private LocalDateTime actionLastChangedAt;
//
//    @Column(name = "right_time_intraday")
//    private String rightTimeIntraday;
//
//    @Column(name = "reason_buy_sell", length = 1000)
//    private String reasonBuySell;
//
//    @Column(name = "fno_available")
//    private String fnoAvailable;
//
//    @Column(name = "option_type")
//    private String optionType;
//
//    @Column(name = "option_lot_size")
//    private Integer optionLotSize;
//
//    @Column(name = "option_atm_strike")
//    private BigDecimal optionAtmStrike;
//
//    @Column(name = "option_premium_ltp")
//    private BigDecimal optionPremiumLtp;
//
//    @Column(name = "option_premium_target")
//    private BigDecimal optionPremiumTarget;
//
//    @Column(name = "option_premium_stop_loss")
//    private BigDecimal optionPremiumStopLoss;
//
//    @Column(name = "option_investment")
//    private BigDecimal optionInvestment;
//
//    @Column(name = "option_est_profit_loss")
//    private BigDecimal optionEstProfitLoss;
//
//    @Column(name = "volatility_category")
//    private String volatilityCategory;
//
//    @Column(name = "liquidity_check")
//    private String liquidityCheck;
//
//    @Column(name = "confidence_score", columnDefinition = "TINYINT")
//    private Integer confidenceScore;
//
//    @Column(name = "option_trade_suggestion", length = 1000)
//    private String optionTradeSuggestion;
//
//    @Column(name = "last_alerted_action")
//    private String lastAlertedAction;
//
//    @Column(name = "updated_at")
//    private LocalDateTime updatedAt;
//    
//    @Column(name = "suggested_premium_target")
//    private BigDecimal suggestedPremiumTarget;
//
//    @Column(name = "suggested_premium_stop_loss")
//    private BigDecimal suggestedPremiumStopLoss;
//    
//    
//    //===============python=================
//    @Column(name = "ml_probability_up")
//    private BigDecimal mlProbabilityUp;
//
//    @Column(name = "ml_confidence")
//    private BigDecimal mlConfidence;
//
//    @Column(name = "ml_last_trained")
//    private LocalDateTime mlLastTrained;
//    
//    @Column(name = "ml_predicted_price")
//    private BigDecimal mlPredictedPrice;
//
//    @Column(name = "ml_predicted_return_pct")
//    private BigDecimal mlPredictedReturnPct;
//
//    @Column(name = "ml_range_low")
//    private BigDecimal mlRangeLow;
//
//    @Column(name = "ml_range_high")
//    private BigDecimal mlRangeHigh;
//    
//    @Column(name = "news_sentiment_score")
//    private BigDecimal newsSentimentScore;
//
//    @Column(name = "news_sentiment_label")
//    private String newsSentimentLabel;
//
//    @Column(name = "news_headline_count")
//    private Integer newsHeadlineCount;
//
//    @Column(name = "combined_probability_up")
//    private BigDecimal combinedProbabilityUp;
//    
//    @Column(name = "suggested_quantity")
//    private Integer suggestedQuantity;
//    
//    //==================python end ======================
//
//	/**
//	 * @return the nseCode
//	 */
//	public String getNseCode() {
//		return nseCode;
//	}
//
//	/**
//	 * @param nseCode the nseCode to set
//	 */
//	public void setNseCode(String nseCode) {
//		this.nseCode = nseCode;
//	}
//
//	/**
//	 * @return the companyName
//	 */
//	public String getCompanyName() {
//		return companyName;
//	}
//
//	/**
//	 * @param companyName the companyName to set
//	 */
//	public void setCompanyName(String companyName) {
//		this.companyName = companyName;
//	}
//
//	/**
//	 * @return the cmp
//	 */
//	public BigDecimal getCmp() {
//		return cmp;
//	}
//
//	/**
//	 * @param cmp the cmp to set
//	 */
//	public void setCmp(BigDecimal cmp) {
//		this.cmp = cmp;
//	}
//
//	/**
//	 * @return the dayChangePct
//	 */
//	public BigDecimal getDayChangePct() {
//		return dayChangePct;
//	}
//
//	/**
//	 * @param dayChangePct the dayChangePct to set
//	 */
//	public void setDayChangePct(BigDecimal dayChangePct) {
//		this.dayChangePct = dayChangePct;
//	}
//
//	/**
//	 * @return the dayHigh
//	 */
//	public BigDecimal getDayHigh() {
//		return dayHigh;
//	}
//
//	/**
//	 * @param dayHigh the dayHigh to set
//	 */
//	public void setDayHigh(BigDecimal dayHigh) {
//		this.dayHigh = dayHigh;
//	}
//
//	/**
//	 * @return the dayLow
//	 */
//	public BigDecimal getDayLow() {
//		return dayLow;
//	}
//
//	/**
//	 * @param dayLow the dayLow to set
//	 */
//	public void setDayLow(BigDecimal dayLow) {
//		this.dayLow = dayLow;
//	}
//
//	/**
//	 * @return the dayRangePosPct
//	 */
//	public BigDecimal getDayRangePosPct() {
//		return dayRangePosPct;
//	}
//
//	/**
//	 * @param dayRangePosPct the dayRangePosPct to set
//	 */
//	public void setDayRangePosPct(BigDecimal dayRangePosPct) {
//		this.dayRangePosPct = dayRangePosPct;
//	}
//
//	/**
//	 * @return the week52High
//	 */
//	public BigDecimal getWeek52High() {
//		return week52High;
//	}
//
//	/**
//	 * @param week52High the week52High to set
//	 */
//	public void setWeek52High(BigDecimal week52High) {
//		this.week52High = week52High;
//	}
//
//	/**
//	 * @return the week52Low
//	 */
//	public BigDecimal getWeek52Low() {
//		return week52Low;
//	}
//
//	/**
//	 * @param week52Low the week52Low to set
//	 */
//	public void setWeek52Low(BigDecimal week52Low) {
//		this.week52Low = week52Low;
//	}
//
//	/**
//	 * @return the pctFrom52wHigh
//	 */
//	public BigDecimal getPctFrom52wHigh() {
//		return pctFrom52wHigh;
//	}
//
//	/**
//	 * @param pctFrom52wHigh the pctFrom52wHigh to set
//	 */
//	public void setPctFrom52wHigh(BigDecimal pctFrom52wHigh) {
//		this.pctFrom52wHigh = pctFrom52wHigh;
//	}
//
//	/**
//	 * @return the sma20
//	 */
//	public BigDecimal getSma20() {
//		return sma20;
//	}
//
//	/**
//	 * @param sma20 the sma20 to set
//	 */
//	public void setSma20(BigDecimal sma20) {
//		this.sma20 = sma20;
//	}
//
//	/**
//	 * @return the sma50
//	 */
//	public BigDecimal getSma50() {
//		return sma50;
//	}
//
//	/**
//	 * @param sma50 the sma50 to set
//	 */
//	public void setSma50(BigDecimal sma50) {
//		this.sma50 = sma50;
//	}
//
//	/**
//	 * @return the trendSignal
//	 */
//	public String getTrendSignal() {
//		return trendSignal;
//	}
//
//	/**
//	 * @param trendSignal the trendSignal to set
//	 */
//	public void setTrendSignal(String trendSignal) {
//		this.trendSignal = trendSignal;
//	}
//
//	/**
//	 * @return the rsi14
//	 */
//	public BigDecimal getRsi14() {
//		return rsi14;
//	}
//
//	/**
//	 * @param rsi14 the rsi14 to set
//	 */
//	public void setRsi14(BigDecimal rsi14) {
//		this.rsi14 = rsi14;
//	}
//
//	/**
//	 * @return the rsiSignal
//	 */
//	public String getRsiSignal() {
//		return rsiSignal;
//	}
//
//	/**
//	 * @param rsiSignal the rsiSignal to set
//	 */
//	public void setRsiSignal(String rsiSignal) {
//		this.rsiSignal = rsiSignal;
//	}
//
//	/**
//	 * @return the volumeToday
//	 */
//	public Long getVolumeToday() {
//		return volumeToday;
//	}
//
//	/**
//	 * @param volumeToday the volumeToday to set
//	 */
//	public void setVolumeToday(Long volumeToday) {
//		this.volumeToday = volumeToday;
//	}
//
//	/**
//	 * @return the avgVolume20d
//	 */
//	public Long getAvgVolume20d() {
//		return avgVolume20d;
//	}
//
//	/**
//	 * @param avgVolume20d the avgVolume20d to set
//	 */
//	public void setAvgVolume20d(Long avgVolume20d) {
//		this.avgVolume20d = avgVolume20d;
//	}
//
//	/**
//	 * @return the volumeSignal
//	 */
//	public String getVolumeSignal() {
//		return volumeSignal;
//	}
//
//	/**
//	 * @param volumeSignal the volumeSignal to set
//	 */
//	public void setVolumeSignal(String volumeSignal) {
//		this.volumeSignal = volumeSignal;
//	}
//
//	/**
//	 * @return the atr14
//	 */
//	public BigDecimal getAtr14() {
//		return atr14;
//	}
//
//	/**
//	 * @param atr14 the atr14 to set
//	 */
//	public void setAtr14(BigDecimal atr14) {
//		this.atr14 = atr14;
//	}
//
//	/**
//	 * @return the overallVerdict
//	 */
//	public String getOverallVerdict() {
//		return overallVerdict;
//	}
//
//	/**
//	 * @param overallVerdict the overallVerdict to set
//	 */
//	public void setOverallVerdict(String overallVerdict) {
//		this.overallVerdict = overallVerdict;
//	}
//
//	/**
//	 * @return the intradayEntryZone
//	 */
//	public String getIntradayEntryZone() {
//		return intradayEntryZone;
//	}
//
//	/**
//	 * @param intradayEntryZone the intradayEntryZone to set
//	 */
//	public void setIntradayEntryZone(String intradayEntryZone) {
//		this.intradayEntryZone = intradayEntryZone;
//	}
//
//	/**
//	 * @return the intradayStopLoss
//	 */
//	public BigDecimal getIntradayStopLoss() {
//		return intradayStopLoss;
//	}
//
//	/**
//	 * @param intradayStopLoss the intradayStopLoss to set
//	 */
//	public void setIntradayStopLoss(BigDecimal intradayStopLoss) {
//		this.intradayStopLoss = intradayStopLoss;
//	}
//
//	/**
//	 * @return the intradayTarget
//	 */
//	public BigDecimal getIntradayTarget() {
//		return intradayTarget;
//	}
//
//	/**
//	 * @param intradayTarget the intradayTarget to set
//	 */
//	public void setIntradayTarget(BigDecimal intradayTarget) {
//		this.intradayTarget = intradayTarget;
//	}
//
//	/**
//	 * @return the swingStopLoss
//	 */
//	public BigDecimal getSwingStopLoss() {
//		return swingStopLoss;
//	}
//
//	/**
//	 * @param swingStopLoss the swingStopLoss to set
//	 */
//	public void setSwingStopLoss(BigDecimal swingStopLoss) {
//		this.swingStopLoss = swingStopLoss;
//	}
//
//	/**
//	 * @return the swingTarget
//	 */
//	public BigDecimal getSwingTarget() {
//		return swingTarget;
//	}
//
//	/**
//	 * @param swingTarget the swingTarget to set
//	 */
//	public void setSwingTarget(BigDecimal swingTarget) {
//		this.swingTarget = swingTarget;
//	}
//
//	/**
//	 * @return the reasoningNotes
//	 */
//	public String getReasoningNotes() {
//		return reasoningNotes;
//	}
//
//	/**
//	 * @param reasoningNotes the reasoningNotes to set
//	 */
//	public void setReasoningNotes(String reasoningNotes) {
//		this.reasoningNotes = reasoningNotes;
//	}
//
//	/**
//	 * @return the action
//	 */
//	public String getAction() {
//		return action;
//	}
//
//	/**
//	 * @param action the action to set
//	 */
//	public void setAction(String action) {
//		this.action = action;
//	}
//
//	/**
//	 * @return the tradeType
//	 */
//	public String getTradeType() {
//		return tradeType;
//	}
//
//	/**
//	 * @param tradeType the tradeType to set
//	 */
//	public void setTradeType(String tradeType) {
//		this.tradeType = tradeType;
//	}
//
//	/**
//	 * @return the suggestedHoldingPeriod
//	 */
//	public String getSuggestedHoldingPeriod() {
//		return suggestedHoldingPeriod;
//	}
//
//	/**
//	 * @param suggestedHoldingPeriod the suggestedHoldingPeriod to set
//	 */
//	public void setSuggestedHoldingPeriod(String suggestedHoldingPeriod) {
//		this.suggestedHoldingPeriod = suggestedHoldingPeriod;
//	}
//
//	/**
//	 * @return the minInvestmentIntraday
//	 */
//	public BigDecimal getMinInvestmentIntraday() {
//		return minInvestmentIntraday;
//	}
//
//	/**
//	 * @param minInvestmentIntraday the minInvestmentIntraday to set
//	 */
//	public void setMinInvestmentIntraday(BigDecimal minInvestmentIntraday) {
//		this.minInvestmentIntraday = minInvestmentIntraday;
//	}
//
//	/**
//	 * @return the minInvestmentDelivery
//	 */
//	public BigDecimal getMinInvestmentDelivery() {
//		return minInvestmentDelivery;
//	}
//
//	/**
//	 * @param minInvestmentDelivery the minInvestmentDelivery to set
//	 */
//	public void setMinInvestmentDelivery(BigDecimal minInvestmentDelivery) {
//		this.minInvestmentDelivery = minInvestmentDelivery;
//	}
//
//	/**
//	 * @return the intradayRiskReward
//	 */
//	public String getIntradayRiskReward() {
//		return intradayRiskReward;
//	}
//
//	/**
//	 * @param intradayRiskReward the intradayRiskReward to set
//	 */
//	public void setIntradayRiskReward(String intradayRiskReward) {
//		this.intradayRiskReward = intradayRiskReward;
//	}
//
//	/**
//	 * @return the deliveryRiskReward
//	 */
//	public String getDeliveryRiskReward() {
//		return deliveryRiskReward;
//	}
//
//	/**
//	 * @param deliveryRiskReward the deliveryRiskReward to set
//	 */
//	public void setDeliveryRiskReward(String deliveryRiskReward) {
//		this.deliveryRiskReward = deliveryRiskReward;
//	}
//
//	/**
//	 * @return the actionMemory
//	 */
//	public String getActionMemory() {
//		return actionMemory;
//	}
//
//	/**
//	 * @param actionMemory the actionMemory to set
//	 */
//	public void setActionMemory(String actionMemory) {
//		this.actionMemory = actionMemory;
//	}
//
//	/**
//	 * @return the actionLastChangedAt
//	 */
//	public LocalDateTime getActionLastChangedAt() {
//		return actionLastChangedAt;
//	}
//
//	/**
//	 * @param actionLastChangedAt the actionLastChangedAt to set
//	 */
//	public void setActionLastChangedAt(LocalDateTime actionLastChangedAt) {
//		this.actionLastChangedAt = actionLastChangedAt;
//	}
//
//	/**
//	 * @return the rightTimeIntraday
//	 */
//	public String getRightTimeIntraday() {
//		return rightTimeIntraday;
//	}
//
//	/**
//	 * @param rightTimeIntraday the rightTimeIntraday to set
//	 */
//	public void setRightTimeIntraday(String rightTimeIntraday) {
//		this.rightTimeIntraday = rightTimeIntraday;
//	}
//
//	/**
//	 * @return the reasonBuySell
//	 */
//	public String getReasonBuySell() {
//		return reasonBuySell;
//	}
//
//	/**
//	 * @param reasonBuySell the reasonBuySell to set
//	 */
//	public void setReasonBuySell(String reasonBuySell) {
//		this.reasonBuySell = reasonBuySell;
//	}
//
//	/**
//	 * @return the fnoAvailable
//	 */
//	public String getFnoAvailable() {
//		return fnoAvailable;
//	}
//
//	/**
//	 * @param fnoAvailable the fnoAvailable to set
//	 */
//	public void setFnoAvailable(String fnoAvailable) {
//		this.fnoAvailable = fnoAvailable;
//	}
//
//	/**
//	 * @return the optionType
//	 */
//	public String getOptionType() {
//		return optionType;
//	}
//
//	/**
//	 * @param optionType the optionType to set
//	 */
//	public void setOptionType(String optionType) {
//		this.optionType = optionType;
//	}
//
//	/**
//	 * @return the optionLotSize
//	 */
//	public Integer getOptionLotSize() {
//		return optionLotSize;
//	}
//
//	/**
//	 * @param optionLotSize the optionLotSize to set
//	 */
//	public void setOptionLotSize(Integer optionLotSize) {
//		this.optionLotSize = optionLotSize;
//	}
//
//	/**
//	 * @return the optionAtmStrike
//	 */
//	public BigDecimal getOptionAtmStrike() {
//		return optionAtmStrike;
//	}
//
//	/**
//	 * @param optionAtmStrike the optionAtmStrike to set
//	 */
//	public void setOptionAtmStrike(BigDecimal optionAtmStrike) {
//		this.optionAtmStrike = optionAtmStrike;
//	}
//
//	/**
//	 * @return the optionPremiumLtp
//	 */
//	public BigDecimal getOptionPremiumLtp() {
//		return optionPremiumLtp;
//	}
//
//	/**
//	 * @param optionPremiumLtp the optionPremiumLtp to set
//	 */
//	public void setOptionPremiumLtp(BigDecimal optionPremiumLtp) {
//		this.optionPremiumLtp = optionPremiumLtp;
//	}
//
//	/**
//	 * @return the optionPremiumTarget
//	 */
//	public BigDecimal getOptionPremiumTarget() {
//		return optionPremiumTarget;
//	}
//
//	/**
//	 * @param optionPremiumTarget the optionPremiumTarget to set
//	 */
//	public void setOptionPremiumTarget(BigDecimal optionPremiumTarget) {
//		this.optionPremiumTarget = optionPremiumTarget;
//	}
//
//	/**
//	 * @return the optionPremiumStopLoss
//	 */
//	public BigDecimal getOptionPremiumStopLoss() {
//		return optionPremiumStopLoss;
//	}
//
//	/**
//	 * @param optionPremiumStopLoss the optionPremiumStopLoss to set
//	 */
//	public void setOptionPremiumStopLoss(BigDecimal optionPremiumStopLoss) {
//		this.optionPremiumStopLoss = optionPremiumStopLoss;
//	}
//
//	/**
//	 * @return the optionInvestment
//	 */
//	public BigDecimal getOptionInvestment() {
//		return optionInvestment;
//	}
//
//	/**
//	 * @param optionInvestment the optionInvestment to set
//	 */
//	public void setOptionInvestment(BigDecimal optionInvestment) {
//		this.optionInvestment = optionInvestment;
//	}
//
//	/**
//	 * @return the optionEstProfitLoss
//	 */
//	public BigDecimal getOptionEstProfitLoss() {
//		return optionEstProfitLoss;
//	}
//
//	/**
//	 * @param optionEstProfitLoss the optionEstProfitLoss to set
//	 */
//	public void setOptionEstProfitLoss(BigDecimal optionEstProfitLoss) {
//		this.optionEstProfitLoss = optionEstProfitLoss;
//	}
//
//	/**
//	 * @return the volatilityCategory
//	 */
//	public String getVolatilityCategory() {
//		return volatilityCategory;
//	}
//
//	/**
//	 * @param volatilityCategory the volatilityCategory to set
//	 */
//	public void setVolatilityCategory(String volatilityCategory) {
//		this.volatilityCategory = volatilityCategory;
//	}
//
//	/**
//	 * @return the liquidityCheck
//	 */
//	public String getLiquidityCheck() {
//		return liquidityCheck;
//	}
//
//	/**
//	 * @param liquidityCheck the liquidityCheck to set
//	 */
//	public void setLiquidityCheck(String liquidityCheck) {
//		this.liquidityCheck = liquidityCheck;
//	}
//
//	/**
//	 * @return the confidenceScore
//	 */
//	public Integer getConfidenceScore() {
//		return confidenceScore;
//	}
//
//	/**
//	 * @param confidenceScore the confidenceScore to set
//	 */
//	public void setConfidenceScore(Integer confidenceScore) {
//		this.confidenceScore = confidenceScore;
//	}
//
//	/**
//	 * @return the optionTradeSuggestion
//	 */
//	public String getOptionTradeSuggestion() {
//		return optionTradeSuggestion;
//	}
//
//	/**
//	 * @param optionTradeSuggestion the optionTradeSuggestion to set
//	 */
//	public void setOptionTradeSuggestion(String optionTradeSuggestion) {
//		this.optionTradeSuggestion = optionTradeSuggestion;
//	}
//
//	/**
//	 * @return the lastAlertedAction
//	 */
//	public String getLastAlertedAction() {
//		return lastAlertedAction;
//	}
//
//	/**
//	 * @param lastAlertedAction the lastAlertedAction to set
//	 */
//	public void setLastAlertedAction(String lastAlertedAction) {
//		this.lastAlertedAction = lastAlertedAction;
//	}
//
//	/**
//	 * @return the updatedAt
//	 */
//	public LocalDateTime getUpdatedAt() {
//		return updatedAt;
//	}
//
//	/**
//	 * @param updatedAt the updatedAt to set
//	 */
//	public void setUpdatedAt(LocalDateTime updatedAt) {
//		this.updatedAt = updatedAt;
//	}
//	public BigDecimal getSuggestedPremiumTarget() { return suggestedPremiumTarget; }
//	public void setSuggestedPremiumTarget(BigDecimal suggestedPremiumTarget) { this.suggestedPremiumTarget = suggestedPremiumTarget; }
//
//	public BigDecimal getSuggestedPremiumStopLoss() { return suggestedPremiumStopLoss; }
//	public void setSuggestedPremiumStopLoss(BigDecimal suggestedPremiumStopLoss) { this.suggestedPremiumStopLoss = suggestedPremiumStopLoss; }
//	
//	
//	//=============python===================
//	public BigDecimal getMlProbabilityUp() { return mlProbabilityUp; }
//	public void setMlProbabilityUp(BigDecimal mlProbabilityUp) { this.mlProbabilityUp = mlProbabilityUp; }
//
//	public BigDecimal getMlConfidence() { return mlConfidence; }
//	public void setMlConfidence(BigDecimal mlConfidence) { this.mlConfidence = mlConfidence; }
//
//	public LocalDateTime getMlLastTrained() { return mlLastTrained; }
//	public void setMlLastTrained(LocalDateTime mlLastTrained) { this.mlLastTrained = mlLastTrained; }
//	
//	public BigDecimal getMlPredictedPrice() { return mlPredictedPrice; }
//	public void setMlPredictedPrice(BigDecimal mlPredictedPrice) { this.mlPredictedPrice = mlPredictedPrice; }
//
//	public BigDecimal getMlPredictedReturnPct() { return mlPredictedReturnPct; }
//	public void setMlPredictedReturnPct(BigDecimal mlPredictedReturnPct) { this.mlPredictedReturnPct = mlPredictedReturnPct; }
//
//	public BigDecimal getMlRangeLow() { return mlRangeLow; }
//	public void setMlRangeLow(BigDecimal mlRangeLow) { this.mlRangeLow = mlRangeLow; }
//
//	public BigDecimal getMlRangeHigh() { return mlRangeHigh; }
//	public void setMlRangeHigh(BigDecimal mlRangeHigh) { this.mlRangeHigh = mlRangeHigh; }
//	
//	public BigDecimal getNewsSentimentScore() { return newsSentimentScore; }
//	public void setNewsSentimentScore(BigDecimal newsSentimentScore) { this.newsSentimentScore = newsSentimentScore; }
//	public String getNewsSentimentLabel() { return newsSentimentLabel; }
//	public void setNewsSentimentLabel(String newsSentimentLabel) { this.newsSentimentLabel = newsSentimentLabel; }
//	public Integer getNewsHeadlineCount() { return newsHeadlineCount; }
//	public void setNewsHeadlineCount(Integer newsHeadlineCount) { this.newsHeadlineCount = newsHeadlineCount; }
//	public BigDecimal getCombinedProbabilityUp() { return combinedProbabilityUp; }
//	public void setCombinedProbabilityUp(BigDecimal combinedProbabilityUp) { this.combinedProbabilityUp = combinedProbabilityUp; }
//	
//	public Integer getSuggestedQuantity() {
//	    return suggestedQuantity;
//	}
//
//	public void setSuggestedQuantity(Integer suggestedQuantity) {
//	    this.suggestedQuantity = suggestedQuantity;
//	}
//}



//=====================final========================

//package com.stockexa.entity;
//
//import jakarta.persistence.*;
//import lombok.Data;
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//
//@Entity
//@Table(name = "stock_dashboard")
//@Data
//public class StockDashboard {
//
//    @Id
//    @Column(name = "nse_code")
//    private String nseCode;
//
//    @Column(name = "company_name")
//    private String companyName;
//
//    private BigDecimal cmp;
//
//    @Column(name = "day_change_pct")
//    private BigDecimal dayChangePct;
//
//    @Column(name = "day_high")
//    private BigDecimal dayHigh;
//
//    @Column(name = "day_low")
//    private BigDecimal dayLow;
//
//    @Column(name = "day_range_pos_pct")
//    private BigDecimal dayRangePosPct;
//
//    @Column(name = "week52_high")
//    private BigDecimal week52High;
//
//    @Column(name = "week52_low")
//    private BigDecimal week52Low;
//
//    @Column(name = "pct_from_52w_high")
//    private BigDecimal pctFrom52wHigh;
//
//    private BigDecimal sma20;
//    private BigDecimal sma50;
//
//    @Column(name = "trend_signal")
//    private String trendSignal;
//
//    private BigDecimal rsi14;
//
//    @Column(name = "rsi_signal")
//    private String rsiSignal;
//
//    @Column(name = "volume_today")
//    private Long volumeToday;
//
//    @Column(name = "avg_volume_20d")
//    private Long avgVolume20d;
//
//    @Column(name = "volume_signal")
//    private String volumeSignal;
//
//    private BigDecimal atr14;
//
//    @Column(name = "overall_verdict")
//    private String overallVerdict;
//
//    @Column(name = "intraday_entry_zone")
//    private String intradayEntryZone;
//
//    @Column(name = "intraday_stop_loss")
//    private BigDecimal intradayStopLoss;
//
//    @Column(name = "intraday_target")
//    private BigDecimal intradayTarget;
//
//    @Column(name = "swing_stop_loss")
//    private BigDecimal swingStopLoss;
//
//    @Column(name = "swing_target")
//    private BigDecimal swingTarget;
//
//    @Column(name = "reasoning_notes", columnDefinition = "TEXT")
//    private String reasoningNotes;
//
//    private String action;
//
//    @Column(name = "trade_type")
//    private String tradeType;
//
//    @Column(name = "suggested_holding_period")
//    private String suggestedHoldingPeriod;
//
//    @Column(name = "min_investment_intraday")
//    private BigDecimal minInvestmentIntraday;
//
//    @Column(name = "min_investment_delivery")
//    private BigDecimal minInvestmentDelivery;
//
//    @Column(name = "intraday_risk_reward")
//    private String intradayRiskReward;
//
//    @Column(name = "delivery_risk_reward")
//    private String deliveryRiskReward;
//
//    @Column(name = "action_memory")
//    private String actionMemory;
//
//    @Column(name = "action_last_changed_at")
//    private LocalDateTime actionLastChangedAt;
//
//    @Column(name = "right_time_intraday")
//    private String rightTimeIntraday;
//
//    @Column(name = "reason_buy_sell", length = 1000)
//    private String reasonBuySell;
//
//    @Column(name = "fno_available")
//    private String fnoAvailable;
//
//    @Column(name = "option_type")
//    private String optionType;
//
//    @Column(name = "option_lot_size")
//    private Integer optionLotSize;
//
//    @Column(name = "option_atm_strike")
//    private BigDecimal optionAtmStrike;
//
//    @Column(name = "option_premium_ltp")
//    private BigDecimal optionPremiumLtp;
//
//    @Column(name = "option_premium_target")
//    private BigDecimal optionPremiumTarget;
//
//    @Column(name = "option_premium_stop_loss")
//    private BigDecimal optionPremiumStopLoss;
//
//    @Column(name = "option_investment")
//    private BigDecimal optionInvestment;
//
//    @Column(name = "option_est_profit_loss")
//    private BigDecimal optionEstProfitLoss;
//
//    @Column(name = "volatility_category")
//    private String volatilityCategory;
//
//    @Column(name = "liquidity_check")
//    private String liquidityCheck;
//
//    @Column(name = "confidence_score", columnDefinition = "TINYINT")
//    private Integer confidenceScore;
//
//    @Column(name = "option_trade_suggestion", length = 1000)
//    private String optionTradeSuggestion;
//
//    @Column(name = "last_alerted_action")
//    private String lastAlertedAction;
//
//    @Column(name = "updated_at")
//    private LocalDateTime updatedAt;
//    
//    @Column(name = "suggested_premium_target")
//    private BigDecimal suggestedPremiumTarget;
//
//    @Column(name = "suggested_premium_stop_loss")
//    private BigDecimal suggestedPremiumStopLoss;
//    
//    //=============== ML & Python Attributes =================
//    @Column(name = "ml_probability_up")
//    private BigDecimal mlProbabilityUp;
//
//    @Column(name = "ml_confidence")
//    private BigDecimal mlConfidence;
//
//    @Column(name = "ml_last_trained")
//    private LocalDateTime mlLastTrained;
//    
//    @Column(name = "ml_predicted_price")
//    private BigDecimal mlPredictedPrice;
//
//    @Column(name = "ml_predicted_return_pct")
//    private BigDecimal mlPredictedReturnPct;
//
//    @Column(name = "ml_range_low")
//    private BigDecimal mlRangeLow;
//
//    @Column(name = "ml_range_high")
//    private BigDecimal mlRangeHigh;
//    
//    @Column(name = "news_sentiment_score")
//    private BigDecimal newsSentimentScore;
//
//    @Column(name = "news_sentiment_label")
//    private String newsSentimentLabel;
//
//    @Column(name = "news_headline_count")
//    private Integer newsHeadlineCount;
//
//    @Column(name = "combined_probability_up")
//    private BigDecimal combinedProbabilityUp;
//    
//    @Column(name = "suggested_quantity")
//    private Integer suggestedQuantity;
//    
//    @Column(name = "intraday_predicted_price")
//    private BigDecimal intradayPredictedPrice;
//
//    @Column(name = "intraday_probability_up")
//    private BigDecimal intradayProbabilityUp;
//
//    @Column(name = "intraday_predicted_return_pct")
//    private BigDecimal intradayPredictedReturnPct;
//
//    @Column(name = "intraday_range_low")
//    private BigDecimal intradayRangeLow;
//
//    @Column(name = "intraday_range_high")
//    private BigDecimal intradayRangeHigh;
//
//    @Column(name = "intraday_prediction_updated_at")
//    private LocalDateTime intradayPredictionUpdatedAt;
//
//	/**
//	 * @return the nseCode
//	 */
//	public String getNseCode() {
//		return nseCode;
//	}
//
//	/**
//	 * @param nseCode the nseCode to set
//	 */
//	public void setNseCode(String nseCode) {
//		this.nseCode = nseCode;
//	}
//
//	/**
//	 * @return the companyName
//	 */
//	public String getCompanyName() {
//		return companyName;
//	}
//
//	/**
//	 * @param companyName the companyName to set
//	 */
//	public void setCompanyName(String companyName) {
//		this.companyName = companyName;
//	}
//
//	/**
//	 * @return the cmp
//	 */
//	public BigDecimal getCmp() {
//		return cmp;
//	}
//
//	/**
//	 * @param cmp the cmp to set
//	 */
//	public void setCmp(BigDecimal cmp) {
//		this.cmp = cmp;
//	}
//
//	/**
//	 * @return the dayChangePct
//	 */
//	public BigDecimal getDayChangePct() {
//		return dayChangePct;
//	}
//
//	/**
//	 * @param dayChangePct the dayChangePct to set
//	 */
//	public void setDayChangePct(BigDecimal dayChangePct) {
//		this.dayChangePct = dayChangePct;
//	}
//
//	/**
//	 * @return the dayHigh
//	 */
//	public BigDecimal getDayHigh() {
//		return dayHigh;
//	}
//
//	/**
//	 * @param dayHigh the dayHigh to set
//	 */
//	public void setDayHigh(BigDecimal dayHigh) {
//		this.dayHigh = dayHigh;
//	}
//
//	/**
//	 * @return the dayLow
//	 */
//	public BigDecimal getDayLow() {
//		return dayLow;
//	}
//
//	/**
//	 * @param dayLow the dayLow to set
//	 */
//	public void setDayLow(BigDecimal dayLow) {
//		this.dayLow = dayLow;
//	}
//
//	/**
//	 * @return the dayRangePosPct
//	 */
//	public BigDecimal getDayRangePosPct() {
//		return dayRangePosPct;
//	}
//
//	/**
//	 * @param dayRangePosPct the dayRangePosPct to set
//	 */
//	public void setDayRangePosPct(BigDecimal dayRangePosPct) {
//		this.dayRangePosPct = dayRangePosPct;
//	}
//
//	/**
//	 * @return the week52High
//	 */
//	public BigDecimal getWeek52High() {
//		return week52High;
//	}
//
//	/**
//	 * @param week52High the week52High to set
//	 */
//	public void setWeek52High(BigDecimal week52High) {
//		this.week52High = week52High;
//	}
//
//	/**
//	 * @return the week52Low
//	 */
//	public BigDecimal getWeek52Low() {
//		return week52Low;
//	}
//
//	/**
//	 * @param week52Low the week52Low to set
//	 */
//	public void setWeek52Low(BigDecimal week52Low) {
//		this.week52Low = week52Low;
//	}
//
//	/**
//	 * @return the pctFrom52wHigh
//	 */
//	public BigDecimal getPctFrom52wHigh() {
//		return pctFrom52wHigh;
//	}
//
//	/**
//	 * @param pctFrom52wHigh the pctFrom52wHigh to set
//	 */
//	public void setPctFrom52wHigh(BigDecimal pctFrom52wHigh) {
//		this.pctFrom52wHigh = pctFrom52wHigh;
//	}
//
//	/**
//	 * @return the sma20
//	 */
//	public BigDecimal getSma20() {
//		return sma20;
//	}
//
//	/**
//	 * @param sma20 the sma20 to set
//	 */
//	public void setSma20(BigDecimal sma20) {
//		this.sma20 = sma20;
//	}
//
//	/**
//	 * @return the sma50
//	 */
//	public BigDecimal getSma50() {
//		return sma50;
//	}
//
//	/**
//	 * @param sma50 the sma50 to set
//	 */
//	public void setSma50(BigDecimal sma50) {
//		this.sma50 = sma50;
//	}
//
//	/**
//	 * @return the trendSignal
//	 */
//	public String getTrendSignal() {
//		return trendSignal;
//	}
//
//	/**
//	 * @param trendSignal the trendSignal to set
//	 */
//	public void setTrendSignal(String trendSignal) {
//		this.trendSignal = trendSignal;
//	}
//
//	/**
//	 * @return the rsi14
//	 */
//	public BigDecimal getRsi14() {
//		return rsi14;
//	}
//
//	/**
//	 * @param rsi14 the rsi14 to set
//	 */
//	public void setRsi14(BigDecimal rsi14) {
//		this.rsi14 = rsi14;
//	}
//
//	/**
//	 * @return the rsiSignal
//	 */
//	public String getRsiSignal() {
//		return rsiSignal;
//	}
//
//	/**
//	 * @param rsiSignal the rsiSignal to set
//	 */
//	public void setRsiSignal(String rsiSignal) {
//		this.rsiSignal = rsiSignal;
//	}
//
//	/**
//	 * @return the volumeToday
//	 */
//	public Long getVolumeToday() {
//		return volumeToday;
//	}
//
//	/**
//	 * @param volumeToday the volumeToday to set
//	 */
//	public void setVolumeToday(Long volumeToday) {
//		this.volumeToday = volumeToday;
//	}
//
//	/**
//	 * @return the avgVolume20d
//	 */
//	public Long getAvgVolume20d() {
//		return avgVolume20d;
//	}
//
//	/**
//	 * @param avgVolume20d the avgVolume20d to set
//	 */
//	public void setAvgVolume20d(Long avgVolume20d) {
//		this.avgVolume20d = avgVolume20d;
//	}
//
//	/**
//	 * @return the volumeSignal
//	 */
//	public String getVolumeSignal() {
//		return volumeSignal;
//	}
//
//	/**
//	 * @param volumeSignal the volumeSignal to set
//	 */
//	public void setVolumeSignal(String volumeSignal) {
//		this.volumeSignal = volumeSignal;
//	}
//
//	/**
//	 * @return the atr14
//	 */
//	public BigDecimal getAtr14() {
//		return atr14;
//	}
//
//	/**
//	 * @param atr14 the atr14 to set
//	 */
//	public void setAtr14(BigDecimal atr14) {
//		this.atr14 = atr14;
//	}
//
//	/**
//	 * @return the overallVerdict
//	 */
//	public String getOverallVerdict() {
//		return overallVerdict;
//	}
//
//	/**
//	 * @param overallVerdict the overallVerdict to set
//	 */
//	public void setOverallVerdict(String overallVerdict) {
//		this.overallVerdict = overallVerdict;
//	}
//
//	/**
//	 * @return the intradayEntryZone
//	 */
//	public String getIntradayEntryZone() {
//		return intradayEntryZone;
//	}
//
//	/**
//	 * @param intradayEntryZone the intradayEntryZone to set
//	 */
//	public void setIntradayEntryZone(String intradayEntryZone) {
//		this.intradayEntryZone = intradayEntryZone;
//	}
//
//	/**
//	 * @return the intradayStopLoss
//	 */
//	public BigDecimal getIntradayStopLoss() {
//		return intradayStopLoss;
//	}
//
//	/**
//	 * @param intradayStopLoss the intradayStopLoss to set
//	 */
//	public void setIntradayStopLoss(BigDecimal intradayStopLoss) {
//		this.intradayStopLoss = intradayStopLoss;
//	}
//
//	/**
//	 * @return the intradayTarget
//	 */
//	public BigDecimal getIntradayTarget() {
//		return intradayTarget;
//	}
//
//	/**
//	 * @param intradayTarget the intradayTarget to set
//	 */
//	public void setIntradayTarget(BigDecimal intradayTarget) {
//		this.intradayTarget = intradayTarget;
//	}
//
//	/**
//	 * @return the swingStopLoss
//	 */
//	public BigDecimal getSwingStopLoss() {
//		return swingStopLoss;
//	}
//
//	/**
//	 * @param swingStopLoss the swingStopLoss to set
//	 */
//	public void setSwingStopLoss(BigDecimal swingStopLoss) {
//		this.swingStopLoss = swingStopLoss;
//	}
//
//	/**
//	 * @return the swingTarget
//	 */
//	public BigDecimal getSwingTarget() {
//		return swingTarget;
//	}
//
//	/**
//	 * @param swingTarget the swingTarget to set
//	 */
//	public void setSwingTarget(BigDecimal swingTarget) {
//		this.swingTarget = swingTarget;
//	}
//
//	/**
//	 * @return the reasoningNotes
//	 */
//	public String getReasoningNotes() {
//		return reasoningNotes;
//	}
//
//	/**
//	 * @param reasoningNotes the reasoningNotes to set
//	 */
//	public void setReasoningNotes(String reasoningNotes) {
//		this.reasoningNotes = reasoningNotes;
//	}
//
//	/**
//	 * @return the action
//	 */
//	public String getAction() {
//		return action;
//	}
//
//	/**
//	 * @param action the action to set
//	 */
//	public void setAction(String action) {
//		this.action = action;
//	}
//
//	/**
//	 * @return the tradeType
//	 */
//	public String getTradeType() {
//		return tradeType;
//	}
//
//	/**
//	 * @param tradeType the tradeType to set
//	 */
//	public void setTradeType(String tradeType) {
//		this.tradeType = tradeType;
//	}
//
//	/**
//	 * @return the suggestedHoldingPeriod
//	 */
//	public String getSuggestedHoldingPeriod() {
//		return suggestedHoldingPeriod;
//	}
//
//	/**
//	 * @param suggestedHoldingPeriod the suggestedHoldingPeriod to set
//	 */
//	public void setSuggestedHoldingPeriod(String suggestedHoldingPeriod) {
//		this.suggestedHoldingPeriod = suggestedHoldingPeriod;
//	}
//
//	/**
//	 * @return the minInvestmentIntraday
//	 */
//	public BigDecimal getMinInvestmentIntraday() {
//		return minInvestmentIntraday;
//	}
//
//	/**
//	 * @param minInvestmentIntraday the minInvestmentIntraday to set
//	 */
//	public void setMinInvestmentIntraday(BigDecimal minInvestmentIntraday) {
//		this.minInvestmentIntraday = minInvestmentIntraday;
//	}
//
//	/**
//	 * @return the minInvestmentDelivery
//	 */
//	public BigDecimal getMinInvestmentDelivery() {
//		return minInvestmentDelivery;
//	}
//
//	/**
//	 * @param minInvestmentDelivery the minInvestmentDelivery to set
//	 */
//	public void setMinInvestmentDelivery(BigDecimal minInvestmentDelivery) {
//		this.minInvestmentDelivery = minInvestmentDelivery;
//	}
//
//	/**
//	 * @return the intradayRiskReward
//	 */
//	public String getIntradayRiskReward() {
//		return intradayRiskReward;
//	}
//
//	/**
//	 * @param intradayRiskReward the intradayRiskReward to set
//	 */
//	public void setIntradayRiskReward(String intradayRiskReward) {
//		this.intradayRiskReward = intradayRiskReward;
//	}
//
//	/**
//	 * @return the deliveryRiskReward
//	 */
//	public String getDeliveryRiskReward() {
//		return deliveryRiskReward;
//	}
//
//	/**
//	 * @param deliveryRiskReward the deliveryRiskReward to set
//	 */
//	public void setDeliveryRiskReward(String deliveryRiskReward) {
//		this.deliveryRiskReward = deliveryRiskReward;
//	}
//
//	/**
//	 * @return the actionMemory
//	 */
//	public String getActionMemory() {
//		return actionMemory;
//	}
//
//	/**
//	 * @param actionMemory the actionMemory to set
//	 */
//	public void setActionMemory(String actionMemory) {
//		this.actionMemory = actionMemory;
//	}
//
//	/**
//	 * @return the actionLastChangedAt
//	 */
//	public LocalDateTime getActionLastChangedAt() {
//		return actionLastChangedAt;
//	}
//
//	/**
//	 * @param actionLastChangedAt the actionLastChangedAt to set
//	 */
//	public void setActionLastChangedAt(LocalDateTime actionLastChangedAt) {
//		this.actionLastChangedAt = actionLastChangedAt;
//	}
//
//	/**
//	 * @return the rightTimeIntraday
//	 */
//	public String getRightTimeIntraday() {
//		return rightTimeIntraday;
//	}
//
//	/**
//	 * @param rightTimeIntraday the rightTimeIntraday to set
//	 */
//	public void setRightTimeIntraday(String rightTimeIntraday) {
//		this.rightTimeIntraday = rightTimeIntraday;
//	}
//
//	/**
//	 * @return the reasonBuySell
//	 */
//	public String getReasonBuySell() {
//		return reasonBuySell;
//	}
//
//	/**
//	 * @param reasonBuySell the reasonBuySell to set
//	 */
//	public void setReasonBuySell(String reasonBuySell) {
//		this.reasonBuySell = reasonBuySell;
//	}
//
//	/**
//	 * @return the fnoAvailable
//	 */
//	public String getFnoAvailable() {
//		return fnoAvailable;
//	}
//
//	/**
//	 * @param fnoAvailable the fnoAvailable to set
//	 */
//	public void setFnoAvailable(String fnoAvailable) {
//		this.fnoAvailable = fnoAvailable;
//	}
//
//	/**
//	 * @return the optionType
//	 */
//	public String getOptionType() {
//		return optionType;
//	}
//
//	/**
//	 * @param optionType the optionType to set
//	 */
//	public void setOptionType(String optionType) {
//		this.optionType = optionType;
//	}
//
//	/**
//	 * @return the optionLotSize
//	 */
//	public Integer getOptionLotSize() {
//		return optionLotSize;
//	}
//
//	/**
//	 * @param optionLotSize the optionLotSize to set
//	 */
//	public void setOptionLotSize(Integer optionLotSize) {
//		this.optionLotSize = optionLotSize;
//	}
//
//	/**
//	 * @return the optionAtmStrike
//	 */
//	public BigDecimal getOptionAtmStrike() {
//		return optionAtmStrike;
//	}
//
//	/**
//	 * @param optionAtmStrike the optionAtmStrike to set
//	 */
//	public void setOptionAtmStrike(BigDecimal optionAtmStrike) {
//		this.optionAtmStrike = optionAtmStrike;
//	}
//
//	/**
//	 * @return the optionPremiumLtp
//	 */
//	public BigDecimal getOptionPremiumLtp() {
//		return optionPremiumLtp;
//	}
//
//	/**
//	 * @param optionPremiumLtp the optionPremiumLtp to set
//	 */
//	public void setOptionPremiumLtp(BigDecimal optionPremiumLtp) {
//		this.optionPremiumLtp = optionPremiumLtp;
//	}
//
//	/**
//	 * @return the optionPremiumTarget
//	 */
//	public BigDecimal getOptionPremiumTarget() {
//		return optionPremiumTarget;
//	}
//
//	/**
//	 * @param optionPremiumTarget the optionPremiumTarget to set
//	 */
//	public void setOptionPremiumTarget(BigDecimal optionPremiumTarget) {
//		this.optionPremiumTarget = optionPremiumTarget;
//	}
//
//	/**
//	 * @return the optionPremiumStopLoss
//	 */
//	public BigDecimal getOptionPremiumStopLoss() {
//		return optionPremiumStopLoss;
//	}
//
//	/**
//	 * @param optionPremiumStopLoss the optionPremiumStopLoss to set
//	 */
//	public void setOptionPremiumStopLoss(BigDecimal optionPremiumStopLoss) {
//		this.optionPremiumStopLoss = optionPremiumStopLoss;
//	}
//
//	/**
//	 * @return the optionInvestment
//	 */
//	public BigDecimal getOptionInvestment() {
//		return optionInvestment;
//	}
//
//	/**
//	 * @param optionInvestment the optionInvestment to set
//	 */
//	public void setOptionInvestment(BigDecimal optionInvestment) {
//		this.optionInvestment = optionInvestment;
//	}
//
//	/**
//	 * @return the optionEstProfitLoss
//	 */
//	public BigDecimal getOptionEstProfitLoss() {
//		return optionEstProfitLoss;
//	}
//
//	/**
//	 * @param optionEstProfitLoss the optionEstProfitLoss to set
//	 */
//	public void setOptionEstProfitLoss(BigDecimal optionEstProfitLoss) {
//		this.optionEstProfitLoss = optionEstProfitLoss;
//	}
//
//	/**
//	 * @return the volatilityCategory
//	 */
//	public String getVolatilityCategory() {
//		return volatilityCategory;
//	}
//
//	/**
//	 * @param volatilityCategory the volatilityCategory to set
//	 */
//	public void setVolatilityCategory(String volatilityCategory) {
//		this.volatilityCategory = volatilityCategory;
//	}
//
//	/**
//	 * @return the liquidityCheck
//	 */
//	public String getLiquidityCheck() {
//		return liquidityCheck;
//	}
//
//	/**
//	 * @param liquidityCheck the liquidityCheck to set
//	 */
//	public void setLiquidityCheck(String liquidityCheck) {
//		this.liquidityCheck = liquidityCheck;
//	}
//
//	/**
//	 * @return the confidenceScore
//	 */
//	public Integer getConfidenceScore() {
//		return confidenceScore;
//	}
//
//	/**
//	 * @param confidenceScore the confidenceScore to set
//	 */
//	public void setConfidenceScore(Integer confidenceScore) {
//		this.confidenceScore = confidenceScore;
//	}
//
//	/**
//	 * @return the optionTradeSuggestion
//	 */
//	public String getOptionTradeSuggestion() {
//		return optionTradeSuggestion;
//	}
//
//	/**
//	 * @param optionTradeSuggestion the optionTradeSuggestion to set
//	 */
//	public void setOptionTradeSuggestion(String optionTradeSuggestion) {
//		this.optionTradeSuggestion = optionTradeSuggestion;
//	}
//
//	/**
//	 * @return the lastAlertedAction
//	 */
//	public String getLastAlertedAction() {
//		return lastAlertedAction;
//	}
//
//	/**
//	 * @param lastAlertedAction the lastAlertedAction to set
//	 */
//	public void setLastAlertedAction(String lastAlertedAction) {
//		this.lastAlertedAction = lastAlertedAction;
//	}
//
//	/**
//	 * @return the updatedAt
//	 */
//	public LocalDateTime getUpdatedAt() {
//		return updatedAt;
//	}
//
//	/**
//	 * @param updatedAt the updatedAt to set
//	 */
//	public void setUpdatedAt(LocalDateTime updatedAt) {
//		this.updatedAt = updatedAt;
//	}
//
//	/**
//	 * @return the suggestedPremiumTarget
//	 */
//	public BigDecimal getSuggestedPremiumTarget() {
//		return suggestedPremiumTarget;
//	}
//
//	/**
//	 * @param suggestedPremiumTarget the suggestedPremiumTarget to set
//	 */
//	public void setSuggestedPremiumTarget(BigDecimal suggestedPremiumTarget) {
//		this.suggestedPremiumTarget = suggestedPremiumTarget;
//	}
//
//	/**
//	 * @return the suggestedPremiumStopLoss
//	 */
//	public BigDecimal getSuggestedPremiumStopLoss() {
//		return suggestedPremiumStopLoss;
//	}
//
//	/**
//	 * @param suggestedPremiumStopLoss the suggestedPremiumStopLoss to set
//	 */
//	public void setSuggestedPremiumStopLoss(BigDecimal suggestedPremiumStopLoss) {
//		this.suggestedPremiumStopLoss = suggestedPremiumStopLoss;
//	}
//
//	/**
//	 * @return the mlProbabilityUp
//	 */
//	public BigDecimal getMlProbabilityUp() {
//		return mlProbabilityUp;
//	}
//
//	/**
//	 * @param mlProbabilityUp the mlProbabilityUp to set
//	 */
//	public void setMlProbabilityUp(BigDecimal mlProbabilityUp) {
//		this.mlProbabilityUp = mlProbabilityUp;
//	}
//
//	/**
//	 * @return the mlConfidence
//	 */
//	public BigDecimal getMlConfidence() {
//		return mlConfidence;
//	}
//
//	/**
//	 * @param mlConfidence the mlConfidence to set
//	 */
//	public void setMlConfidence(BigDecimal mlConfidence) {
//		this.mlConfidence = mlConfidence;
//	}
//
//	/**
//	 * @return the mlLastTrained
//	 */
//	public LocalDateTime getMlLastTrained() {
//		return mlLastTrained;
//	}
//
//	/**
//	 * @param mlLastTrained the mlLastTrained to set
//	 */
//	public void setMlLastTrained(LocalDateTime mlLastTrained) {
//		this.mlLastTrained = mlLastTrained;
//	}
//
//	/**
//	 * @return the mlPredictedPrice
//	 */
//	public BigDecimal getMlPredictedPrice() {
//		return mlPredictedPrice;
//	}
//
//	/**
//	 * @param mlPredictedPrice the mlPredictedPrice to set
//	 */
//	public void setMlPredictedPrice(BigDecimal mlPredictedPrice) {
//		this.mlPredictedPrice = mlPredictedPrice;
//	}
//
//	/**
//	 * @return the mlPredictedReturnPct
//	 */
//	public BigDecimal getMlPredictedReturnPct() {
//		return mlPredictedReturnPct;
//	}
//
//	/**
//	 * @param mlPredictedReturnPct the mlPredictedReturnPct to set
//	 */
//	public void setMlPredictedReturnPct(BigDecimal mlPredictedReturnPct) {
//		this.mlPredictedReturnPct = mlPredictedReturnPct;
//	}
//
//	/**
//	 * @return the mlRangeLow
//	 */
//	public BigDecimal getMlRangeLow() {
//		return mlRangeLow;
//	}
//
//	/**
//	 * @param mlRangeLow the mlRangeLow to set
//	 */
//	public void setMlRangeLow(BigDecimal mlRangeLow) {
//		this.mlRangeLow = mlRangeLow;
//	}
//
//	/**
//	 * @return the mlRangeHigh
//	 */
//	public BigDecimal getMlRangeHigh() {
//		return mlRangeHigh;
//	}
//
//	/**
//	 * @param mlRangeHigh the mlRangeHigh to set
//	 */
//	public void setMlRangeHigh(BigDecimal mlRangeHigh) {
//		this.mlRangeHigh = mlRangeHigh;
//	}
//
//	/**
//	 * @return the newsSentimentScore
//	 */
//	public BigDecimal getNewsSentimentScore() {
//		return newsSentimentScore;
//	}
//
//	/**
//	 * @param newsSentimentScore the newsSentimentScore to set
//	 */
//	public void setNewsSentimentScore(BigDecimal newsSentimentScore) {
//		this.newsSentimentScore = newsSentimentScore;
//	}
//
//	/**
//	 * @return the newsSentimentLabel
//	 */
//	public String getNewsSentimentLabel() {
//		return newsSentimentLabel;
//	}
//
//	/**
//	 * @param newsSentimentLabel the newsSentimentLabel to set
//	 */
//	public void setNewsSentimentLabel(String newsSentimentLabel) {
//		this.newsSentimentLabel = newsSentimentLabel;
//	}
//
//	/**
//	 * @return the newsHeadlineCount
//	 */
//	public Integer getNewsHeadlineCount() {
//		return newsHeadlineCount;
//	}
//
//	/**
//	 * @param newsHeadlineCount the newsHeadlineCount to set
//	 */
//	public void setNewsHeadlineCount(Integer newsHeadlineCount) {
//		this.newsHeadlineCount = newsHeadlineCount;
//	}
//
//	/**
//	 * @return the combinedProbabilityUp
//	 */
//	public BigDecimal getCombinedProbabilityUp() {
//		return combinedProbabilityUp;
//	}
//
//	/**
//	 * @param combinedProbabilityUp the combinedProbabilityUp to set
//	 */
//	public void setCombinedProbabilityUp(BigDecimal combinedProbabilityUp) {
//		this.combinedProbabilityUp = combinedProbabilityUp;
//	}
//
//	/**
//	 * @return the suggestedQuantity
//	 */
//	public Integer getSuggestedQuantity() {
//		return suggestedQuantity;
//	}
//
//	/**
//	 * @param suggestedQuantity the suggestedQuantity to set
//	 */
//	public void setSuggestedQuantity(Integer suggestedQuantity) {
//		this.suggestedQuantity = suggestedQuantity;
//	}
//    
//	public BigDecimal getIntradayPredictedPrice() { return intradayPredictedPrice; }
//	public void setIntradayPredictedPrice(BigDecimal intradayPredictedPrice) { this.intradayPredictedPrice = intradayPredictedPrice; }
//	public BigDecimal getIntradayProbabilityUp() { return intradayProbabilityUp; }
//	public void setIntradayProbabilityUp(BigDecimal intradayProbabilityUp) { this.intradayProbabilityUp = intradayProbabilityUp; }
//	public BigDecimal getIntradayPredictedReturnPct() { return intradayPredictedReturnPct; }
//	public void setIntradayPredictedReturnPct(BigDecimal intradayPredictedReturnPct) { this.intradayPredictedReturnPct = intradayPredictedReturnPct; }
//	public BigDecimal getIntradayRangeLow() { return intradayRangeLow; }
//	public void setIntradayRangeLow(BigDecimal intradayRangeLow) { this.intradayRangeLow = intradayRangeLow; }
//	public BigDecimal getIntradayRangeHigh() { return intradayRangeHigh; }
//	public void setIntradayRangeHigh(BigDecimal intradayRangeHigh) { this.intradayRangeHigh = intradayRangeHigh; }
//	public LocalDateTime getIntradayPredictionUpdatedAt() { return intradayPredictionUpdatedAt; }
//	public void setIntradayPredictionUpdatedAt(LocalDateTime intradayPredictionUpdatedAt) { this.intradayPredictionUpdatedAt = intradayPredictionUpdatedAt; }
//    
//    
//    
//}


























package com.stockexa.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_dashboard")
@Data
public class StockDashboard {

    @Id
    @Column(name = "nse_code")
    private String nseCode;

    @Column(name = "company_name")
    private String companyName;

    private BigDecimal cmp;

    @Column(name = "day_change_pct")
    private BigDecimal dayChangePct;

    @Column(name = "day_high")
    private BigDecimal dayHigh;

    @Column(name = "day_low")
    private BigDecimal dayLow;

    @Column(name = "day_range_pos_pct")
    private BigDecimal dayRangePosPct;

    @Column(name = "week52_high")
    private BigDecimal week52High;

    @Column(name = "week52_low")
    private BigDecimal week52Low;

    @Column(name = "pct_from_52w_high")
    private BigDecimal pctFrom52wHigh;

    private BigDecimal sma20;
    private BigDecimal sma50;

    @Column(name = "trend_signal")
    private String trendSignal;

    private BigDecimal rsi14;

    @Column(name = "rsi_signal")
    private String rsiSignal;

    @Column(name = "volume_today")
    private Long volumeToday;

    @Column(name = "avg_volume_20d")
    private Long avgVolume20d;

    @Column(name = "volume_signal")
    private String volumeSignal;

    private BigDecimal atr14;

    @Column(name = "overall_verdict")
    private String overallVerdict;

    @Column(name = "intraday_entry_zone")
    private String intradayEntryZone;

    @Column(name = "intraday_stop_loss")
    private BigDecimal intradayStopLoss;

    @Column(name = "intraday_target")
    private BigDecimal intradayTarget;

    @Column(name = "swing_stop_loss")
    private BigDecimal swingStopLoss;

    @Column(name = "swing_target")
    private BigDecimal swingTarget;

    @Column(name = "reasoning_notes", columnDefinition = "TEXT")
    private String reasoningNotes;

    private String action;

    @Column(name = "trade_type")
    private String tradeType;

    @Column(name = "suggested_holding_period")
    private String suggestedHoldingPeriod;

    @Column(name = "min_investment_intraday")
    private BigDecimal minInvestmentIntraday;

    @Column(name = "min_investment_delivery")
    private BigDecimal minInvestmentDelivery;

    @Column(name = "intraday_risk_reward")
    private String intradayRiskReward;

    @Column(name = "delivery_risk_reward")
    private String deliveryRiskReward;

    @Column(name = "action_memory")
    private String actionMemory;

    @Column(name = "action_last_changed_at")
    private LocalDateTime actionLastChangedAt;

    @Column(name = "right_time_intraday")
    private String rightTimeIntraday;

    @Column(name = "reason_buy_sell", length = 1000)
    private String reasonBuySell;

    @Column(name = "fno_available")
    private String fnoAvailable;

    @Column(name = "option_type")
    private String optionType;

    @Column(name = "option_lot_size")
    private Integer optionLotSize;

    @Column(name = "option_atm_strike")
    private BigDecimal optionAtmStrike;

    @Column(name = "option_premium_ltp")
    private BigDecimal optionPremiumLtp;

    @Column(name = "option_premium_target")
    private BigDecimal optionPremiumTarget;

    @Column(name = "option_premium_stop_loss")
    private BigDecimal optionPremiumStopLoss;

    @Column(name = "option_investment")
    private BigDecimal optionInvestment;

    @Column(name = "option_est_profit_loss")
    private BigDecimal optionEstProfitLoss;

    @Column(name = "volatility_category")
    private String volatilityCategory;

    @Column(name = "liquidity_check")
    private String liquidityCheck;

    @Column(name = "confidence_score", columnDefinition = "TINYINT")
    private Integer confidenceScore;

    @Column(name = "option_trade_suggestion", length = 1000)
    private String optionTradeSuggestion;

    @Column(name = "last_alerted_action")
    private String lastAlertedAction;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "suggested_premium_target")
    private BigDecimal suggestedPremiumTarget;

    @Column(name = "suggested_premium_stop_loss")
    private BigDecimal suggestedPremiumStopLoss;
    
    //=============== ML & Python Attributes =================
    @Column(name = "ml_probability_up")
    private BigDecimal mlProbabilityUp;

    @Column(name = "ml_confidence")
    private BigDecimal mlConfidence;

    @Column(name = "ml_last_trained")
    private LocalDateTime mlLastTrained;
    
    @Column(name = "ml_predicted_price")
    private BigDecimal mlPredictedPrice;

    @Column(name = "ml_predicted_return_pct")
    private BigDecimal mlPredictedReturnPct;

    @Column(name = "ml_range_low")
    private BigDecimal mlRangeLow;

    @Column(name = "ml_range_high")
    private BigDecimal mlRangeHigh;
    
    @Column(name = "news_sentiment_score")
    private BigDecimal newsSentimentScore;

    @Column(name = "news_sentiment_label")
    private String newsSentimentLabel;

    @Column(name = "news_headline_count")
    private Integer newsHeadlineCount;

    @Column(name = "combined_probability_up")
    private BigDecimal combinedProbabilityUp;
    
    @Column(name = "suggested_quantity")
    private Integer suggestedQuantity;
    
    @Column(name = "intraday_predicted_price")
    private BigDecimal intradayPredictedPrice;

    @Column(name = "intraday_probability_up")
    private BigDecimal intradayProbabilityUp;

    @Column(name = "intraday_predicted_return_pct")
    private BigDecimal intradayPredictedReturnPct;

    @Column(name = "intraday_range_low")
    private BigDecimal intradayRangeLow;

    @Column(name = "intraday_range_high")
    private BigDecimal intradayRangeHigh;

    @Column(name = "intraday_prediction_updated_at")
    private LocalDateTime intradayPredictionUpdatedAt;

    //=============== Live 5m P&L & Trades Attributes =================
    @Column(name = "simulated_pnl")
    private BigDecimal simulatedPnl;

    @Column(name = "recent_5m_trades_json", columnDefinition = "TEXT")
    private String recent5mTradesJson;
    
    @Column(name = "open_trade_entry_price")
    private BigDecimal openTradeEntryPrice;

    @Column(name = "open_trade_entry_time")
    private LocalDateTime openTradeEntryTime;
    
    
    
    //============================ new ml logic ======================================
  //=============== New Prediction-Quality Attributes (delivery/predict-with-news) =================
    @Column(name = "ml_probability_down")
    private BigDecimal mlProbabilityDown;

    @Column(name = "ml_expected_error")
    private BigDecimal mlExpectedError;

    @Column(name = "ml_risk_level")
    private String mlRiskLevel;

    @Column(name = "ml_trend")
    private String mlTrend;

    @Column(name = "ml_momentum")
    private BigDecimal mlMomentum;

    @Column(name = "ml_volatility")
    private BigDecimal mlVolatility;

    @Column(name = "ml_model_agreement")
    private BigDecimal mlModelAgreement;

    @Column(name = "ml_prediction_quality")
    private String mlPredictionQuality;

    @Column(name = "ml_signal")
    private String mlSignal;

    @Column(name = "ml_signal_strength")
    private BigDecimal mlSignalStrength;

    @Column(name = "ml_buy_strength")
    private BigDecimal mlBuyStrength;

    @Column(name = "ml_sell_strength")
    private BigDecimal mlSellStrength;

    @Column(name = "news_weight")
    private BigDecimal newsWeight;

    //=============== New Prediction-Quality Attributes (intraday) =================
    @Column(name = "intraday_confidence")
    private BigDecimal intradayConfidence;

    @Column(name = "intraday_probability_down")
    private BigDecimal intradayProbabilityDown;

    @Column(name = "intraday_expected_error")
    private BigDecimal intradayExpectedError;

    @Column(name = "intraday_risk_level")
    private String intradayRiskLevel;

    @Column(name = "intraday_trend")
    private String intradayTrend;

    @Column(name = "intraday_momentum")
    private BigDecimal intradayMomentum;

    @Column(name = "intraday_volatility")
    private BigDecimal intradayVolatility;

    @Column(name = "intraday_model_agreement")
    private BigDecimal intradayModelAgreement;

    @Column(name = "intraday_prediction_quality")
    private String intradayPredictionQuality;

    @Column(name = "intraday_signal")
    private String intradaySignal;

    @Column(name = "intraday_signal_strength")
    private BigDecimal intradaySignalStrength;

    @Column(name = "intraday_buy_strength")
    private BigDecimal intradayBuyStrength;

    @Column(name = "intraday_sell_strength")
    private BigDecimal intradaySellStrength;

	/**
	 * @return the nseCode
	 */
	public String getNseCode() {
		return nseCode;
	}

	/**
	 * @param nseCode the nseCode to set
	 */
	public void setNseCode(String nseCode) {
		this.nseCode = nseCode;
	}

	/**
	 * @return the companyName
	 */
	public String getCompanyName() {
		return companyName;
	}

	/**
	 * @param companyName the companyName to set
	 */
	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}

	/**
	 * @return the cmp
	 */
	public BigDecimal getCmp() {
		return cmp;
	}

	/**
	 * @param cmp the cmp to set
	 */
	public void setCmp(BigDecimal cmp) {
		this.cmp = cmp;
	}

	/**
	 * @return the dayChangePct
	 */
	public BigDecimal getDayChangePct() {
		return dayChangePct;
	}

	/**
	 * @param dayChangePct the dayChangePct to set
	 */
	public void setDayChangePct(BigDecimal dayChangePct) {
		this.dayChangePct = dayChangePct;
	}

	/**
	 * @return the dayHigh
	 */
	public BigDecimal getDayHigh() {
		return dayHigh;
	}

	/**
	 * @param dayHigh the dayHigh to set
	 */
	public void setDayHigh(BigDecimal dayHigh) {
		this.dayHigh = dayHigh;
	}

	/**
	 * @return the dayLow
	 */
	public BigDecimal getDayLow() {
		return dayLow;
	}

	/**
	 * @param dayLow the dayLow to set
	 */
	public void setDayLow(BigDecimal dayLow) {
		this.dayLow = dayLow;
	}

	/**
	 * @return the dayRangePosPct
	 */
	public BigDecimal getDayRangePosPct() {
		return dayRangePosPct;
	}

	/**
	 * @param dayRangePosPct the dayRangePosPct to set
	 */
	public void setDayRangePosPct(BigDecimal dayRangePosPct) {
		this.dayRangePosPct = dayRangePosPct;
	}

	/**
	 * @return the week52High
	 */
	public BigDecimal getWeek52High() {
		return week52High;
	}

	/**
	 * @param week52High the week52High to set
	 */
	public void setWeek52High(BigDecimal week52High) {
		this.week52High = week52High;
	}

	/**
	 * @return the week52Low
	 */
	public BigDecimal getWeek52Low() {
		return week52Low;
	}

	/**
	 * @param week52Low the week52Low to set
	 */
	public void setWeek52Low(BigDecimal week52Low) {
		this.week52Low = week52Low;
	}

	/**
	 * @return the pctFrom52wHigh
	 */
	public BigDecimal getPctFrom52wHigh() {
		return pctFrom52wHigh;
	}

	/**
	 * @param pctFrom52wHigh the pctFrom52wHigh to set
	 */
	public void setPctFrom52wHigh(BigDecimal pctFrom52wHigh) {
		this.pctFrom52wHigh = pctFrom52wHigh;
	}

	/**
	 * @return the sma20
	 */
	public BigDecimal getSma20() {
		return sma20;
	}

	/**
	 * @param sma20 the sma20 to set
	 */
	public void setSma20(BigDecimal sma20) {
		this.sma20 = sma20;
	}

	/**
	 * @return the sma50
	 */
	public BigDecimal getSma50() {
		return sma50;
	}

	/**
	 * @param sma50 the sma50 to set
	 */
	public void setSma50(BigDecimal sma50) {
		this.sma50 = sma50;
	}

	/**
	 * @return the trendSignal
	 */
	public String getTrendSignal() {
		return trendSignal;
	}

	/**
	 * @param trendSignal the trendSignal to set
	 */
	public void setTrendSignal(String trendSignal) {
		this.trendSignal = trendSignal;
	}

	/**
	 * @return the rsi14
	 */
	public BigDecimal getRsi14() {
		return rsi14;
	}

	/**
	 * @param rsi14 the rsi14 to set
	 */
	public void setRsi14(BigDecimal rsi14) {
		this.rsi14 = rsi14;
	}

	/**
	 * @return the rsiSignal
	 */
	public String getRsiSignal() {
		return rsiSignal;
	}

	/**
	 * @param rsiSignal the rsiSignal to set
	 */
	public void setRsiSignal(String rsiSignal) {
		this.rsiSignal = rsiSignal;
	}

	/**
	 * @return the volumeToday
	 */
	public Long getVolumeToday() {
		return volumeToday;
	}

	/**
	 * @param volumeToday the volumeToday to set
	 */
	public void setVolumeToday(Long volumeToday) {
		this.volumeToday = volumeToday;
	}

	/**
	 * @return the avgVolume20d
	 */
	public Long getAvgVolume20d() {
		return avgVolume20d;
	}

	/**
	 * @param avgVolume20d the avgVolume20d to set
	 */
	public void setAvgVolume20d(Long avgVolume20d) {
		this.avgVolume20d = avgVolume20d;
	}

	/**
	 * @return the volumeSignal
	 */
	public String getVolumeSignal() {
		return volumeSignal;
	}

	/**
	 * @param volumeSignal the volumeSignal to set
	 */
	public void setVolumeSignal(String volumeSignal) {
		this.volumeSignal = volumeSignal;
	}

	/**
	 * @return the atr14
	 */
	public BigDecimal getAtr14() {
		return atr14;
	}

	/**
	 * @param atr14 the atr14 to set
	 */
	public void setAtr14(BigDecimal atr14) {
		this.atr14 = atr14;
	}

	/**
	 * @return the overallVerdict
	 */
	public String getOverallVerdict() {
		return overallVerdict;
	}

	/**
	 * @param overallVerdict the overallVerdict to set
	 */
	public void setOverallVerdict(String overallVerdict) {
		this.overallVerdict = overallVerdict;
	}

	/**
	 * @return the intradayEntryZone
	 */
	public String getIntradayEntryZone() {
		return intradayEntryZone;
	}

	/**
	 * @param intradayEntryZone the intradayEntryZone to set
	 */
	public void setIntradayEntryZone(String intradayEntryZone) {
		this.intradayEntryZone = intradayEntryZone;
	}

	/**
	 * @return the intradayStopLoss
	 */
	public BigDecimal getIntradayStopLoss() {
		return intradayStopLoss;
	}

	/**
	 * @param intradayStopLoss the intradayStopLoss to set
	 */
	public void setIntradayStopLoss(BigDecimal intradayStopLoss) {
		this.intradayStopLoss = intradayStopLoss;
	}

	/**
	 * @return the intradayTarget
	 */
	public BigDecimal getIntradayTarget() {
		return intradayTarget;
	}

	/**
	 * @param intradayTarget the intradayTarget to set
	 */
	public void setIntradayTarget(BigDecimal intradayTarget) {
		this.intradayTarget = intradayTarget;
	}

	/**
	 * @return the swingStopLoss
	 */
	public BigDecimal getSwingStopLoss() {
		return swingStopLoss;
	}

	/**
	 * @param swingStopLoss the swingStopLoss to set
	 */
	public void setSwingStopLoss(BigDecimal swingStopLoss) {
		this.swingStopLoss = swingStopLoss;
	}

	/**
	 * @return the swingTarget
	 */
	public BigDecimal getSwingTarget() {
		return swingTarget;
	}

	/**
	 * @param swingTarget the swingTarget to set
	 */
	public void setSwingTarget(BigDecimal swingTarget) {
		this.swingTarget = swingTarget;
	}

	/**
	 * @return the reasoningNotes
	 */
	public String getReasoningNotes() {
		return reasoningNotes;
	}

	/**
	 * @param reasoningNotes the reasoningNotes to set
	 */
	public void setReasoningNotes(String reasoningNotes) {
		this.reasoningNotes = reasoningNotes;
	}

	/**
	 * @return the action
	 */
	public String getAction() {
		return action;
	}

	/**
	 * @param action the action to set
	 */
	public void setAction(String action) {
		this.action = action;
	}

	/**
	 * @return the tradeType
	 */
	public String getTradeType() {
		return tradeType;
	}

	/**
	 * @param tradeType the tradeType to set
	 */
	public void setTradeType(String tradeType) {
		this.tradeType = tradeType;
	}

	/**
	 * @return the suggestedHoldingPeriod
	 */
	public String getSuggestedHoldingPeriod() {
		return suggestedHoldingPeriod;
	}

	/**
	 * @param suggestedHoldingPeriod the suggestedHoldingPeriod to set
	 */
	public void setSuggestedHoldingPeriod(String suggestedHoldingPeriod) {
		this.suggestedHoldingPeriod = suggestedHoldingPeriod;
	}

	/**
	 * @return the minInvestmentIntraday
	 */
	public BigDecimal getMinInvestmentIntraday() {
		return minInvestmentIntraday;
	}

	/**
	 * @param minInvestmentIntraday the minInvestmentIntraday to set
	 */
	public void setMinInvestmentIntraday(BigDecimal minInvestmentIntraday) {
		this.minInvestmentIntraday = minInvestmentIntraday;
	}

	/**
	 * @return the minInvestmentDelivery
	 */
	public BigDecimal getMinInvestmentDelivery() {
		return minInvestmentDelivery;
	}

	/**
	 * @param minInvestmentDelivery the minInvestmentDelivery to set
	 */
	public void setMinInvestmentDelivery(BigDecimal minInvestmentDelivery) {
		this.minInvestmentDelivery = minInvestmentDelivery;
	}

	/**
	 * @return the intradayRiskReward
	 */
	public String getIntradayRiskReward() {
		return intradayRiskReward;
	}

	/**
	 * @param intradayRiskReward the intradayRiskReward to set
	 */
	public void setIntradayRiskReward(String intradayRiskReward) {
		this.intradayRiskReward = intradayRiskReward;
	}

	/**
	 * @return the deliveryRiskReward
	 */
	public String getDeliveryRiskReward() {
		return deliveryRiskReward;
	}

	/**
	 * @param deliveryRiskReward the deliveryRiskReward to set
	 */
	public void setDeliveryRiskReward(String deliveryRiskReward) {
		this.deliveryRiskReward = deliveryRiskReward;
	}

	/**
	 * @return the actionMemory
	 */
	public String getActionMemory() {
		return actionMemory;
	}

	/**
	 * @param actionMemory the actionMemory to set
	 */
	public void setActionMemory(String actionMemory) {
		this.actionMemory = actionMemory;
	}

	/**
	 * @return the actionLastChangedAt
	 */
	public LocalDateTime getActionLastChangedAt() {
		return actionLastChangedAt;
	}

	/**
	 * @param actionLastChangedAt the actionLastChangedAt to set
	 */
	public void setActionLastChangedAt(LocalDateTime actionLastChangedAt) {
		this.actionLastChangedAt = actionLastChangedAt;
	}

	/**
	 * @return the rightTimeIntraday
	 */
	public String getRightTimeIntraday() {
		return rightTimeIntraday;
	}

	/**
	 * @param rightTimeIntraday the rightTimeIntraday to set
	 */
	public void setRightTimeIntraday(String rightTimeIntraday) {
		this.rightTimeIntraday = rightTimeIntraday;
	}

	/**
	 * @return the reasonBuySell
	 */
	public String getReasonBuySell() {
		return reasonBuySell;
	}

	/**
	 * @param reasonBuySell the reasonBuySell to set
	 */
	public void setReasonBuySell(String reasonBuySell) {
		this.reasonBuySell = reasonBuySell;
	}

	/**
	 * @return the fnoAvailable
	 */
	public String getFnoAvailable() {
		return fnoAvailable;
	}

	/**
	 * @param fnoAvailable the fnoAvailable to set
	 */
	public void setFnoAvailable(String fnoAvailable) {
		this.fnoAvailable = fnoAvailable;
	}

	/**
	 * @return the optionType
	 */
	public String getOptionType() {
		return optionType;
	}

	/**
	 * @param optionType the optionType to set
	 */
	public void setOptionType(String optionType) {
		this.optionType = optionType;
	}

	/**
	 * @return the optionLotSize
	 */
	public Integer getOptionLotSize() {
		return optionLotSize;
	}

	/**
	 * @param optionLotSize the optionLotSize to set
	 */
	public void setOptionLotSize(Integer optionLotSize) {
		this.optionLotSize = optionLotSize;
	}

	/**
	 * @return the optionAtmStrike
	 */
	public BigDecimal getOptionAtmStrike() {
		return optionAtmStrike;
	}

	/**
	 * @param optionAtmStrike the optionAtmStrike to set
	 */
	public void setOptionAtmStrike(BigDecimal optionAtmStrike) {
		this.optionAtmStrike = optionAtmStrike;
	}

	/**
	 * @return the optionPremiumLtp
	 */
	public BigDecimal getOptionPremiumLtp() {
		return optionPremiumLtp;
	}

	/**
	 * @param optionPremiumLtp the optionPremiumLtp to set
	 */
	public void setOptionPremiumLtp(BigDecimal optionPremiumLtp) {
		this.optionPremiumLtp = optionPremiumLtp;
	}

	/**
	 * @return the optionPremiumTarget
	 */
	public BigDecimal getOptionPremiumTarget() {
		return optionPremiumTarget;
	}

	/**
	 * @param optionPremiumTarget the optionPremiumTarget to set
	 */
	public void setOptionPremiumTarget(BigDecimal optionPremiumTarget) {
		this.optionPremiumTarget = optionPremiumTarget;
	}

	/**
	 * @return the optionPremiumStopLoss
	 */
	public BigDecimal getOptionPremiumStopLoss() {
		return optionPremiumStopLoss;
	}

	/**
	 * @param optionPremiumStopLoss the optionPremiumStopLoss to set
	 */
	public void setOptionPremiumStopLoss(BigDecimal optionPremiumStopLoss) {
		this.optionPremiumStopLoss = optionPremiumStopLoss;
	}

	/**
	 * @return the optionInvestment
	 */
	public BigDecimal getOptionInvestment() {
		return optionInvestment;
	}

	/**
	 * @param optionInvestment the optionInvestment to set
	 */
	public void setOptionInvestment(BigDecimal optionInvestment) {
		this.optionInvestment = optionInvestment;
	}

	/**
	 * @return the optionEstProfitLoss
	 */
	public BigDecimal getOptionEstProfitLoss() {
		return optionEstProfitLoss;
	}

	/**
	 * @param optionEstProfitLoss the optionEstProfitLoss to set
	 */
	public void setOptionEstProfitLoss(BigDecimal optionEstProfitLoss) {
		this.optionEstProfitLoss = optionEstProfitLoss;
	}

	/**
	 * @return the volatilityCategory
	 */
	public String getVolatilityCategory() {
		return volatilityCategory;
	}

	/**
	 * @param volatilityCategory the volatilityCategory to set
	 */
	public void setVolatilityCategory(String volatilityCategory) {
		this.volatilityCategory = volatilityCategory;
	}

	/**
	 * @return the liquidityCheck
	 */
	public String getLiquidityCheck() {
		return liquidityCheck;
	}

	/**
	 * @param liquidityCheck the liquidityCheck to set
	 */
	public void setLiquidityCheck(String liquidityCheck) {
		this.liquidityCheck = liquidityCheck;
	}

	/**
	 * @return the confidenceScore
	 */
	public Integer getConfidenceScore() {
		return confidenceScore;
	}

	/**
	 * @param confidenceScore the confidenceScore to set
	 */
	public void setConfidenceScore(Integer confidenceScore) {
		this.confidenceScore = confidenceScore;
	}

	/**
	 * @return the optionTradeSuggestion
	 */
	public String getOptionTradeSuggestion() {
		return optionTradeSuggestion;
	}

	/**
	 * @param optionTradeSuggestion the optionTradeSuggestion to set
	 */
	public void setOptionTradeSuggestion(String optionTradeSuggestion) {
		this.optionTradeSuggestion = optionTradeSuggestion;
	}

	/**
	 * @return the lastAlertedAction
	 */
	public String getLastAlertedAction() {
		return lastAlertedAction;
	}

	/**
	 * @param lastAlertedAction the lastAlertedAction to set
	 */
	public void setLastAlertedAction(String lastAlertedAction) {
		this.lastAlertedAction = lastAlertedAction;
	}

	/**
	 * @return the updatedAt
	 */
	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	/**
	 * @param updatedAt the updatedAt to set
	 */
	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

	/**
	 * @return the suggestedPremiumTarget
	 */
	public BigDecimal getSuggestedPremiumTarget() {
		return suggestedPremiumTarget;
	}

	/**
	 * @param suggestedPremiumTarget the suggestedPremiumTarget to set
	 */
	public void setSuggestedPremiumTarget(BigDecimal suggestedPremiumTarget) {
		this.suggestedPremiumTarget = suggestedPremiumTarget;
	}

	/**
	 * @return the suggestedPremiumStopLoss
	 */
	public BigDecimal getSuggestedPremiumStopLoss() {
		return suggestedPremiumStopLoss;
	}

	/**
	 * @param suggestedPremiumStopLoss the suggestedPremiumStopLoss to set
	 */
	public void setSuggestedPremiumStopLoss(BigDecimal suggestedPremiumStopLoss) {
		this.suggestedPremiumStopLoss = suggestedPremiumStopLoss;
	}

	/**
	 * @return the mlProbabilityUp
	 */
	public BigDecimal getMlProbabilityUp() {
		return mlProbabilityUp;
	}

	/**
	 * @param mlProbabilityUp the mlProbabilityUp to set
	 */
	public void setMlProbabilityUp(BigDecimal mlProbabilityUp) {
		this.mlProbabilityUp = mlProbabilityUp;
	}

	/**
	 * @return the mlConfidence
	 */
	public BigDecimal getMlConfidence() {
		return mlConfidence;
	}

	/**
	 * @param mlConfidence the mlConfidence to set
	 */
	public void setMlConfidence(BigDecimal mlConfidence) {
		this.mlConfidence = mlConfidence;
	}

	/**
	 * @return the mlLastTrained
	 */
	public LocalDateTime getMlLastTrained() {
		return mlLastTrained;
	}

	/**
	 * @param mlLastTrained the mlLastTrained to set
	 */
	public void setMlLastTrained(LocalDateTime mlLastTrained) {
		this.mlLastTrained = mlLastTrained;
	}

	/**
	 * @return the mlPredictedPrice
	 */
	public BigDecimal getMlPredictedPrice() {
		return mlPredictedPrice;
	}

	/**
	 * @param mlPredictedPrice the mlPredictedPrice to set
	 */
	public void setMlPredictedPrice(BigDecimal mlPredictedPrice) {
		this.mlPredictedPrice = mlPredictedPrice;
	}

	/**
	 * @return the mlPredictedReturnPct
	 */
	public BigDecimal getMlPredictedReturnPct() {
		return mlPredictedReturnPct;
	}

	/**
	 * @param mlPredictedReturnPct the mlPredictedReturnPct to set
	 */
	public void setMlPredictedReturnPct(BigDecimal mlPredictedReturnPct) {
		this.mlPredictedReturnPct = mlPredictedReturnPct;
	}

	/**
	 * @return the mlRangeLow
	 */
	public BigDecimal getMlRangeLow() {
		return mlRangeLow;
	}

	/**
	 * @param mlRangeLow the mlRangeLow to set
	 */
	public void setMlRangeLow(BigDecimal mlRangeLow) {
		this.mlRangeLow = mlRangeLow;
	}

	/**
	 * @return the mlRangeHigh
	 */
	public BigDecimal getMlRangeHigh() {
		return mlRangeHigh;
	}

	/**
	 * @param mlRangeHigh the mlRangeHigh to set
	 */
	public void setMlRangeHigh(BigDecimal mlRangeHigh) {
		this.mlRangeHigh = mlRangeHigh;
	}

	/**
	 * @return the newsSentimentScore
	 */
	public BigDecimal getNewsSentimentScore() {
		return newsSentimentScore;
	}

	/**
	 * @param newsSentimentScore the newsSentimentScore to set
	 */
	public void setNewsSentimentScore(BigDecimal newsSentimentScore) {
		this.newsSentimentScore = newsSentimentScore;
	}

	/**
	 * @return the newsSentimentLabel
	 */
	public String getNewsSentimentLabel() {
		return newsSentimentLabel;
	}

	/**
	 * @param newsSentimentLabel the newsSentimentLabel to set
	 */
	public void setNewsSentimentLabel(String newsSentimentLabel) {
		this.newsSentimentLabel = newsSentimentLabel;
	}

	/**
	 * @return the newsHeadlineCount
	 */
	public Integer getNewsHeadlineCount() {
		return newsHeadlineCount;
	}

	/**
	 * @param newsHeadlineCount the newsHeadlineCount to set
	 */
	public void setNewsHeadlineCount(Integer newsHeadlineCount) {
		this.newsHeadlineCount = newsHeadlineCount;
	}

	/**
	 * @return the combinedProbabilityUp
	 */
	public BigDecimal getCombinedProbabilityUp() {
		return combinedProbabilityUp;
	}

	/**
	 * @param combinedProbabilityUp the combinedProbabilityUp to set
	 */
	public void setCombinedProbabilityUp(BigDecimal combinedProbabilityUp) {
		this.combinedProbabilityUp = combinedProbabilityUp;
	}

	/**
	 * @return the suggestedQuantity
	 */
	public Integer getSuggestedQuantity() {
		return suggestedQuantity;
	}

	/**
	 * @param suggestedQuantity the suggestedQuantity to set
	 */
	public void setSuggestedQuantity(Integer suggestedQuantity) {
		this.suggestedQuantity = suggestedQuantity;
	}

	/**
	 * @return the intradayPredictedPrice
	 */
	public BigDecimal getIntradayPredictedPrice() {
		return intradayPredictedPrice;
	}

	/**
	 * @param intradayPredictedPrice the intradayPredictedPrice to set
	 */
	public void setIntradayPredictedPrice(BigDecimal intradayPredictedPrice) {
		this.intradayPredictedPrice = intradayPredictedPrice;
	}

	/**
	 * @return the intradayProbabilityUp
	 */
	public BigDecimal getIntradayProbabilityUp() {
		return intradayProbabilityUp;
	}

	/**
	 * @param intradayProbabilityUp the intradayProbabilityUp to set
	 */
	public void setIntradayProbabilityUp(BigDecimal intradayProbabilityUp) {
		this.intradayProbabilityUp = intradayProbabilityUp;
	}

	/**
	 * @return the intradayPredictedReturnPct
	 */
	public BigDecimal getIntradayPredictedReturnPct() {
		return intradayPredictedReturnPct;
	}

	/**
	 * @param intradayPredictedReturnPct the intradayPredictedReturnPct to set
	 */
	public void setIntradayPredictedReturnPct(BigDecimal intradayPredictedReturnPct) {
		this.intradayPredictedReturnPct = intradayPredictedReturnPct;
	}

	/**
	 * @return the intradayRangeLow
	 */
	public BigDecimal getIntradayRangeLow() {
		return intradayRangeLow;
	}

	/**
	 * @param intradayRangeLow the intradayRangeLow to set
	 */
	public void setIntradayRangeLow(BigDecimal intradayRangeLow) {
		this.intradayRangeLow = intradayRangeLow;
	}

	/**
	 * @return the intradayRangeHigh
	 */
	public BigDecimal getIntradayRangeHigh() {
		return intradayRangeHigh;
	}

	/**
	 * @param intradayRangeHigh the intradayRangeHigh to set
	 */
	public void setIntradayRangeHigh(BigDecimal intradayRangeHigh) {
		this.intradayRangeHigh = intradayRangeHigh;
	}

	/**
	 * @return the intradayPredictionUpdatedAt
	 */
	public LocalDateTime getIntradayPredictionUpdatedAt() {
		return intradayPredictionUpdatedAt;
	}

	/**
	 * @param intradayPredictionUpdatedAt the intradayPredictionUpdatedAt to set
	 */
	public void setIntradayPredictionUpdatedAt(LocalDateTime intradayPredictionUpdatedAt) {
		this.intradayPredictionUpdatedAt = intradayPredictionUpdatedAt;
	}

	/**
	 * @return the simulatedPnl
	 */
	public BigDecimal getSimulatedPnl() {
		return simulatedPnl;
	}

	/**
	 * @param simulatedPnl the simulatedPnl to set
	 */
	public void setSimulatedPnl(BigDecimal simulatedPnl) {
		this.simulatedPnl = simulatedPnl;
	}

	/**
	 * @return the recent5mTradesJson
	 */
	public String getRecent5mTradesJson() {
		return recent5mTradesJson;
	}

	/**
	 * @param recent5mTradesJson the recent5mTradesJson to set
	 */
	public void setRecent5mTradesJson(String recent5mTradesJson) {
		this.recent5mTradesJson = recent5mTradesJson;
	}
    
	public BigDecimal getOpenTradeEntryPrice() { return openTradeEntryPrice; }
	public void setOpenTradeEntryPrice(BigDecimal openTradeEntryPrice) { this.openTradeEntryPrice = openTradeEntryPrice; }
	public LocalDateTime getOpenTradeEntryTime() { return openTradeEntryTime; }
	public void setOpenTradeEntryTime(LocalDateTime openTradeEntryTime) { this.openTradeEntryTime = openTradeEntryTime; }

	
	
	// ================================ new ml logics===========================
	
	/**
	 * @return the mlProbabilityDown
	 */
	public BigDecimal getMlProbabilityDown() {
		return mlProbabilityDown;
	}

	/**
	 * @param mlProbabilityDown the mlProbabilityDown to set
	 */
	public void setMlProbabilityDown(BigDecimal mlProbabilityDown) {
		this.mlProbabilityDown = mlProbabilityDown;
	}

	/**
	 * @return the mlExpectedError
	 */
	public BigDecimal getMlExpectedError() {
		return mlExpectedError;
	}

	/**
	 * @param mlExpectedError the mlExpectedError to set
	 */
	public void setMlExpectedError(BigDecimal mlExpectedError) {
		this.mlExpectedError = mlExpectedError;
	}

	/**
	 * @return the mlRiskLevel
	 */
	public String getMlRiskLevel() {
		return mlRiskLevel;
	}

	/**
	 * @param mlRiskLevel the mlRiskLevel to set
	 */
	public void setMlRiskLevel(String mlRiskLevel) {
		this.mlRiskLevel = mlRiskLevel;
	}

	/**
	 * @return the mlTrend
	 */
	public String getMlTrend() {
		return mlTrend;
	}

	/**
	 * @param mlTrend the mlTrend to set
	 */
	public void setMlTrend(String mlTrend) {
		this.mlTrend = mlTrend;
	}

	/**
	 * @return the mlMomentum
	 */
	public BigDecimal getMlMomentum() {
		return mlMomentum;
	}

	/**
	 * @param mlMomentum the mlMomentum to set
	 */
	public void setMlMomentum(BigDecimal mlMomentum) {
		this.mlMomentum = mlMomentum;
	}

	/**
	 * @return the mlVolatility
	 */
	public BigDecimal getMlVolatility() {
		return mlVolatility;
	}

	/**
	 * @param mlVolatility the mlVolatility to set
	 */
	public void setMlVolatility(BigDecimal mlVolatility) {
		this.mlVolatility = mlVolatility;
	}

	/**
	 * @return the mlModelAgreement
	 */
	public BigDecimal getMlModelAgreement() {
		return mlModelAgreement;
	}

	/**
	 * @param mlModelAgreement the mlModelAgreement to set
	 */
	public void setMlModelAgreement(BigDecimal mlModelAgreement) {
		this.mlModelAgreement = mlModelAgreement;
	}

	/**
	 * @return the mlPredictionQuality
	 */
	public String getMlPredictionQuality() {
		return mlPredictionQuality;
	}

	/**
	 * @param mlPredictionQuality the mlPredictionQuality to set
	 */
	public void setMlPredictionQuality(String mlPredictionQuality) {
		this.mlPredictionQuality = mlPredictionQuality;
	}

	/**
	 * @return the mlSignal
	 */
	public String getMlSignal() {
		return mlSignal;
	}

	/**
	 * @param mlSignal the mlSignal to set
	 */
	public void setMlSignal(String mlSignal) {
		this.mlSignal = mlSignal;
	}

	/**
	 * @return the mlSignalStrength
	 */
	public BigDecimal getMlSignalStrength() {
		return mlSignalStrength;
	}

	/**
	 * @param mlSignalStrength the mlSignalStrength to set
	 */
	public void setMlSignalStrength(BigDecimal mlSignalStrength) {
		this.mlSignalStrength = mlSignalStrength;
	}

	/**
	 * @return the mlBuyStrength
	 */
	public BigDecimal getMlBuyStrength() {
		return mlBuyStrength;
	}

	/**
	 * @param mlBuyStrength the mlBuyStrength to set
	 */
	public void setMlBuyStrength(BigDecimal mlBuyStrength) {
		this.mlBuyStrength = mlBuyStrength;
	}

	/**
	 * @return the mlSellStrength
	 */
	public BigDecimal getMlSellStrength() {
		return mlSellStrength;
	}

	/**
	 * @param mlSellStrength the mlSellStrength to set
	 */
	public void setMlSellStrength(BigDecimal mlSellStrength) {
		this.mlSellStrength = mlSellStrength;
	}

	/**
	 * @return the newsWeight
	 */
	public BigDecimal getNewsWeight() {
		return newsWeight;
	}

	/**
	 * @param newsWeight the newsWeight to set
	 */
	public void setNewsWeight(BigDecimal newsWeight) {
		this.newsWeight = newsWeight;
	}

	/**
	 * @return the intradayConfidence
	 */
	public BigDecimal getIntradayConfidence() {
		return intradayConfidence;
	}

	/**
	 * @param intradayConfidence the intradayConfidence to set
	 */
	public void setIntradayConfidence(BigDecimal intradayConfidence) {
		this.intradayConfidence = intradayConfidence;
	}

	/**
	 * @return the intradayProbabilityDown
	 */
	public BigDecimal getIntradayProbabilityDown() {
		return intradayProbabilityDown;
	}

	/**
	 * @param intradayProbabilityDown the intradayProbabilityDown to set
	 */
	public void setIntradayProbabilityDown(BigDecimal intradayProbabilityDown) {
		this.intradayProbabilityDown = intradayProbabilityDown;
	}

	/**
	 * @return the intradayExpectedError
	 */
	public BigDecimal getIntradayExpectedError() {
		return intradayExpectedError;
	}

	/**
	 * @param intradayExpectedError the intradayExpectedError to set
	 */
	public void setIntradayExpectedError(BigDecimal intradayExpectedError) {
		this.intradayExpectedError = intradayExpectedError;
	}

	/**
	 * @return the intradayRiskLevel
	 */
	public String getIntradayRiskLevel() {
		return intradayRiskLevel;
	}

	/**
	 * @param intradayRiskLevel the intradayRiskLevel to set
	 */
	public void setIntradayRiskLevel(String intradayRiskLevel) {
		this.intradayRiskLevel = intradayRiskLevel;
	}

	/**
	 * @return the intradayTrend
	 */
	public String getIntradayTrend() {
		return intradayTrend;
	}

	/**
	 * @param intradayTrend the intradayTrend to set
	 */
	public void setIntradayTrend(String intradayTrend) {
		this.intradayTrend = intradayTrend;
	}

	/**
	 * @return the intradayMomentum
	 */
	public BigDecimal getIntradayMomentum() {
		return intradayMomentum;
	}

	/**
	 * @param intradayMomentum the intradayMomentum to set
	 */
	public void setIntradayMomentum(BigDecimal intradayMomentum) {
		this.intradayMomentum = intradayMomentum;
	}

	/**
	 * @return the intradayVolatility
	 */
	public BigDecimal getIntradayVolatility() {
		return intradayVolatility;
	}

	/**
	 * @param intradayVolatility the intradayVolatility to set
	 */
	public void setIntradayVolatility(BigDecimal intradayVolatility) {
		this.intradayVolatility = intradayVolatility;
	}

	/**
	 * @return the intradayModelAgreement
	 */
	public BigDecimal getIntradayModelAgreement() {
		return intradayModelAgreement;
	}

	/**
	 * @param intradayModelAgreement the intradayModelAgreement to set
	 */
	public void setIntradayModelAgreement(BigDecimal intradayModelAgreement) {
		this.intradayModelAgreement = intradayModelAgreement;
	}

	/**
	 * @return the intradayPredictionQuality
	 */
	public String getIntradayPredictionQuality() {
		return intradayPredictionQuality;
	}

	/**
	 * @param intradayPredictionQuality the intradayPredictionQuality to set
	 */
	public void setIntradayPredictionQuality(String intradayPredictionQuality) {
		this.intradayPredictionQuality = intradayPredictionQuality;
	}

	/**
	 * @return the intradaySignal
	 */
	public String getIntradaySignal() {
		return intradaySignal;
	}

	/**
	 * @param intradaySignal the intradaySignal to set
	 */
	public void setIntradaySignal(String intradaySignal) {
		this.intradaySignal = intradaySignal;
	}

	/**
	 * @return the intradaySignalStrength
	 */
	public BigDecimal getIntradaySignalStrength() {
		return intradaySignalStrength;
	}

	/**
	 * @param intradaySignalStrength the intradaySignalStrength to set
	 */
	public void setIntradaySignalStrength(BigDecimal intradaySignalStrength) {
		this.intradaySignalStrength = intradaySignalStrength;
	}

	/**
	 * @return the intradayBuyStrength
	 */
	public BigDecimal getIntradayBuyStrength() {
		return intradayBuyStrength;
	}

	/**
	 * @param intradayBuyStrength the intradayBuyStrength to set
	 */
	public void setIntradayBuyStrength(BigDecimal intradayBuyStrength) {
		this.intradayBuyStrength = intradayBuyStrength;
	}

	/**
	 * @return the intradaySellStrength
	 */
	public BigDecimal getIntradaySellStrength() {
		return intradaySellStrength;
	}

	/**
	 * @param intradaySellStrength the intradaySellStrength to set
	 */
	public void setIntradaySellStrength(BigDecimal intradaySellStrength) {
		this.intradaySellStrength = intradaySellStrength;
	}
	
	
	
	
	//========================= new ml logic ====================== 
	
	
    
    
}
