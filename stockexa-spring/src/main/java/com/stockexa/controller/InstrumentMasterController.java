package com.stockexa.controller;



import com.stockexa.entity.InstrumentMaster;
import com.stockexa.service.InstrumentMasterService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/instruments")
@CrossOrigin(origins = "http://localhost:3000")
public class InstrumentMasterController {

    private final InstrumentMasterService service;

    public InstrumentMasterController(InstrumentMasterService service) {
        this.service = service;
    }

    /** Call this ONCE manually to populate instrument_master. Angel One updates
     *  this file periodically — re-run occasionally (e.g. weekly), not on every app start. */
    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Integer>> refresh() {
        int count = service.refreshMasterList();
        return ResponseEntity.ok(Map.of("instrumentsLoaded", count));
    }

    @GetMapping("/search")
    public ResponseEntity<List<InstrumentMaster>> search(@RequestParam String query) {
        return ResponseEntity.ok(service.search(query));
    }
}
