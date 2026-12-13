//package com.stockexa.scheduler;
//
//
//
//import com.stockexa.service.LivePriceService;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//
//@Component
//public class LivePriceScheduler {
//
//    private final LivePriceService livePriceService;
//
//    public LivePriceScheduler(LivePriceService livePriceService) {
//        this.livePriceService = livePriceService;
//    }
//
//    @Scheduled(fixedRate = 15000) // every 15 seconds
//    public void scheduledRefresh() {
//        String result = livePriceService.refreshLivePrices();
//        System.out.println("[LivePriceScheduler] " + result);
//    }
//}


package com.stockexa.scheduler;

import com.stockexa.service.LivePriceService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class LivePriceScheduler {

    private final LivePriceService livePriceService;

    public LivePriceScheduler(LivePriceService livePriceService) {
        this.livePriceService = livePriceService;
    }

    @Scheduled(fixedRate = 8000) // under 10 seconds, as requested
    public void scheduledRefresh() {
        String result = livePriceService.refreshLivePrices();
        System.out.println("[LivePriceScheduler] " + result);
    }
}