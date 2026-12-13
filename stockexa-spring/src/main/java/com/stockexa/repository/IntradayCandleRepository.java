package com.stockexa.repository;


import com.stockexa.entity.IntradayCandle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IntradayCandleRepository extends JpaRepository<IntradayCandle, Long> {

    List<IntradayCandle> findByTokenOrderByCandleTimestampAsc(String token);

    @Modifying
    @Query("DELETE FROM IntradayCandle c WHERE c.token = :token")
    void deleteByToken(String token);
}
