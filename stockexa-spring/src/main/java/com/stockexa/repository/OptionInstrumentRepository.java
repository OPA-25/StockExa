package com.stockexa.repository;



import com.stockexa.entity.OptionInstrument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OptionInstrumentRepository extends JpaRepository<OptionInstrument, String> {

    List<OptionInstrument> findByUnderlyingAndOptionTypeOrderByExpiryAsc(String underlying, String optionType);
}
