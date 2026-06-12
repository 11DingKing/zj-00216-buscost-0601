package com.buscost.service;

import com.buscost.dto.SettlementResponse;
import com.buscost.entity.MonthlyCost;
import com.buscost.entity.MonthlyOperation;
import com.buscost.entity.Route;
import com.buscost.entity.Settlement;
import com.buscost.entity.Settlement.SettlementStatus;
import com.buscost.entity.SubsidyRateVersion;
import com.buscost.repository.MonthlyCostRepository;
import com.buscost.repository.MonthlyOperationRepository;
import com.buscost.repository.RouteRepository;
import com.buscost.repository.SettlementRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SettlementService {

    private final SettlementRepository settlementRepository;
    private final MonthlyCostRepository monthlyCostRepository;
    private final MonthlyOperationRepository monthlyOperationRepository;
    private final RouteRepository routeRepository;
    private final SubsidyRateVersionService rateVersionService;

    @Transactional
    public SettlementResponse generateSettlement(Long routeId, String month) {
        Route route = routeRepository.findById(routeId)
                .orElseThrow(() -> new EntityNotFoundException("专线不存在: " + routeId));

        settlementRepository.findByRouteIdAndSettlementMonth(routeId, month)
                .ifPresent(s -> { throw new IllegalStateException("该专线本月结算单已存在"); });

        MonthlyCost cost = monthlyCostRepository.findByRouteIdAndCostMonth(routeId, month)
                .orElseThrow(() -> new EntityNotFoundException("该专线本月无成本数据"));

        MonthlyOperation op = monthlyOperationRepository.findByRouteIdAndOperationMonth(routeId, month)
                .orElseThrow(() -> new EntityNotFoundException("该专线本月无运营数据"));

        SubsidyRateVersion rateVersion = rateVersionService.findEffectiveVersionEntity(month);
        BigDecimal subsidyRatePerStudent = rateVersion.getRatePerStudent();
        BigDecimal subsidyRatePerKm = rateVersion.getRatePerKm();

        BigDecimal totalCost = cost.getTotalCost();

        BigDecimal studentBasedSubsidy = subsidyRatePerStudent
                .multiply(BigDecimal.valueOf(op.getStudentTrips()))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal kmBasedSubsidy = subsidyRatePerKm
                .multiply(op.getOperatingMileage())
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal approvedSubsidy = studentBasedSubsidy.max(kmBasedSubsidy).min(totalCost);

        Settlement settlement = Settlement.builder()
                .route(route)
                .settlementMonth(month)
                .transportCompany(route.getTransportCompany())
                .totalCost(totalCost)
                .subsidyRatePerStudent(subsidyRatePerStudent)
                .subsidyRatePerKm(subsidyRatePerKm)
                .studentBasedSubsidy(studentBasedSubsidy)
                .kmBasedSubsidy(kmBasedSubsidy)
                .approvedSubsidy(approvedSubsidy)
                .status(SettlementStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        return toResponse(settlementRepository.save(settlement));
    }

    @Transactional
    public SettlementResponse confirm(Long id) {
        Settlement s = settlementRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("结算单不存在: " + id));
        if (s.getStatus() != SettlementStatus.PENDING) {
            throw new IllegalStateException("仅待提交状态可确认");
        }
        s.setStatus(SettlementStatus.CONFIRMED);
        s.setConfirmedAt(LocalDateTime.now());
        return toResponse(settlementRepository.save(s));
    }

    @Transactional
    public SettlementResponse disburse(Long id) {
        Settlement s = settlementRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("结算单不存在: " + id));
        if (s.getStatus() != SettlementStatus.CONFIRMED) {
            throw new IllegalStateException("仅已确认状态可拨付");
        }
        s.setStatus(SettlementStatus.DISBURSED);
        s.setDisbursedAt(LocalDateTime.now());
        return toResponse(settlementRepository.save(s));
    }

    public List<SettlementResponse> getSettlementsByMonth(String month) {
        return settlementRepository.findBySettlementMonth(month).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    public List<SettlementResponse> getSettlementsByRoute(Long routeId) {
        return settlementRepository.findByRouteId(routeId).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    public List<SettlementResponse> getSettlementsByStatus(SettlementStatus status) {
        return settlementRepository.findByStatus(status).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    public List<SettlementResponse> getAllSettlements() {
        return settlementRepository.findAll().stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    private SettlementResponse toResponse(Settlement s) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return SettlementResponse.builder()
                .id(s.getId())
                .routeId(s.getRoute().getId())
                .routeName(s.getRoute().getName())
                .townshipName(s.getRoute().getTownship().getName())
                .settlementMonth(s.getSettlementMonth())
                .transportCompany(s.getTransportCompany())
                .totalCost(s.getTotalCost())
                .subsidyRatePerStudent(s.getSubsidyRatePerStudent())
                .subsidyRatePerKm(s.getSubsidyRatePerKm())
                .studentBasedSubsidy(s.getStudentBasedSubsidy())
                .kmBasedSubsidy(s.getKmBasedSubsidy())
                .approvedSubsidy(s.getApprovedSubsidy())
                .status(s.getStatus().name())
                .createdAt(s.getCreatedAt() != null ? s.getCreatedAt().format(fmt) : null)
                .confirmedAt(s.getConfirmedAt() != null ? s.getConfirmedAt().format(fmt) : null)
                .disbursedAt(s.getDisbursedAt() != null ? s.getDisbursedAt().format(fmt) : null)
                .build();
    }
}
