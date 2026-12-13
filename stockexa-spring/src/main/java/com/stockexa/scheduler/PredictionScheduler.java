package com.stockexa.scheduler;



import com.stockexa.service.PredictionService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PredictionScheduler {

    private final PredictionService predictionService;

    public PredictionScheduler(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    // Runs every 20s, same cadence as IndicatorScheduler — predictions
    // depend on RSI/Trend being freshly calculated first.
    @Scheduled(fixedRate = 20000)
    public void scheduledRecalculate() {
        String result = predictionService.recalculateAllPredictions();
        System.out.println("[PredictionScheduler] " + result);
    }
}
