package com.stockexa.scheduler;



import com.stockexa.service.OptionInstrumentService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OptionMasterScheduler {

    private final OptionInstrumentService optionInstrumentService;

    public OptionMasterScheduler(OptionInstrumentService optionInstrumentService) {
        this.optionInstrumentService = optionInstrumentService;
    }

    // Runs once a day at 7:45 AM IST, Mon-Fri — 15 min after the equity
    // instrument refresh, to avoid both large downloads hitting at once.
    @Scheduled(cron = "0 45 7 * * MON-FRI", zone = "Asia/Kolkata")
    public void scheduledRefresh() {
        try {
            int count = optionInstrumentService.refreshOptionMasterList();
            System.out.println("[OptionMasterScheduler] Loaded " + count + " option contracts");
        } catch (Exception e) {
            System.out.println("[OptionMasterScheduler] Failed: " + e.getMessage());
        }
    }
}
