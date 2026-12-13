package com.stockexa.repository;



import com.stockexa.entity.InstrumentMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InstrumentMasterRepository extends JpaRepository<InstrumentMaster, String> {

    List<InstrumentMaster> findTop20ByTradingSymbolContainingIgnoreCaseOrNameContainingIgnoreCase(
            String tradingSymbol, String name);
}