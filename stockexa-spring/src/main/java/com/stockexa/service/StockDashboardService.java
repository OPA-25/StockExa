//package com.stockexa.service;
//
//import com.stockexa.entity.StockDashboard;
//import com.stockexa.repository.StockDashboardRepository;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//import java.util.Optional;
//
//@Service
//public class StockDashboardService {
//
//    private final StockDashboardRepository repository;
//
//    public StockDashboardService(StockDashboardRepository repository) {
//        this.repository = repository;
//    }
//
//    public List<StockDashboard> getAllStocks() {
//        return repository.findAll();
//    }
//
//    public Optional<StockDashboard> getStockByNseCode(String nseCode) {
//        return repository.findById(nseCode);
//    }
//
//    public StockDashboard saveOrUpdate(StockDashboard stock) {
//        return repository.save(stock);
//    }
//}




package com.stockexa.service;

import com.stockexa.entity.StockDashboard;
import com.stockexa.repository.StockDashboardRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StockDashboardService {

    private final StockDashboardRepository repository;

    public StockDashboardService(StockDashboardRepository repository) {
        this.repository = repository;
    }

    public List<StockDashboard> getAllStocks() {
        return repository.findAll();
    }

    public Optional<StockDashboard> getStockByNseCode(String nseCode) {
        return repository.findById(nseCode);
    }

    public StockDashboard saveOrUpdate(StockDashboard stock) {
        return repository.save(stock);
    }

    /**
     * Helper to prepare prediction URL params based on stock's assigned trade type
     */
    public String buildMlPredictionUrl(String baseUrl, StockDashboard stock) {
        String tradeType = (stock.getTradeType() != null) ? stock.getTradeType().toLowerCase() : "delivery";
        return baseUrl + "?trade_type=" + tradeType;
    }
}