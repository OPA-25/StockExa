package com.stockexa.controller;



import com.stockexa.service.LivePriceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/live-price")
@CrossOrigin(origins = "http://localhost:3000")
public class LivePriceController {

    private final LivePriceService livePriceService;

    public LivePriceController(LivePriceService livePriceService) {
        this.livePriceService = livePriceService;
    }

    @PostMapping("/refresh")
    public ResponseEntity<String> refresh() {
        return ResponseEntity.ok(livePriceService.refreshLivePrices());
    }
}
