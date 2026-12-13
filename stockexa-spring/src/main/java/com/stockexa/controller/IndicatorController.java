package com.stockexa.controller;



import com.stockexa.service.HistoricalDataService;
import com.stockexa.service.TechnicalIndicatorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/indicators")
@CrossOrigin(origins = "http://localhost:3000")
public class IndicatorController {

    private final HistoricalDataService historicalDataService;
    private final TechnicalIndicatorService technicalIndicatorService;

    public IndicatorController(HistoricalDataService historicalDataService,
                                TechnicalIndicatorService technicalIndicatorService) {
        this.historicalDataService = historicalDataService;
        this.technicalIndicatorService = technicalIndicatorService;
    }

    /** Step 1: pulls fresh historical candles from Angel One (slow, do sparingly). */
    @PostMapping("/fetch-historical")
    public ResponseEntity<String> fetchHistorical() {
        return ResponseEntity.ok(historicalDataService.refreshAllHistoricalData());
    }

    /** Step 2: recalculates SMA/RSI/ATR/52W from whatever candles are already stored (fast). */
    @PostMapping("/recalculate")
    public ResponseEntity<String> recalculate() {
        return ResponseEntity.ok(technicalIndicatorService.recalculateAllIndicators());
    }
}
