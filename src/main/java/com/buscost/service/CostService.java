package com.buscost.service;

import com.buscost.dto.MonthlyCostRequest;
import com.buscost.dto.RouteCostDetail;
import com.buscost.entity.MonthlyCost;
import com.buscost.entity.Route;
import com.buscost.repository.MonthlyCostRepository;
import com.buscost.repository.RouteRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CostService {

    private final MonthlyCostRepository monthlyCostRepository;
    private final RouteRepository routeRepository;

    @Transactional
    public RouteCostDetail createOrUpdateCost(MonthlyCostRequest request) {
        Route route = routeRepository.findById(request.getRouteId())
                .orElseThrow(() -> new EntityNotFoundException("专线不存在: " + request.getRouteId()));

        MonthlyCost cost = monthlyCostRepository
                .findByRouteIdAndCostMonth(request.getRouteId(), request.getCostMonth())
                .orElse(MonthlyCost.builder()
                        .route(route)
                        .costMonth(request.getCostMonth())
                        .build());

        cost.setFuelCost(request.getFuelCost());
        cost.setDriverWage(request.getDriverWage());
        cost.setEscortWage(request.getEscortWage());
        cost.setMaintenanceCost(request.getMaintenanceCost());
        cost.setInsuranceCost(request.getInsuranceCost());

        return toRouteCostDetail(monthlyCostRepository.save(cost));
    }

    public List<RouteCostDetail> getCostsByMonth(String month) {
        List<MonthlyCost> costs = monthlyCostRepository.findByCostMonth(month);
        return costs.stream().map(this::toRouteCostDetail).collect(Collectors.toList());
    }

    public List<RouteCostDetail> getCostsByRoute(Long routeId) {
        List<MonthlyCost> costs = monthlyCostRepository.findByRouteId(routeId);
        return costs.stream().map(this::toRouteCostDetail).collect(Collectors.toList());
    }

    public List<RouteCostDetail> getCostsByRouteAndMonth(Long routeId, String month) {
        return monthlyCostRepository.findByRouteIdAndCostMonth(routeId, month)
                .map(this::toRouteCostDetail)
                .stream().toList();
    }

    public List<MonthlyCost> getAllCosts() {
        return monthlyCostRepository.findAll();
    }

    private RouteCostDetail toRouteCostDetail(MonthlyCost cost) {
        return RouteCostDetail.builder()
                .routeId(cost.getRoute().getId())
                .routeName(cost.getRoute().getName())
                .townshipName(cost.getRoute().getTownship().getName())
                .costMonth(cost.getCostMonth())
                .fuelCost(cost.getFuelCost())
                .driverWage(cost.getDriverWage())
                .escortWage(cost.getEscortWage())
                .maintenanceCost(cost.getMaintenanceCost())
                .insuranceCost(cost.getInsuranceCost())
                .totalCost(cost.getTotalCost())
                .build();
    }
}
