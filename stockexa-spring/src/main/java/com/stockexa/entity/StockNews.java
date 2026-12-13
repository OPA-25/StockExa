//package com.stockexa.entity;
//
//
//
//import jakarta.persistence.*;
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//
//@Entity
//@Table(name = "stock_news")
//public class StockNews {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @Column(name = "trading_symbol")
//    private String tradingSymbol;
//
//    @Column(length = 500)
//    private String headline;
//
//    @Column(name = "source_name")
//    private String sourceName;
//
//    @Column(length = 500)
//    private String url;
//
//    @Column(name = "published_at")
//    private LocalDateTime publishedAt;
//
//    @Column(name = "sentiment_score")
//    private BigDecimal sentimentScore;
//
//    @Column(name = "sentiment_label")
//    private String sentimentLabel;
//
//    @Column(name = "fetched_at")
//    private LocalDateTime fetchedAt;
//
//    public Long getId() { return id; }
//    public void setId(Long id) { this.id = id; }
//    public String getTradingSymbol() { return tradingSymbol; }
//    public void setTradingSymbol(String tradingSymbol) { this.tradingSymbol = tradingSymbol; }
//    public String getHeadline() { return headline; }
//    public void setHeadline(String headline) { this.headline = headline; }
//    public String getSourceName() { return sourceName; }
//    public void setSourceName(String sourceName) { this.sourceName = sourceName; }
//    public String getUrl() { return url; }
//    public void setUrl(String url) { this.url = url; }
//    public LocalDateTime getPublishedAt() { return publishedAt; }
//    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }
//    public BigDecimal getSentimentScore() { return sentimentScore; }
//    public void setSentimentScore(BigDecimal sentimentScore) { this.sentimentScore = sentimentScore; }
//    public String getSentimentLabel() { return sentimentLabel; }
//    public void setSentimentLabel(String sentimentLabel) { this.sentimentLabel = sentimentLabel; }
//    public LocalDateTime getFetchedAt() { return fetchedAt; }
//    public void setFetchedAt(LocalDateTime fetchedAt) { this.fetchedAt = fetchedAt; }
//}




package com.stockexa.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_news")
public class StockNews {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trading_symbol")
    private String tradingSymbol;

    @Column(length = 500)
    private String headline;

    @Column(name = "source_name")
    private String sourceName;

    // Updated column definition to allow long URLs up to 2048 characters
    @Column(name = "url", length = 2048)
    private String url;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(name = "sentiment_score")
    private BigDecimal sentimentScore;

    @Column(name = "sentiment_label")
    private String sentimentLabel;

    @Column(name = "fetched_at")
    private LocalDateTime fetchedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTradingSymbol() { return tradingSymbol; }
    public void setTradingSymbol(String tradingSymbol) { this.tradingSymbol = tradingSymbol; }
    public String getHeadline() { return headline; }
    public void setHeadline(String headline) { this.headline = headline; }
    public String getSourceName() { return sourceName; }
    public void setSourceName(String sourceName) { this.sourceName = sourceName; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }
    public BigDecimal getSentimentScore() { return sentimentScore; }
    public void setSentimentScore(BigDecimal sentimentScore) { this.sentimentScore = sentimentScore; }
    public String getSentimentLabel() { return sentimentLabel; }
    public void setSentimentLabel(String sentimentLabel) { this.sentimentLabel = sentimentLabel; }
    public LocalDateTime getFetchedAt() { return fetchedAt; }
    public void setFetchedAt(LocalDateTime fetchedAt) { this.fetchedAt = fetchedAt; }
}