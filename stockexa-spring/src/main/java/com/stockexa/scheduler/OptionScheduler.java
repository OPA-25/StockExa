package com.stockexa.scheduler;



import com.stockexa.service.OptionAnalysisService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OptionScheduler {

    private final OptionAnalysisService optionAnalysisService;

    public OptionScheduler(OptionAnalysisService optionAnalysisService) {
        this.optionAnalysisService = optionAnalysisService;
    }

    // Runs every 30s — slightly slower than price/indicator/prediction schedulers
    // since this makes an extra Angel One API call per stock (fetching option
    // premium), so we don't want to hammer the quote endpoint too aggressively.
    @Scheduled(fixedRate = 30000)
    public void scheduledRecalculate() {
        String result = optionAnalysisService.recalculateAllOptionAnalysis();
        System.out.println("[OptionScheduler] " + result);
    }
}
