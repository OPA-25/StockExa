package com.stockexa.entity;



import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "option_instrument")
public class OptionInstrument {

    @Id
    private String token;

    private String underlying;

    @Column(name = "trading_symbol")
    private String tradingSymbol;

    @Column(name = "strike_price")
    private BigDecimal strikePrice;

    @Column(name = "option_type")
    private String optionType;

    private String expiry;

    @Column(name = "lot_size")
    private Integer lotSize;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getUnderlying() { return underlying; }
    public void setUnderlying(String underlying) { this.underlying = underlying; }

    public String getTradingSymbol() { return tradingSymbol; }
    public void setTradingSymbol(String tradingSymbol) { this.tradingSymbol = tradingSymbol; }

    public BigDecimal getStrikePrice() { return strikePrice; }
    public void setStrikePrice(BigDecimal strikePrice) { this.strikePrice = strikePrice; }

    public String getOptionType() { return optionType; }
    public void setOptionType(String optionType) { this.optionType = optionType; }

    public String getExpiry() { return expiry; }
    public void setExpiry(String expiry) { this.expiry = expiry; }

    public Integer getLotSize() { return lotSize; }
    public void setLotSize(Integer lotSize) { this.lotSize = lotSize; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
