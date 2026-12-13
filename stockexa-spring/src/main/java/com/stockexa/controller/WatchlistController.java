package com.stockexa.controller;



import com.stockexa.entity.WatchlistItem;
import com.stockexa.service.WatchlistService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/watchlist")
@CrossOrigin(origins = "http://localhost:3000")
public class WatchlistController {

    private final WatchlistService service;

    public WatchlistController(WatchlistService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<WatchlistItem>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @PostMapping
    public ResponseEntity<WatchlistItem> add(@RequestBody Map<String, String> body) {
        WatchlistItem item = service.add(body.get("token"), body.get("tradingSymbol"), body.get("name"));
        return ResponseEntity.ok(item);
    }

    @DeleteMapping("/{token}")
    public ResponseEntity<Void> remove(@PathVariable String token) {
        service.remove(token);
        return ResponseEntity.noContent().build();
    }
}
