package com.stockexa.service;



import com.stockexa.entity.IntradayCandle;
import com.stockexa.entity.WatchlistItem;
import com.stockexa.repository.IntradayCandleRepository;
import org.json.JSONArray;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class IntradayCandlePersistenceService {

    private final IntradayCandleRepository candleRepository;

    public IntradayCandlePersistenceService(IntradayCandleRepository candleRepository) {
        this.candleRepository = candleRepository;
    }

    /** Deletes old candles and stores fresh ones for ONE stock, in its own
     *  proper transaction. Must be a public method on a separate Spring
     *  bean — @Transactional on a private method (or a method called via
     *  "this." from inside the same class) is silently ignored, since
     *  Spring's transaction proxy can only intercept calls that come from
     *  outside the bean. That was the bug: deleteByToken (a @Modifying
     *  query) requires a real transaction, which the private method never
     *  actually had. */
    @Transactional
    public int replaceCandlesForStock(WatchlistItem item, JSONArray dataArray) {
        candleRepository.deleteByToken(item.getToken());

        int stored = 0;
        for (int i = 0; i < dataArray.length(); i++) {
            JSONArray candle = dataArray.getJSONArray(i);
            String timestamp = candle.getString(0);
            LocalDateTime candleTimestamp = LocalDateTime.parse(timestamp.substring(0, 19));

            IntradayCandle entity = new IntradayCandle();
            entity.setToken(item.getToken());
            entity.setTradingSymbol(item.getTradingSymbol());
            entity.setCandleTimestamp(candleTimestamp);
            entity.setOpenPrice(BigDecimal.valueOf(candle.getDouble(1)));
            entity.setHighPrice(BigDecimal.valueOf(candle.getDouble(2)));
            entity.setLowPrice(BigDecimal.valueOf(candle.getDouble(3)));
            entity.setClosePrice(BigDecimal.valueOf(candle.getDouble(4)));
            entity.setVolume(candle.getLong(5));

            candleRepository.save(entity);
            stored++;
        }

        return stored;
    }
}
