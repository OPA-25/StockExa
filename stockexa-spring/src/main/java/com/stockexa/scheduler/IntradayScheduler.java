package com.stockexa.scheduler;



import com.stockexa.service.IntradayDataService;
import com.stockexa.service.IntradayPredictionService;
import com.stockexa.util.MarketHoursUtil;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class IntradayScheduler {

    private final IntradayDataService intradayDataService;
    private final IntradayPredictionService intradayPredictionService;

    public IntradayScheduler(IntradayDataService intradayDataService,
                              IntradayPredictionService intradayPredictionService) {
        this.intradayDataService = intradayDataService;
        this.intradayPredictionService = intradayPredictionService;
    }

    // Runs every 5 minutes, but only actually does work during market hours —
    // matches your request exactly. Fetch -> retrain -> predict each cycle;
    // with only ~750 rows per stock, retraining is fast enough to do every time.
    @Scheduled(fixedRate = 300000)
    public void scheduledRefresh() {
        if (!MarketHoursUtil.isMarketOpen()) {
            System.out.println("[IntradayScheduler] Market closed — skipping intraday prediction cycle.");
            return;
        }

        String fetchResult = intradayDataService.refreshAllIntradayData();
        System.out.println("[IntradayScheduler] " + fetchResult);

        String trainResult = intradayPredictionService.trainModel();
        System.out.println("[IntradayScheduler] " + trainResult);

        String predictResult = intradayPredictionService.recalculatePredictions();
        System.out.println("[IntradayScheduler] " + predictResult);
    }
}