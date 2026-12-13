package com.stockexa.controller;

import com.stockexa.entity.StockNews;
import com.stockexa.repository.StockNewsRepository;
import com.stockexa.service.NewsPredictionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/news")
@CrossOrigin(origins = "http://localhost:3000")
public class NewsController {

    private final NewsPredictionService newsPredictionService;
    private final StockNewsRepository stockNewsRepository;

    public NewsController(NewsPredictionService newsPredictionService,
                           StockNewsRepository stockNewsRepository) {
        this.newsPredictionService = newsPredictionService;
        this.stockNewsRepository = stockNewsRepository;
    }

    @PostMapping("/refresh")
    public ResponseEntity<String> refresh() {
        try {
            String result = newsPredictionService.refreshAllNewsSentiment();
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            // Print the FULL stack trace to console so it's impossible to miss,
            // and also send the real message back to the browser so we don't
            // need to go hunting through console logs at all.
            e.printStackTrace();
            String errorMessage = "News refresh failed: " + e.getClass().getSimpleName() + " - " + e.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/{tradingSymbol}")
    public ResponseEntity<List<StockNews>> getHeadlines(@PathVariable String tradingSymbol) {
        try {
            return ResponseEntity.ok(stockNewsRepository.findByTradingSymbolOrderByFetchedAtDesc(tradingSymbol));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}