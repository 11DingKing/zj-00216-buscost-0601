package com.buscost.controller;

import com.buscost.dto.SettlementResponse;
import com.buscost.entity.Settlement.SettlementStatus;
import com.buscost.service.SettlementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/settlements")
@RequiredArgsConstructor
public class SettlementController {

    private final SettlementService settlementService;

    @PostMapping("/generate")
    public ResponseEntity<?> generate(@RequestParam Long routeId, @RequestParam String month) {
        return ResponseEntity.ok(settlementService.generateSettlement(routeId, month));
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<?> confirm(@PathVariable Long id) {
        return ResponseEntity.ok(settlementService.confirm(id));
    }

    @PostMapping("/{id}/disburse")
    public ResponseEntity<?> disburse(@PathVariable Long id) {
        return ResponseEntity.ok(settlementService.disburse(id));
    }

    @GetMapping("/month/{month}")
    public ResponseEntity<List<SettlementResponse>> getByMonth(@PathVariable String month) {
        return ResponseEntity.ok(settlementService.getSettlementsByMonth(month));
    }

    @GetMapping("/route/{routeId}")
    public ResponseEntity<List<SettlementResponse>> getByRoute(@PathVariable Long routeId) {
        return ResponseEntity.ok(settlementService.getSettlementsByRoute(routeId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<SettlementResponse>> getByStatus(@PathVariable String status) {
        return ResponseEntity.ok(settlementService.getSettlementsByStatus(SettlementStatus.valueOf(status.toUpperCase())));
    }

    @GetMapping
    public ResponseEntity<List<SettlementResponse>> getAll() {
        return ResponseEntity.ok(settlementService.getAllSettlements());
    }
}
