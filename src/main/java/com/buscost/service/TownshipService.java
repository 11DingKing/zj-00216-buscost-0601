package com.buscost.service;

import com.buscost.dto.TownshipSubsidySummary;
import com.buscost.entity.Route;
import com.buscost.entity.Settlement;
import com.buscost.entity.Township;
import com.buscost.repository.MonthlyOperationRepository;
import com.buscost.repository.RouteRepository;
import com.buscost.repository.SettlementRepository;
import com.buscost.repository.TownshipRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TownshipService {

    private final TownshipRepository townshipRepository;
    private final RouteRepository routeRepository;
    private final SettlementRepository settlementRepository;
    private final MonthlyOperationRepository monthlyOperationRepository;

    public List<TownshipSubsidySummary> getTownshipSummary(String month) {
        List<Township> townships = townshipRepository.findAll();
        List<Settlement> settlements = settlementRepository.findBySettlementMonth(month);

        Map<Long, List<Settlement>> settlementsByTownship = settlements.stream()
                .collect(Collectors.groupingBy(s -> s.getRoute().getTownship().getId()));

        List<TownshipSubsidySummary> summaries = new ArrayList<>();

        for (Township township : townships) {
            List<Settlement> ts = settlementsByTownship.getOrDefault(township.getId(), List.of());

            BigDecimal totalSubsidy = ts.stream()
                    .map(Settlement::getApprovedSubsidy)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            int routeCount = (int) ts.stream()
                    .map(s -> s.getRoute().getId())
                    .distinct().count();

            List<Long> routeIds = ts.stream()
                    .map(s -> s.getRoute().getId())
                    .distinct().toList();

            int totalStudentTrips = 0;
            if (!routeIds.isEmpty()) {
                totalStudentTrips = monthlyOperationRepository
                        .findByRouteIdInAndOperationMonth(routeIds, month).stream()
                        .mapToInt(op -> op.getStudentTrips())
                        .sum();
            }

            BigDecimal avgSubsidyPerStudent = totalStudentTrips > 0
                    ? totalSubsidy.divide(BigDecimal.valueOf(totalStudentTrips), 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            summaries.add(TownshipSubsidySummary.builder()
                    .townshipId(township.getId())
                    .townshipName(township.getName())
                    .routeCount(routeCount)
                    .totalSubsidy(totalSubsidy)
                    .totalStudentTrips(totalStudentTrips)
                    .avgSubsidyPerStudent(avgSubsidyPerStudent)
                    .build());
        }

        return summaries;
    }

    public List<TownshipSubsidySummary> getAllTownshipSummary() {
        List<Township> townships = townshipRepository.findAll();
        List<Settlement> allSettlements = settlementRepository.findAll();

        Map<Long, List<Settlement>> settlementsByTownship = allSettlements.stream()
                .collect(Collectors.groupingBy(s -> s.getRoute().getTownship().getId()));

        List<TownshipSubsidySummary> summaries = new ArrayList<>();

        for (Township township : townships) {
            List<Settlement> ts = settlementsByTownship.getOrDefault(township.getId(), List.of());

            BigDecimal totalSubsidy = ts.stream()
                    .map(Settlement::getApprovedSubsidy)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            int routeCount = (int) ts.stream()
                    .map(s -> s.getRoute().getId())
                    .distinct().count();

            List<Long> routeIds = ts.stream()
                    .map(s -> s.getRoute().getId())
                    .distinct().toList();

            int totalStudentTrips = 0;
            if (!routeIds.isEmpty()) {
                totalStudentTrips = monthlyOperationRepository
                        .findAll().stream()
                        .filter(op -> routeIds.contains(op.getRoute().getId()))
                        .mapToInt(op -> op.getStudentTrips())
                        .sum();
            }

            BigDecimal avgSubsidyPerStudent = totalStudentTrips > 0
                    ? totalSubsidy.divide(BigDecimal.valueOf(totalStudentTrips), 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            summaries.add(TownshipSubsidySummary.builder()
                    .townshipId(township.getId())
                    .townshipName(township.getName())
                    .routeCount(routeCount)
                    .totalSubsidy(totalSubsidy)
                    .totalStudentTrips(totalStudentTrips)
                    .avgSubsidyPerStudent(avgSubsidyPerStudent)
                    .build());
        }

        return summaries;
    }
}
