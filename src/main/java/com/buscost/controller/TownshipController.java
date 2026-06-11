package com.buscost.controller;

import com.buscost.dto.TownshipSubsidySummary;
import com.buscost.service.TownshipService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/townships")
@RequiredArgsConstructor
public class TownshipController {

    private final TownshipService townshipService;

    @GetMapping("/subsidy-summary")
    public ResponseEntity<List<TownshipSubsidySummary>> getAllSummary() {
        return ResponseEntity.ok(townshipService.getAllTownshipSummary());
    }

    @GetMapping("/subsidy-summary/{month}")
    public ResponseEntity<List<TownshipSubsidySummary>> getMonthlySummary(@PathVariable String month) {
        return ResponseEntity.ok(townshipService.getTownshipSummary(month));
    }
}
