package com.buscost.service;

import com.buscost.dto.RouteComparison;
import com.buscost.dto.SubsidyCalcResult;
import com.buscost.entity.MonthlyCost;
import com.buscost.entity.MonthlyOperation;
import com.buscost.entity.Route;
import com.buscost.entity.SubsidyRateVersion;
import com.buscost.repository.MonthlyCostRepository;
import com.buscost.repository.MonthlyOperationRepository;
import com.buscost.repository.RouteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubsidyService {

    private final MonthlyCostRepository monthlyCostRepository;
    private final MonthlyOperationRepository monthlyOperationRepository;
    private final RouteRepository routeRepository;
    private final SubsidyRateVersionService rateVersionService;

    public List<SubsidyCalcResult> calculateSubsidy(String month) {
        SubsidyRateVersion rateVersion = rateVersionService.findEffectiveVersionEntity(month);
        BigDecimal subsidyRatePerStudent = rateVersion.getRatePerStudent();
        BigDecimal subsidyRatePerKm = rateVersion.getRatePerKm();

        List<MonthlyCost> costs = monthlyCostRepository.findByCostMonth(month);
        List<MonthlyOperation> operations = monthlyOperationRepository.findByOperationMonth(month);

        Map<Long, MonthlyOperation> opMap = operations.stream()
                .collect(Collectors.toMap(op -> op.getRoute().getId(), op -> op));

        List<SubsidyCalcResult> results = new ArrayList<>();

        for (MonthlyCost cost : costs) {
            Long routeId = cost.getRoute().getId();
            MonthlyOperation op = opMap.get(routeId);

            Integer studentTrips = 0;
            BigDecimal operatingMileage = BigDecimal.ZERO;
            BigDecimal totalCost = cost.getTotalCost();
            BigDecimal costPerStudent = BigDecimal.ZERO;
            BigDecimal costPerKm = BigDecimal.ZERO;
            BigDecimal studentBasedSubsidy = BigDecimal.ZERO;
            BigDecimal kmBasedSubsidy = BigDecimal.ZERO;
            BigDecimal approvedSubsidy = BigDecimal.ZERO;

            if (op != null) {
                studentTrips = op.getStudentTrips();
                operatingMileage = op.getOperatingMileage();

                if (studentTrips > 0) {
                    costPerStudent = totalCost
                            .divide(BigDecimal.valueOf(studentTrips), 2, RoundingMode.HALF_UP);
                    studentBasedSubsidy = subsidyRatePerStudent
                            .multiply(BigDecimal.valueOf(studentTrips))
                            .setScale(2, RoundingMode.HALF_UP);
                }
                if (operatingMileage.compareTo(BigDecimal.ZERO) > 0) {
                    costPerKm = totalCost
                            .divide(operatingMileage, 2, RoundingMode.HALF_UP);
                    kmBasedSubsidy = subsidyRatePerKm
                            .multiply(operatingMileage)
                            .setScale(2, RoundingMode.HALF_UP);
                }

                approvedSubsidy = studentBasedSubsidy.max(kmBasedSubsidy).min(totalCost);
            }

            results.add(SubsidyCalcResult.builder()
                    .routeId(routeId)
                    .routeName(cost.getRoute().getName())
                    .townshipName(cost.getRoute().getTownship().getName())
                    .month(month)
                    .totalCost(totalCost)
                    .studentTrips(studentTrips)
                    .operatingMileage(operatingMileage)
                    .subsidyRatePerStudent(subsidyRatePerStudent)
                    .subsidyRatePerKm(subsidyRatePerKm)
                    .studentBasedSubsidy(studentBasedSubsidy)
                    .kmBasedSubsidy(kmBasedSubsidy)
                    .approvedSubsidy(approvedSubsidy)
                    .costPerStudent(costPerStudent)
                    .costPerKm(costPerKm)
                    .build());
        }

        return results;
    }

    public List<RouteComparison> compareRoutes() {
        List<Route> routes = routeRepository.findAll();
        List<MonthlyCost> allCosts = monthlyCostRepository.findAll();
        List<MonthlyOperation> allOps = monthlyOperationRepository.findAll();

        Map<Long, List<MonthlyCost>> costsByRoute = allCosts.stream()
                .collect(Collectors.groupingBy(c -> c.getRoute().getId()));
        Map<Long, List<MonthlyOperation>> opsByRoute = allOps.stream()
                .collect(Collectors.groupingBy(o -> o.getRoute().getId()));

        List<RouteComparison> comparisons = new ArrayList<>();

        for (Route route : routes) {
            List<MonthlyCost> routeCosts = costsByRoute.getOrDefault(route.getId(), List.of());
            List<MonthlyOperation> routeOps = opsByRoute.getOrDefault(route.getId(), List.of());

            BigDecimal totalCost = routeCosts.stream()
                    .map(MonthlyCost::getTotalCost)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            int totalStudentTrips = routeOps.stream()
                    .mapToInt(MonthlyOperation::getStudentTrips)
                    .sum();

            BigDecimal totalMileage = routeOps.stream()
                    .map(MonthlyOperation::getOperatingMileage)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal avgCostPerStudent = totalStudentTrips > 0
                    ? totalCost.divide(BigDecimal.valueOf(totalStudentTrips), 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            BigDecimal avgCostPerKm = totalMileage.compareTo(BigDecimal.ZERO) > 0
                    ? totalCost.divide(totalMileage, 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            comparisons.add(RouteComparison.builder()
                    .routeId(route.getId())
                    .routeName(route.getName())
                    .townshipName(route.getTownship().getName())
                    .totalCost(totalCost)
                    .totalStudentTrips(totalStudentTrips)
                    .totalOperatingMileage(totalMileage)
                    .avgCostPerStudent(avgCostPerStudent)
                    .avgCostPerKm(avgCostPerKm)
                    .build());
        }

        comparisons.sort(Comparator.comparing(RouteComparison::getAvgCostPerStudent).reversed());
        for (int i = 0; i < comparisons.size(); i++) {
            comparisons.get(i).setRankByStudentCost(i + 1);
        }

        comparisons.sort(Comparator.comparing(RouteComparison::getAvgCostPerKm).reversed());
        for (int i = 0; i < comparisons.size(); i++) {
            comparisons.get(i).setRankByKmCost(i + 1);
        }

        return comparisons;
    }
}
