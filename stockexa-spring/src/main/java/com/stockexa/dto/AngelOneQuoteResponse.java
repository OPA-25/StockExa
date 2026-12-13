package com.stockexa.dto;



import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AngelOneQuoteResponse {

    private boolean status;
    private String message;
    private Data data;

    public boolean isStatus() { return status; }
    public void setStatus(boolean status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Data getData() { return data; }
    public void setData(Data data) { this.data = data; }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Data {
        private List<Fetched> fetched;

        public List<Fetched> getFetched() { return fetched; }
        public void setFetched(List<Fetched> fetched) { this.fetched = fetched; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Fetched {
        private String exchange;
        private String tradingSymbol;
        private String symbolToken;
        private String ltp;
        private String open;
        private String high;
        private String low;
        private String close;
        private String tradeVolume;

        public String getExchange() { return exchange; }
        public void setExchange(String exchange) { this.exchange = exchange; }

        public String getTradingSymbol() { return tradingSymbol; }
        public void setTradingSymbol(String tradingSymbol) { this.tradingSymbol = tradingSymbol; }

        public String getSymbolToken() { return symbolToken; }
        public void setSymbolToken(String symbolToken) { this.symbolToken = symbolToken; }

        public String getLtp() { return ltp; }
        public void setLtp(String ltp) { this.ltp = ltp; }

        public String getOpen() { return open; }
        public void setOpen(String open) { this.open = open; }

        public String getHigh() { return high; }
        public void setHigh(String high) { this.high = high; }

        public String getLow() { return low; }
        public void setLow(String low) { this.low = low; }

        public String getClose() { return close; }
        public void setClose(String close) { this.close = close; }

        public String getTradeVolume() { return tradeVolume; }
        public void setTradeVolume(String tradeVolume) { this.tradeVolume = tradeVolume; }
    }
}
