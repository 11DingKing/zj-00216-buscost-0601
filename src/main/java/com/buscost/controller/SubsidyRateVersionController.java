package com.buscost.controller;

import com.buscost.dto.RecalculationRequest;
import com.buscost.dto.RecalculationResponse;
import com.buscost.dto.SubsidyRateVersionRequest;
import com.buscost.dto.SubsidyRateVersionResponse;
import com.buscost.service.SubsidyRateVersionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rate-versions")
@RequiredArgsConstructor
public class SubsidyRateVersionController {

    private final SubsidyRateVersionService rateVersionService;

    @PostMapping
    public ResponseEntity<SubsidyRateVersionResponse> create(@RequestBody SubsidyRateVersionRequest request) {
        return ResponseEntity.ok(rateVersionService.createRateVersion(request));
    }

    @GetMapping
    public ResponseEntity<List<SubsidyRateVersionResponse>> list() {
        return ResponseEntity.ok(rateVersionService.getAllRateVersions());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubsidyRateVersionResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(rateVersionService.getRateVersion(id));
    }

    @GetMapping("/effective")
    public ResponseEntity<SubsidyRateVersionResponse> getEffective(@RequestParam String month) {
        return ResponseEntity.ok(rateVersionService.getEffectiveRateVersion(month));
    }

    @PostMapping("/recalculate")
    public ResponseEntity<List<RecalculationResponse>> recalculate(@RequestBody RecalculationRequest request) {
        return ResponseEntity.ok(rateVersionService.recalculate(request));
    }

    @GetMapping("/recalculations")
    public ResponseEntity<List<RecalculationResponse>> listRecalculations() {
        return ResponseEntity.ok(rateVersionService.getAllRecalculations());
    }

    @GetMapping("/recalculations/{batchId}")
    public ResponseEntity<List<RecalculationResponse>> getRecalculationsByBatch(@PathVariable String batchId) {
        return ResponseEntity.ok(rateVersionService.getRecalculationsByBatch(batchId));
    }
}
