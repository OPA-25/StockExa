package com.stockexa.scheduler;



import com.stockexa.service.HistoricalDataService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class HistoricalDataScheduler {

    private final HistoricalDataService historicalDataService;

    public HistoricalDataScheduler(HistoricalDataService historicalDataService) {
        this.historicalDataService = historicalDataService;
    }

    // Runs once a day at 8:00 AM IST, Mon-Fri — before market opens at 9:15 AM,
    // so fresh candles are ready before trading starts. Skips weekends since
    // there's no new trading data to fetch anyway.
    @Scheduled(cron = "0 0 8 * * MON-FRI", zone = "Asia/Kolkata")
    public void scheduledHistoricalRefresh() {
        String result = historicalDataService.refreshAllHistoricalData();
        System.out.println("[HistoricalDataScheduler] " + result);
    }
}