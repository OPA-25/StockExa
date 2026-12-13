package com.stockexa.service;

import com.stockexa.entity.InstrumentMaster;
import com.stockexa.repository.InstrumentMasterRepository;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.stereotype.Service;
import org.json.JSONArray;
import org.json.JSONObject;
import reactor.netty.http.client.HttpClient;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class InstrumentMasterService {

    private static final String MASTER_URL =
            "https://margincalculator.angelbroking.com/OpenAPI_File/files/OpenAPIScripMaster.json";

    private final WebClient webClient;
    private final InstrumentMasterRepository repository;

    public InstrumentMasterService(InstrumentMasterRepository repository) {
        this.repository = repository;

        // Angel One's instrument file is several MB — default WebClient buffer
        // limit is only 256KB (262144 bytes), which throws DataBufferLimitException
        // on large responses. Raise it to 20MB and set a generous response timeout.
        HttpClient httpClient = HttpClient.create()
        		.responseTimeout(Duration.ofMinutes(5));
                //.responseTimeout(Duration.ofSeconds(60));

        this.webClient = WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(httpClient))
//                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(20 * 1024 * 1024))
                .codecs(configurer ->
                configurer.defaultCodecs()
                        .maxInMemorySize(200 * 1024 * 1024))
                .build();
    }

    /** Downloads the full instrument list from Angel One and refreshes our local table.
     *  Only NSE equities (EQ) are kept — options/futures/other exchanges are skipped
     *  for now since this dashboard is equity-focused. */
    public int refreshMasterList() {
        String rawJson;

        try {
            rawJson = webClient.get()
                    .uri(MASTER_URL)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (Exception e) {
            throw new RuntimeException("Failed to download Angel One instrument master: " + e.getMessage(), e);
        }

        if (rawJson == null || rawJson.isBlank()) {
            throw new RuntimeException("Angel One instrument master returned empty response");
        }

        JSONArray array;
        try {
            array = new JSONArray(rawJson);
        } catch (Exception e) {
            throw new RuntimeException("Could not parse instrument master JSON: " + e.getMessage(), e);
        }

        List<InstrumentMaster> toSave = new ArrayList<>();

        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.getJSONObject(i);

            String exchange = obj.optString("exch_seg", "");
            String instrumentType = obj.optString("instrumenttype", "");

            // Keep only NSE cash-market equities
            if (!"NSE".equalsIgnoreCase(exchange)) continue;
            if (!instrumentType.isEmpty()) continue; // equities have empty instrumenttype in this file

            InstrumentMaster inst = new InstrumentMaster();
            inst.setToken(obj.optString("token"));
            inst.setSymbol(obj.optString("symbol"));
            inst.setTradingSymbol(obj.optString("symbol"));
            inst.setName(obj.optString("name"));
            inst.setExchange(exchange);
            inst.setInstrumentType(instrumentType.isEmpty() ? "EQ" : instrumentType);

            try {
                inst.setLotSize(Integer.parseInt(obj.optString("lotsize", "1")));
            } catch (NumberFormatException e) {
                inst.setLotSize(1);
            }

            try {
                inst.setTickSize(new BigDecimal(obj.optString("tick_size", "0.05")));
            } catch (NumberFormatException e) {
                inst.setTickSize(new BigDecimal("0.05"));
            }

            inst.setExpiry(obj.optString("expiry", ""));
            inst.setUpdatedAt(LocalDateTime.now());

            toSave.add(inst);
        }

        if (toSave.isEmpty()) {
            throw new RuntimeException("Parsed instrument file but found 0 NSE equities — Angel One's file format may have changed");
        }

        repository.saveAll(toSave);
        return toSave.size();
    }

    public List<InstrumentMaster> search(String query) {
        return repository.findTop20ByTradingSymbolContainingIgnoreCaseOrNameContainingIgnoreCase(query, query);
    }
}