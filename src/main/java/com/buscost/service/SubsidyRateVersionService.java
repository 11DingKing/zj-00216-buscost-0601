package com.buscost.service;

import com.buscost.dto.RecalculationRequest;
import com.buscost.dto.RecalculationResponse;
import com.buscost.dto.SubsidyRateVersionRequest;
import com.buscost.dto.SubsidyRateVersionResponse;
import com.buscost.entity.*;
import com.buscost.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubsidyRateVersionService {

    private final SubsidyRateVersionRepository rateVersionRepository;
    private final SubsidyRecalculationRepository recalculationRepository;
    private final MonthlyCostRepository monthlyCostRepository;
    private final MonthlyOperationRepository monthlyOperationRepository;
    private final RouteRepository routeRepository;
    private final SettlementRepository settlementRepository;

    @Transactional
    public SubsidyRateVersionResponse createRateVersion(SubsidyRateVersionRequest request) {
        SubsidyRateVersion previous = rateVersionRepository.findEffectiveVersion(request.getEffectiveFrom())
                .orElse(null);

        if (previous != null && previous.getEffectiveTo() == null) {
            String newEffectiveTo = decrementMonth(request.getEffectiveFrom());
            previous.setEffectiveTo(newEffectiveTo);
            rateVersionRepository.save(previous);
        }

        SubsidyRateVersion version = SubsidyRateVersion.builder()
                .ratePerStudent(request.getRatePerStudent())
                .ratePerKm(request.getRatePerKm())
                .effectiveFrom(request.getEffectiveFrom())
                .effectiveTo(request.getEffectiveTo())
                .description(request.getDescription())
                .createdAt(LocalDateTime.now())
                .build();

        return SubsidyRateVersionResponse.from(rateVersionRepository.save(version));
    }

    public SubsidyRateVersionResponse getRateVersion(Long id) {
        SubsidyRateVersion v = rateVersionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("单价版本不存在: " + id));
        return SubsidyRateVersionResponse.from(v);
    }

    public List<SubsidyRateVersionResponse> getAllRateVersions() {
        return rateVersionRepository.findAllByOrderByEffectiveFromDesc().stream()
                .map(SubsidyRateVersionResponse::from)
                .collect(Collectors.toList());
    }

    public SubsidyRateVersionResponse getEffectiveRateVersion(String month) {
        SubsidyRateVersion v = rateVersionRepository.findEffectiveVersion(month)
                .orElseThrow(() -> new IllegalStateException("未找到 " + month + " 的生效单价版本，请先配置补贴标准"));
        return SubsidyRateVersionResponse.from(v);
    }

    public SubsidyRateVersion findEffectiveVersionEntity(String month) {
        return rateVersionRepository.findEffectiveVersion(month)
                .orElseThrow(() -> new IllegalStateException("未找到 " + month + " 的生效单价版本，请先配置补贴标准"));
    }

    @Transactional
    public List<RecalculationResponse> recalculate(RecalculationRequest request) {
        SubsidyRateVersion newVersion = rateVersionRepository.findById(request.getNewRateVersionId())
                .orElseThrow(() -> new EntityNotFoundException("新单价版本不存在: " + request.getNewRateVersionId()));

        List<Route> routes;
        if (request.getRouteIds() != null && !request.getRouteIds().isEmpty()) {
            routes = routeRepository.findAllById(request.getRouteIds());
        } else {
            routes = routeRepository.findAll();
        }

        String batchId = UUID.randomUUID().toString();
        List<RecalculationResponse> results = new ArrayList<>();

        for (String month : request.getMonths()) {
            SubsidyRateVersion oldVersion = rateVersionRepository.findEffectiveVersion(month).orElse(null);

            for (Route route : routes) {
                MonthlyCost cost = monthlyCostRepository
                        .findByRouteIdAndCostMonth(route.getId(), month).orElse(null);
                MonthlyOperation op = monthlyOperationRepository
                        .findByRouteIdAndOperationMonth(route.getId(), month).orElse(null);

                if (cost == null || op == null) {
                    continue;
                }

                BigDecimal totalCost = cost.getTotalCost();

                BigDecimal oldRatePerStudent = oldVersion != null ? oldVersion.getRatePerStudent() : BigDecimal.ZERO;
                BigDecimal oldRatePerKm = oldVersion != null ? oldVersion.getRatePerKm() : BigDecimal.ZERO;

                Settlement existing = settlementRepository
                        .findByRouteIdAndSettlementMonth(route.getId(), month).orElse(null);

                BigDecimal oldStudentBasedSubsidy;
                BigDecimal oldKmBasedSubsidy;
                BigDecimal oldApprovedSubsidy;

                if (existing != null) {
                    oldStudentBasedSubsidy = existing.getStudentBasedSubsidy();
                    oldKmBasedSubsidy = existing.getKmBasedSubsidy();
                    oldApprovedSubsidy = existing.getApprovedSubsidy();
                    oldRatePerStudent = existing.getSubsidyRatePerStudent();
                    oldRatePerKm = existing.getSubsidyRatePerKm();
                } else {
                    oldStudentBasedSubsidy = oldRatePerStudent
                            .multiply(BigDecimal.valueOf(op.getStudentTrips()))
                            .setScale(2, RoundingMode.HALF_UP);
                    oldKmBasedSubsidy = oldRatePerKm
                            .multiply(op.getOperatingMileage())
                            .setScale(2, RoundingMode.HALF_UP);
                    oldApprovedSubsidy = oldStudentBasedSubsidy.max(oldKmBasedSubsidy).min(totalCost);
                }

                BigDecimal newStudentBasedSubsidy = newVersion.getRatePerStudent()
                        .multiply(BigDecimal.valueOf(op.getStudentTrips()))
                        .setScale(2, RoundingMode.HALF_UP);
                BigDecimal newKmBasedSubsidy = newVersion.getRatePerKm()
                        .multiply(op.getOperatingMileage())
                        .setScale(2, RoundingMode.HALF_UP);
                BigDecimal newApprovedSubsidy = newStudentBasedSubsidy.max(newKmBasedSubsidy).min(totalCost);

                BigDecimal difference = newApprovedSubsidy.subtract(oldApprovedSubsidy)
                        .setScale(2, RoundingMode.HALF_UP);

                SubsidyRecalculation recalc = SubsidyRecalculation.builder()
                        .batchId(batchId)
                        .route(route)
                        .month(month)
                        .oldRateVersion(oldVersion)
                        .newRateVersion(newVersion)
                        .oldRatePerStudent(oldRatePerStudent)
                        .oldRatePerKm(oldRatePerKm)
                        .newRatePerStudent(newVersion.getRatePerStudent())
                        .newRatePerKm(newVersion.getRatePerKm())
                        .oldStudentBasedSubsidy(oldStudentBasedSubsidy)
                        .oldKmBasedSubsidy(oldKmBasedSubsidy)
                        .oldApprovedSubsidy(oldApprovedSubsidy)
                        .newStudentBasedSubsidy(newStudentBasedSubsidy)
                        .newKmBasedSubsidy(newKmBasedSubsidy)
                        .newApprovedSubsidy(newApprovedSubsidy)
                        .subsidyDifference(difference)
                        .recalculatedAt(LocalDateTime.now())
                        .build();

                results.add(RecalculationResponse.from(recalculationRepository.save(recalc)));
            }
        }

        return results;
    }

    public List<RecalculationResponse> getRecalculationsByBatch(String batchId) {
        return recalculationRepository.findByBatchIdOrderByMonthAscRouteIdAsc(batchId).stream()
                .map(RecalculationResponse::from)
                .collect(Collectors.toList());
    }

    public List<RecalculationResponse> getAllRecalculations() {
        return recalculationRepository.findAllByOrderByRecalculatedAtDesc().stream()
                .map(RecalculationResponse::from)
                .collect(Collectors.toList());
    }

    private String decrementMonth(String month) {
        int year = Integer.parseInt(month.substring(0, 4));
        int m = Integer.parseInt(month.substring(5, 7));
        m--;
        if (m == 0) {
            m = 12;
            year--;
        }
        return String.format("%d-%02d", year, m);
    }
}
