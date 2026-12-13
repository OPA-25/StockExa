package com.stockexa.scheduler;



import com.stockexa.service.MLPredictionService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class MLPredictionScheduler {

    private final MLPredictionService mlPredictionService;

    public MLPredictionScheduler(MLPredictionService mlPredictionService) {
        this.mlPredictionService = mlPredictionService;
    }

    // Retrain once daily at 8:15 AM IST (after historical data refresh at 8:00 AM)
    @Scheduled(cron = "0 15 8 * * MON-FRI", zone = "Asia/Kolkata")
    public void scheduledTrain() {
        System.out.println("[MLPredictionScheduler] " + mlPredictionService.trainModel());
    }

    // Predict every 5 minutes during the day
    @Scheduled(fixedRate = 300000)
    public void scheduledPredict() {
        System.out.println("[MLPredictionScheduler] " + mlPredictionService.recalculatePredictions());
    }
}
