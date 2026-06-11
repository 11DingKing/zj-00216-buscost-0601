package com.buscost.service;

import com.buscost.dto.MonthlyOperationRequest;
import com.buscost.dto.MonthlyOperationResponse;
import com.buscost.entity.MonthlyOperation;
import com.buscost.entity.Route;
import com.buscost.repository.MonthlyOperationRepository;
import com.buscost.repository.RouteRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OperationService {

    private final MonthlyOperationRepository monthlyOperationRepository;
    private final RouteRepository routeRepository;

    @Transactional
    public MonthlyOperationResponse createOrUpdateOperation(MonthlyOperationRequest request) {
        Route route = routeRepository.findById(request.getRouteId())
                .orElseThrow(() -> new EntityNotFoundException("专线不存在: " + request.getRouteId()));

        MonthlyOperation operation = monthlyOperationRepository
                .findByRouteIdAndOperationMonth(request.getRouteId(), request.getOperationMonth())
                .orElse(MonthlyOperation.builder()
                        .route(route)
                        .operationMonth(request.getOperationMonth())
                        .build());

        operation.setStudentTrips(request.getStudentTrips());
        operation.setOperatingMileage(request.getOperatingMileage());

        return toResponse(monthlyOperationRepository.save(operation));
    }

    public List<MonthlyOperationResponse> getOperationsByMonth(String month) {
        return monthlyOperationRepository.findByOperationMonth(month).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    public List<MonthlyOperationResponse> getOperationsByRoute(Long routeId) {
        return monthlyOperationRepository.findByRouteId(routeId).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    private MonthlyOperationResponse toResponse(MonthlyOperation op) {
        return MonthlyOperationResponse.builder()
                .id(op.getId())
                .routeId(op.getRoute().getId())
                .routeName(op.getRoute().getName())
                .townshipName(op.getRoute().getTownship().getName())
                .operationMonth(op.getOperationMonth())
                .studentTrips(op.getStudentTrips())
                .operatingMileage(op.getOperatingMileage())
                .build();
    }
}
