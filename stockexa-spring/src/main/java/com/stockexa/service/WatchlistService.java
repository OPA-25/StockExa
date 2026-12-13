

//
//package com.stockexa.service;
//
//import com.stockexa.entity.WatchlistItem;
//import com.stockexa.repository.StockDashboardRepository;
//import com.stockexa.repository.WatchlistRepository;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.Optional;
//
//@Service
//public class WatchlistService {
//
//    private final WatchlistRepository repository;
//    private final StockDashboardRepository stockDashboardRepository;
//
//    public WatchlistService(WatchlistRepository repository,
//                             StockDashboardRepository stockDashboardRepository) {
//        this.repository = repository;
//        this.stockDashboardRepository = stockDashboardRepository;
//    }
//
//    public List<WatchlistItem> getAll() {
//        return repository.findAll();
//    }
//
//    @Transactional
//    public WatchlistItem add(String token, String tradingSymbol, String name) {
//        return repository.findByToken(token).orElseGet(() -> {
//            WatchlistItem item = new WatchlistItem();
//            item.setToken(token);
//            item.setTradingSymbol(tradingSymbol);
//            item.setName(name);
//            item.setAddedAt(LocalDateTime.now());
//            return repository.save(item);
//        });
//    }
//
//    @Transactional
//    public void remove(String token) {
//        // Look up the trading symbol first, since stock_dashboard is keyed by
//        // nseCode (trading symbol), not by the watchlist's token.
//        Optional<WatchlistItem> item = repository.findByToken(token);
//
//        if (item.isPresent()) {
//            String tradingSymbol = item.get().getTradingSymbol();
//            stockDashboardRepository.deleteById(tradingSymbol);
//        }
//
//        repository.deleteByToken(token);
//    }
//}


//
//package com.stockexa.service;
//
//import com.stockexa.entity.WatchlistItem;
//import com.stockexa.repository.StockDashboardRepository;
//import com.stockexa.repository.WatchlistRepository;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.Optional;
//
//@Service
//public class WatchlistService {
//
//    private final WatchlistRepository repository;
//    private final StockDashboardRepository stockDashboardRepository;
//    private final HistoricalDataService historicalDataService;
//
//    public WatchlistService(WatchlistRepository repository,
//                             StockDashboardRepository stockDashboardRepository,
//                             HistoricalDataService historicalDataService) {
//        this.repository = repository;
//        this.stockDashboardRepository = stockDashboardRepository;
//        this.historicalDataService = historicalDataService;
//    }
//
//    public List<WatchlistItem> getAll() {
//        return repository.findAll();
//    }
//
//    @Transactional
//    public WatchlistItem add(String token, String tradingSymbol, String name) {
//        Optional<WatchlistItem> existing = repository.findByToken(token);
//        if (existing.isPresent()) {
//            return existing.get();
//        }
//
//        WatchlistItem item = new WatchlistItem();
//        item.setToken(token);
//        item.setTradingSymbol(tradingSymbol);
//        item.setName(name);
//        item.setAddedAt(LocalDateTime.now());
//        WatchlistItem saved = repository.save(item);
//
//        // Immediately fetch historical candles for this one stock so it
//        // doesn't sit invisible on the dashboard (indicators skip any stock
//        // with <20 stored candles) until the next scheduled/manual refresh.
//        String result = historicalDataService.fetchHistoricalForSingleStock(saved);
//        System.out.println("[WatchlistService] " + result);
//
//        return saved;
//    }
//
//    @Transactional
//    public void remove(String token) {
//        Optional<WatchlistItem> item = repository.findByToken(token);
//
//        if (item.isPresent()) {
//            String tradingSymbol = item.get().getTradingSymbol();
//            stockDashboardRepository.deleteById(tradingSymbol);
//        }
//
//        repository.deleteByToken(token);
//    }
//}







package com.stockexa.service;

import com.stockexa.entity.WatchlistItem;
import com.stockexa.repository.StockDashboardRepository;
import com.stockexa.repository.WatchlistRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class WatchlistService {

    private final WatchlistRepository repository;
    private final StockDashboardRepository stockDashboardRepository;
    private final HistoricalDataService historicalDataService;

    public WatchlistService(WatchlistRepository repository,
                             StockDashboardRepository stockDashboardRepository,
                             HistoricalDataService historicalDataService) {
        this.repository = repository;
        this.stockDashboardRepository = stockDashboardRepository;
        this.historicalDataService = historicalDataService;
    }

    public List<WatchlistItem> getAll() {
        return repository.findAll();
    }

    public WatchlistItem add(String token, String tradingSymbol, String name) {
        // Save item in its own dedicated transaction
        WatchlistItem saved = saveWatchlistItem(token, tradingSymbol, name);

        // Fetch historical data asynchronously / outside transaction boundaries
        if (saved != null) {
            try {
                String result = historicalDataService.fetchHistoricalForSingleStock(saved);
                System.out.println("[WatchlistService] " + result);
            } catch (Exception e) {
                System.err.println("[WatchlistService] Failed to auto-fetch historical data for " 
                        + tradingSymbol + ": " + e.getMessage());
            }
        }

        return saved;
    }

    @Transactional
    public WatchlistItem saveWatchlistItem(String token, String tradingSymbol, String name) {
        Optional<WatchlistItem> existing = repository.findByToken(token);
        if (existing.isPresent()) {
            return existing.get();
        }

        WatchlistItem item = new WatchlistItem();
        item.setToken(token);
        item.setTradingSymbol(tradingSymbol);
        item.setName(name);
        item.setAddedAt(LocalDateTime.now());
        return repository.save(item);
    }

    @Transactional
    public void remove(String token) {
        Optional<WatchlistItem> item = repository.findByToken(token);

        if (item.isPresent()) {
            String tradingSymbol = item.get().getTradingSymbol();
            stockDashboardRepository.deleteById(tradingSymbol);
        }

        repository.deleteByToken(token);
    }
}