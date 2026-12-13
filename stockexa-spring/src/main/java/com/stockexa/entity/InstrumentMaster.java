package com.stockexa.entity;



import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "instrument_master")
public class InstrumentMaster {

    @Id
    private String token;

    private String symbol;

    @Column(name = "trading_symbol")
    private String tradingSymbol;

    private String name;

    private String exchange;

    @Column(name = "instrument_type")
    private String instrumentType;

    @Column(name = "lot_size")
    private Integer lotSize;

    @Column(name = "tick_size")
    private BigDecimal tickSize;

    private String expiry;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }

    public String getTradingSymbol() { return tradingSymbol; }
    public void setTradingSymbol(String tradingSymbol) { this.tradingSymbol = tradingSymbol; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getExchange() { return exchange; }
    public void setExchange(String exchange) { this.exchange = exchange; }

    public String getInstrumentType() { return instrumentType; }
    public void setInstrumentType(String instrumentType) { this.instrumentType = instrumentType; }

    public Integer getLotSize() { return lotSize; }
    public void setLotSize(Integer lotSize) { this.lotSize = lotSize; }

    public BigDecimal getTickSize() { return tickSize; }
    public void setTickSize(BigDecimal tickSize) { this.tickSize = tickSize; }

    public String getExpiry() { return expiry; }
    public void setExpiry(String expiry) { this.expiry = expiry; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
