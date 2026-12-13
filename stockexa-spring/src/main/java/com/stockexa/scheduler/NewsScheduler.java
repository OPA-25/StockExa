package com.stockexa.scheduler;


import com.stockexa.service.NewsPredictionService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class NewsScheduler {

    private final NewsPredictionService newsPredictionService;

    public NewsScheduler(NewsPredictionService newsPredictionService) {
        this.newsPredictionService = newsPredictionService;
    }

    // Every 4 hours — deliberately conservative to stay well within
    // NewsAPI's free-tier 100 requests/day limit across your watchlist.
    @Scheduled(fixedRate = 14400000)
    public void scheduledRefresh() {
        String result = newsPredictionService.refreshAllNewsSentiment();
        System.out.println("[NewsScheduler] " + result);
    }
}
