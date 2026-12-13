//package com.stockexa.repository;
//
//
//
//import com.stockexa.entity.StockDashboard;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.stereotype.Repository;
//
//@Repository
//public interface StockDashboardRepository extends JpaRepository<StockDashboard, String> {
//}


package com.stockexa.repository;

import com.stockexa.entity.StockDashboard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StockDashboardRepository extends JpaRepository<StockDashboard, String> {

    // Resolves the findByNseCode error
    Optional<StockDashboard> findByNseCode(String nseCode);
    
}