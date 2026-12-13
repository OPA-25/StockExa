package com.stockexa.service;



import com.stockexa.entity.HistoricalCandle;
import com.stockexa.entity.StockDashboard;
import com.stockexa.entity.WatchlistItem;
import com.stockexa.repository.HistoricalCandleRepository;
import com.stockexa.repository.StockDashboardRepository;
import com.stockexa.repository.WatchlistRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TechnicalIndicatorService {

    private final WatchlistRepository watchlistRepository;
    private final HistoricalCandleRepository candleRepository;
    private final StockDashboardRepository stockDashboardRepository;

    public TechnicalIndicatorService(WatchlistRepository watchlistRepository,
                                      HistoricalCandleRepository candleRepository,
                                      StockDashboardRepository stockDashboardRepository) {
        this.watchlistRepository = watchlistRepository;
        this.candleRepository = candleRepository;
        this.stockDashboardRepository = stockDashboardRepository;
    }

    @Transactional
    public String recalculateAllIndicators() {
        List<WatchlistItem> watchlist = watchlistRepository.findAll();
        int updated = 0;

        for (WatchlistItem item : watchlist) {
            List<HistoricalCandle> candles = candleRepository.findByTokenOrderByCandleDateAsc(item.getToken());
            if (candles.size() < 20) continue; // not enough data yet for meaningful SMA20

            StockDashboard stock = stockDashboardRepository.findById(item.getTradingSymbol())
                    .orElse(new StockDashboard());

            stock.setNseCode(item.getTradingSymbol());
            stock.setCompanyName(item.getName());

            BigDecimal sma20 = simpleMovingAverage(candles, 20);
            stock.setSma20(sma20);

            if (candles.size() >= 50) {
                stock.setSma50(simpleMovingAverage(candles, 50));
            }

            BigDecimal rsi14 = calculateRSI(candles, 14);
            if (rsi14 != null) {
                stock.setRsi14(rsi14);
                stock.setRsiSignal(rsiSignal(rsi14));
            }

            BigDecimal atr14 = calculateATR(candles, 14);
            if (atr14 != null) {
                stock.setAtr14(atr14);
            }

            BigDecimal[] high52wLow52w = fiftyTwoWeekHighLow(candles);
            stock.setWeek52High(high52wLow52w[0]);
            stock.setWeek52Low(high52wLow52w[1]);

            if (stock.getCmp() != null && high52wLow52w[0].compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal pctFromHigh = stock.getCmp().subtract(high52wLow52w[0])
                        .divide(high52wLow52w[0], 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                stock.setPctFrom52wHigh(pctFromHigh.setScale(2, RoundingMode.HALF_UP));
            }

            if (stock.getSma50() != null) {
                stock.setTrendSignal(sma20.compareTo(stock.getSma50()) > 0 ? "Bullish" : "Bearish");
            }

            stock.setUpdatedAt(LocalDateTime.now());
            stockDashboardRepository.save(stock);
            updated++;
        }

        return "Indicators recalculated for " + updated + " stock(s).";
    }

    private BigDecimal simpleMovingAverage(List<HistoricalCandle> candles, int period) {
        List<HistoricalCandle> recent = candles.subList(candles.size() - period, candles.size());
        BigDecimal sum = BigDecimal.ZERO;
        for (HistoricalCandle c : recent) {
            sum = sum.add(c.getClosePrice());
        }
        return sum.divide(BigDecimal.valueOf(period), 2, RoundingMode.HALF_UP);
    }

    /** Wilder's RSI - the standard method used by most trading platforms. */
    private BigDecimal calculateRSI(List<HistoricalCandle> candles, int period) {
        if (candles.size() < period + 1) return null;

        List<HistoricalCandle> relevant = candles.subList(candles.size() - (period + 1), candles.size());

        BigDecimal gainSum = BigDecimal.ZERO;
        BigDecimal lossSum = BigDecimal.ZERO;

        for (int i = 1; i < relevant.size(); i++) {
            BigDecimal change = relevant.get(i).getClosePrice().subtract(relevant.get(i - 1).getClosePrice());
            if (change.compareTo(BigDecimal.ZERO) > 0) {
                gainSum = gainSum.add(change);
            } else {
                lossSum = lossSum.add(change.abs());
            }
        }

        BigDecimal avgGain = gainSum.divide(BigDecimal.valueOf(period), 6, RoundingMode.HALF_UP);
        BigDecimal avgLoss = lossSum.divide(BigDecimal.valueOf(period), 6, RoundingMode.HALF_UP);

        if (avgLoss.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.valueOf(100); // no losses at all = maxed out RSI
        }

        BigDecimal rs = avgGain.divide(avgLoss, 6, RoundingMode.HALF_UP);
        BigDecimal rsi = BigDecimal.valueOf(100)
                .subtract(BigDecimal.valueOf(100).divide(BigDecimal.ONE.add(rs), 6, RoundingMode.HALF_UP));

        return rsi.setScale(2, RoundingMode.HALF_UP);
    }

    /** Average True Range - measures volatility, not direction. */
    private BigDecimal calculateATR(List<HistoricalCandle> candles, int period) {
        if (candles.size() < period + 1) return null;

        List<HistoricalCandle> relevant = candles.subList(candles.size() - (period + 1), candles.size());
        BigDecimal trueRangeSum = BigDecimal.ZERO;

        for (int i = 1; i < relevant.size(); i++) {
            HistoricalCandle curr = relevant.get(i);
            HistoricalCandle prev = relevant.get(i - 1);

            BigDecimal highLow = curr.getHighPrice().subtract(curr.getLowPrice());
            BigDecimal highPrevClose = curr.getHighPrice().subtract(prev.getClosePrice()).abs();
            BigDecimal lowPrevClose = curr.getLowPrice().subtract(prev.getClosePrice()).abs();

            BigDecimal trueRange = highLow.max(highPrevClose).max(lowPrevClose);
            trueRangeSum = trueRangeSum.add(trueRange);
        }

        return trueRangeSum.divide(BigDecimal.valueOf(period), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal[] fiftyTwoWeekHighLow(List<HistoricalCandle> candles) {
        int lookback = Math.min(candles.size(), 252); // ~252 trading days in a year
        List<HistoricalCandle> recent = candles.subList(candles.size() - lookback, candles.size());

        BigDecimal high = recent.get(0).getHighPrice();
        BigDecimal low = recent.get(0).getLowPrice();

        for (HistoricalCandle c : recent) {
            if (c.getHighPrice().compareTo(high) > 0) high = c.getHighPrice();
            if (c.getLowPrice().compareTo(low) < 0) low = c.getLowPrice();
        }

        return new BigDecimal[]{high, low};
    }

    private String rsiSignal(BigDecimal rsi) {
        double value = rsi.doubleValue();
        if (value >= 70) return "Overbought";
        if (value <= 30) return "Oversold";
        return "Neutral";
    }
}
