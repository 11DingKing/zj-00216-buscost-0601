package com.buscost.controller;

import com.buscost.dto.MonthlyCostRequest;
import com.buscost.dto.RouteCostDetail;
import com.buscost.service.CostService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/costs")
@RequiredArgsConstructor
public class CostController {

    private final CostService costService;

    @PostMapping
    public ResponseEntity<?> createOrUpdate(@RequestBody MonthlyCostRequest request) {
        return ResponseEntity.ok(costService.createOrUpdateCost(request));
    }

    @GetMapping("/month/{month}")
    public ResponseEntity<List<RouteCostDetail>> getByMonth(@PathVariable String month) {
        return ResponseEntity.ok(costService.getCostsByMonth(month));
    }

    @GetMapping("/route/{routeId}")
    public ResponseEntity<List<RouteCostDetail>> getByRoute(@PathVariable Long routeId) {
        return ResponseEntity.ok(costService.getCostsByRoute(routeId));
    }

    @GetMapping("/route/{routeId}/month/{month}")
    public ResponseEntity<List<RouteCostDetail>> getByRouteAndMonth(
            @PathVariable Long routeId, @PathVariable String month) {
        return ResponseEntity.ok(costService.getCostsByRouteAndMonth(routeId, month));
    }
}
