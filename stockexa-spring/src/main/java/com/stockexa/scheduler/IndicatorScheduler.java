package com.stockexa.scheduler;



import com.stockexa.service.TechnicalIndicatorService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class IndicatorScheduler {

    private final TechnicalIndicatorService technicalIndicatorService;

    public IndicatorScheduler(TechnicalIndicatorService technicalIndicatorService) {
        this.technicalIndicatorService = technicalIndicatorService;
    }

    // Recalculates SMA/RSI/ATR/52W every 20 seconds — cheap since it only reads
    // from our own DB (historical_candle + stock_dashboard), no external API calls.
    // Runs slightly after the live price refresh (which is every 15s) so RSI/trend
    // reflect the latest CMP.
    @Scheduled(fixedRate = 20000)
    public void scheduledRecalculate() {
        String result = technicalIndicatorService.recalculateAllIndicators();
        System.out.println("[IndicatorScheduler] " + result);
    }
}
