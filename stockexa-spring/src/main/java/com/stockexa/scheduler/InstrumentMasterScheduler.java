package com.stockexa.scheduler;



import com.stockexa.service.InstrumentMasterService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class InstrumentMasterScheduler {

    private final InstrumentMasterService instrumentMasterService;

    public InstrumentMasterScheduler(InstrumentMasterService instrumentMasterService) {
        this.instrumentMasterService = instrumentMasterService;
    }

    // Runs once a day at 7:30 AM IST, Mon-Fri — before market opens (9:15 AM)
    // and before the historical/option schedulers, so the instrument list is
    // fresh before anything else tries to use it.
    @Scheduled(cron = "0 30 7 * * MON-FRI", zone = "Asia/Kolkata")
    public void scheduledRefresh() {
        try {
            int count = instrumentMasterService.refreshMasterList();
            System.out.println("[InstrumentMasterScheduler] Loaded " + count + " instruments");
        } catch (Exception e) {
            System.out.println("[InstrumentMasterScheduler] Failed: " + e.getMessage());
        }
    }
}
