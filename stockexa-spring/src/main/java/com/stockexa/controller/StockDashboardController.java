//package com.stockexa.controller;
//
//import com.stockexa.entity.StockDashboard;
//import com.stockexa.service.StockDashboardService;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/dashboard")
//@CrossOrigin(origins = "http://localhost:3000")
//public class StockDashboardController {
//
//    private final StockDashboardService service;
//
//    public StockDashboardController(StockDashboardService service) {
//        this.service = service;
//    }
//
//    @GetMapping
//    public ResponseEntity<List<StockDashboard>> getAll() {
//        return ResponseEntity.ok(service.getAllStocks());
//    }
//
//    @GetMapping("/{nseCode}")
//    public ResponseEntity<StockDashboard> getOne(@PathVariable String nseCode) {
//        return service.getStockByNseCode(nseCode)
//                .map(ResponseEntity::ok)
//                .orElse(ResponseEntity.notFound().build());
//    }
//}







package com.stockexa.controller;

import com.stockexa.entity.StockDashboard;
import com.stockexa.service.NewsPredictionService;
import com.stockexa.service.PredictionService;
import com.stockexa.service.StockDashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "http://localhost:3000")
public class StockDashboardController {

    private final StockDashboardService stockDashboardService;
    private final PredictionService predictionService;
    private final NewsPredictionService newsPredictionService;

    // Inject all services handling dashboard actions
    public StockDashboardController(StockDashboardService stockDashboardService,
                                    PredictionService predictionService,
                                    NewsPredictionService newsPredictionService) {
        this.stockDashboardService = stockDashboardService;
        this.predictionService = predictionService;
        this.newsPredictionService = newsPredictionService;
    }

    /**
     * Get all stocks for the dashboard table
     */
    @GetMapping
    public ResponseEntity<List<StockDashboard>> getAll() {
        return ResponseEntity.ok(stockDashboardService.getAllStocks());
    }

    /**
     * Get single stock details by NSE Code
     */
    @GetMapping("/{nseCode}")
    public ResponseEntity<StockDashboard> getOne(@PathVariable String nseCode) {
        return stockDashboardService.getStockByNseCode(nseCode)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Endpoint for "Refresh News Sentiment" button on frontend
     */
    @PostMapping("/refresh-news")
    public ResponseEntity<String> refreshNewsSentiment() {
        String result = newsPredictionService.refreshAllNewsSentiment();
        return ResponseEntity.ok(result);
    }

    /**
     * Endpoint for "Recalculate Indicators" or general refresh
     */
    @PostMapping("/recalculate-predictions")
    public ResponseEntity<String> recalculatePredictions() {
        String result = predictionService.recalculateAllPredictions();
        return ResponseEntity.ok(result);
    }
}