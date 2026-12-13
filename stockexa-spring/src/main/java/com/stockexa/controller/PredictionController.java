package com.stockexa.controller;



import com.stockexa.service.PredictionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/predictions")
@CrossOrigin(origins = "http://localhost:3000")
public class PredictionController {

    private final PredictionService predictionService;

    public PredictionController(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @PostMapping("/recalculate")
    public ResponseEntity<String> recalculate() {
        return ResponseEntity.ok(predictionService.recalculateAllPredictions());
    }
}
