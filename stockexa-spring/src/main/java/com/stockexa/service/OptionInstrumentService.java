package com.stockexa.service;

import com.stockexa.entity.OptionInstrument;
import com.stockexa.repository.OptionInstrumentRepository;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class OptionInstrumentService {

    private static final String MASTER_URL =
            "https://margincalculator.angelbroking.com/OpenAPI_File/files/OpenAPIScripMaster.json";

    private static final int BATCH_SIZE = 1000;

    private final WebClient webClient;
    private final OptionInstrumentRepository repository;

    public OptionInstrumentService(OptionInstrumentRepository repository) {
        this.repository = repository;

        // Option master data (all strikes x all expiries x all F&O stocks) is
        // significantly larger than the equity-only file from Module 3A —
        // use a generous 50MB buffer and longer timeout.
        HttpClient httpClient = HttpClient.create().responseTimeout(Duration.ofSeconds(90));
        this.webClient = WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(50 * 1024 * 1024))
                .build();
    }

    /** Downloads stock options (OPTSTK on NFO segment) from Angel One's master file.
     *  Skips index options (NIFTY/BANKNIFTY) for now — this dashboard is stock-focused. */
    public int refreshOptionMasterList() {
        String rawJson;
        try {
            rawJson = webClient.get()
                    .uri(MASTER_URL)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (Exception e) {
            throw new RuntimeException("Failed to download option master file: " + e.getMessage(), e);
        }

        if (rawJson == null || rawJson.isBlank()) {
            throw new RuntimeException("Angel One master file returned empty response");
        }

        JSONArray array;
        try {
            array = new JSONArray(rawJson);
        } catch (Exception e) {
            throw new RuntimeException("Could not parse master file JSON: " + e.getMessage(), e);
        }

        // Dedupe by token using a Map, in case the source file has any repeated
        // entries — inserting a duplicate @Id would otherwise throw mid-batch.
        Map<String, OptionInstrument> toSave = new LinkedHashMap<>();
        int skippedRecords = 0;

        for (int i = 0; i < array.length(); i++) {
            try {
                JSONObject obj = array.getJSONObject(i);

                String exchange = obj.optString("exch_seg", "");
                String instrumentType = obj.optString("instrumenttype", "");

                if (!"NFO".equalsIgnoreCase(exchange)) continue;
                if (!"OPTSTK".equalsIgnoreCase(instrumentType)) continue;

                String token = obj.optString("token", "");
                if (token.isBlank()) { skippedRecords++; continue; }

                String tradingSymbol = obj.optString("symbol", "");
                String name = obj.optString("name", "");

                OptionInstrument opt = new OptionInstrument();
                opt.setToken(token);
                opt.setUnderlying(name);
                opt.setTradingSymbol(tradingSymbol);
                opt.setExpiry(obj.optString("expiry", ""));

                try {
                    opt.setStrikePrice(new BigDecimal(obj.optString("strike", "0"))
                            .divide(BigDecimal.valueOf(100)));
                } catch (Exception e) {
                    opt.setStrikePrice(BigDecimal.ZERO);
                }

                String symbolSuffix = tradingSymbol.endsWith("CE") ? "CE"
                        : tradingSymbol.endsWith("PE") ? "PE" : "";
                opt.setOptionType(symbolSuffix);

                try {
                    opt.setLotSize(Integer.parseInt(obj.optString("lotsize", "1")));
                } catch (Exception e) {
                    opt.setLotSize(1);
                }

                opt.setUpdatedAt(LocalDateTime.now());
                toSave.put(token, opt); // overwrites if token repeats — that's the point

            } catch (Exception e) {
                skippedRecords++; // one bad record shouldn't kill the whole refresh
            }
        }

        if (toSave.isEmpty()) {
            throw new RuntimeException("Parsed master file but found 0 stock options — format may have changed. Skipped " + skippedRecords + " malformed records.");
        }

        // Save in batches instead of one giant saveAll() — safer for memory
        // and avoids a single oversized transaction against MySQL.
        List<OptionInstrument> all = new ArrayList<>(toSave.values());
        int totalSaved = 0;

        for (int start = 0; start < all.size(); start += BATCH_SIZE) {
            int end = Math.min(start + BATCH_SIZE, all.size());
            List<OptionInstrument> batch = all.subList(start, end);
            try {
                repository.saveAll(batch);
                totalSaved += batch.size();
            } catch (Exception e) {
                throw new RuntimeException("Failed while saving batch " + start + "-" + end + ": " + e.getMessage(), e);
            }
        }

        return totalSaved;
    }
}