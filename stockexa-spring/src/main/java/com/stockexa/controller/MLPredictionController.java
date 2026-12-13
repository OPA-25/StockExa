package com.stockexa.controller;



import com.stockexa.service.MLPredictionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ml")
@CrossOrigin(origins = "http://localhost:3000")
public class MLPredictionController {

    private final MLPredictionService mlPredictionService;

    public MLPredictionController(MLPredictionService mlPredictionService) {
        this.mlPredictionService = mlPredictionService;
    }

    @PostMapping("/train")
    public ResponseEntity<String> train() {
        return ResponseEntity.ok(mlPredictionService.trainModel());
    }

    @PostMapping("/predict")
    public ResponseEntity<String> predict() {
        return ResponseEntity.ok(mlPredictionService.recalculatePredictions());
    }
}
