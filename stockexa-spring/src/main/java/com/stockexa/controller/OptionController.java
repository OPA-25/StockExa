package com.stockexa.controller;



import com.stockexa.service.OptionAnalysisService;
import com.stockexa.service.OptionInstrumentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/options")
@CrossOrigin(origins = "http://localhost:3000")
public class OptionController {

    private final OptionInstrumentService optionInstrumentService;
    private final OptionAnalysisService optionAnalysisService;

    public OptionController(OptionInstrumentService optionInstrumentService,
                             OptionAnalysisService optionAnalysisService) {
        this.optionInstrumentService = optionInstrumentService;
        this.optionAnalysisService = optionAnalysisService;
    }

    /** One-time (or occasional) load of option contracts — like /api/instruments/refresh in Module 3A. */
    @PostMapping("/refresh-master")
    public ResponseEntity<Map<String, Integer>> refreshMaster() {
        int count = optionInstrumentService.refreshOptionMasterList();
        return ResponseEntity.ok(Map.of("optionsLoaded", count));
    }

    @PostMapping("/recalculate")
    public ResponseEntity<String> recalculate() {
        return ResponseEntity.ok(optionAnalysisService.recalculateAllOptionAnalysis());
    }
}
