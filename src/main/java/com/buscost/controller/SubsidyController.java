package com.buscost.controller;

import com.buscost.dto.RouteComparison;
import com.buscost.dto.SubsidyCalcResult;
import com.buscost.service.SubsidyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subsidies")
@RequiredArgsConstructor
public class SubsidyController {

    private final SubsidyService subsidyService;

    @GetMapping("/calc/{month}")
    public ResponseEntity<List<SubsidyCalcResult>> calculate(@PathVariable String month) {
        return ResponseEntity.ok(subsidyService.calculateSubsidy(month));
    }

    @GetMapping("/compare")
    public ResponseEntity<List<RouteComparison>> compareRoutes() {
        return ResponseEntity.ok(subsidyService.compareRoutes());
    }
}
