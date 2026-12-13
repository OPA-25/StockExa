package com.stockexa.controller;



import com.stockexa.service.IntradayDataService;
import com.stockexa.service.IntradayPredictionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/intraday")
@CrossOrigin(origins = "http://localhost:3000")
public class IntradayController {

    private final IntradayDataService intradayDataService;
    private final IntradayPredictionService intradayPredictionService;

    public IntradayController(IntradayDataService intradayDataService,
                               IntradayPredictionService intradayPredictionService) {
        this.intradayDataService = intradayDataService;
        this.intradayPredictionService = intradayPredictionService;
    }

    @PostMapping("/fetch")
    public ResponseEntity<String> fetch() {
        return ResponseEntity.ok(intradayDataService.refreshAllIntradayData());
    }

    @PostMapping("/train")
    public ResponseEntity<String> train() {
        return ResponseEntity.ok(intradayPredictionService.trainModel());
    }

    @PostMapping("/predict")
    public ResponseEntity<String> predict() {
        return ResponseEntity.ok(intradayPredictionService.recalculatePredictions());
    }
}
