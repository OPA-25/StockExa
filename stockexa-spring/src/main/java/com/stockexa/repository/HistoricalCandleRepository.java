//package com.stockexa.repository;
//
//
//
//import com.stockexa.entity.HistoricalCandle;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Modifying;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.stereotype.Repository;
//
//import java.util.List;
//
//@Repository
//public interface HistoricalCandleRepository extends JpaRepository<HistoricalCandle, Long> {
//
//    List<HistoricalCandle> findByTokenOrderByCandleDateAsc(String token);
//
//    @Modifying
//    @Query("DELETE FROM HistoricalCandle h WHERE h.token = :token")
//    void deleteByToken(String token);
//}


package com.stockexa.repository;

import com.stockexa.entity.HistoricalCandle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface HistoricalCandleRepository extends JpaRepository<HistoricalCandle, Long> {

    List<HistoricalCandle> findByTokenOrderByCandleDateAsc(String token);

    @Transactional
    @Modifying
    @Query("DELETE FROM HistoricalCandle h WHERE h.token = :token")
    void deleteByToken(@Param("token") String token);
}