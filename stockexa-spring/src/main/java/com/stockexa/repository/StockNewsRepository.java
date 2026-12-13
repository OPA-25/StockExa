package com.stockexa.repository;



import com.stockexa.entity.StockNews;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockNewsRepository extends JpaRepository<StockNews, Long> {

    List<StockNews> findByTradingSymbolOrderByFetchedAtDesc(String tradingSymbol);

    @Modifying
    @Query("DELETE FROM StockNews n WHERE n.tradingSymbol = :tradingSymbol")
    void deleteByTradingSymbol(String tradingSymbol);
}
