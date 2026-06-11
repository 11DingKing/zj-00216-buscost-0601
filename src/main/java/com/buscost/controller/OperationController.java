package com.buscost.controller;

import com.buscost.dto.MonthlyOperationRequest;
import com.buscost.dto.MonthlyOperationResponse;
import com.buscost.service.OperationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/operations")
@RequiredArgsConstructor
public class OperationController {

    private final OperationService operationService;

    @PostMapping
    public ResponseEntity<MonthlyOperationResponse> createOrUpdate(@RequestBody MonthlyOperationRequest request) {
        return ResponseEntity.ok(operationService.createOrUpdateOperation(request));
    }

    @GetMapping("/month/{month}")
    public ResponseEntity<List<MonthlyOperationResponse>> getByMonth(@PathVariable String month) {
        return ResponseEntity.ok(operationService.getOperationsByMonth(month));
    }

    @GetMapping("/route/{routeId}")
    public ResponseEntity<List<MonthlyOperationResponse>> getByRoute(@PathVariable Long routeId) {
        return ResponseEntity.ok(operationService.getOperationsByRoute(routeId));
    }
}
