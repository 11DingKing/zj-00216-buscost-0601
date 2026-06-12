package com.buscost.config;

import com.buscost.entity.*;
import com.buscost.entity.Settlement.SettlementStatus;
import com.buscost.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final TownshipRepository townshipRepository;
    private final RouteRepository routeRepository;
    private final MonthlyCostRepository monthlyCostRepository;
    private final MonthlyOperationRepository monthlyOperationRepository;
    private final SettlementRepository settlementRepository;
    private final SubsidyRateVersionRepository subsidyRateVersionRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (townshipRepository.count() > 0) {
            log.info("数据已存在，跳过初始化");
            return;
        }

        log.info("开始初始化示例数据...");

        Township yongxing = townshipRepository.save(Township.builder().name("永兴镇").build());
        Township shuangqiao = townshipRepository.save(Township.builder().name("双桥镇").build());
 Township baiguo = townshipRepository.save(Township.builder().name("白果乡").build());

        Route r1 = routeRepository.save(Route.builder()
                .name("永兴-第一中学线").township(yongxing)
                .transportCompany("永兴客运公司").operatingDaysPerMonth(22).build());
        Route r2 = routeRepository.save(Route.builder()
                .name("永兴-实验小学线").township(yongxing)
                .transportCompany("永兴客运公司").operatingDaysPerMonth(22).build());
        Route r3 = routeRepository.save(Route.builder()
                .name("双桥-中心校线").township(shuangqiao)
                .transportCompany("双桥运输公司").operatingDaysPerMonth(20).build());
        Route r4 = routeRepository.save(Route.builder()
                .name("双桥-第二中学线").township(shuangqiao)
                .transportCompany("双桥运输公司").operatingDaysPerMonth(20).build());
        Route r5 = routeRepository.save(Route.builder()
                .name("白果-民族小学线").township(baiguo)
                .transportCompany("白果城乡客运").operatingDaysPerMonth(18).build());

        List<String> months = List.of("2026-01", "2026-02", "2026-03");

        subsidyRateVersionRepository.save(SubsidyRateVersion.builder()
                .ratePerStudent(new BigDecimal("8.00"))
                .ratePerKm(new BigDecimal("3.50"))
                .effectiveFrom("2026-01")
                .effectiveTo(null)
                .description("初始补贴标准")
                .createdAt(LocalDateTime.of(2026, 1, 1, 0, 0))
                .build());

        seedCostAndOperation(r1, months, new BigDecimal("6800"), new BigDecimal("5200"), new BigDecimal("2600"), new BigDecimal("1800"), new BigDecimal("900"), 1320, new BigDecimal("2860"));
        seedCostAndOperation(r2, months, new BigDecimal("5200"), new BigDecimal("4800"), new BigDecimal("2400"), new BigDecimal("1200"), new BigDecimal("800"), 1680, new BigDecimal("3520"));
        seedCostAndOperation(r3, months, new BigDecimal("4200"), new BigDecimal("4500"), new BigDecimal("2200"), new BigDecimal("2100"), new BigDecimal("750"), 580, new BigDecimal("2460"));
        seedCostAndOperation(r4, months, new BigDecimal("5600"), new BigDecimal("4800"), new BigDecimal("2400"), new BigDecimal("1600"), new BigDecimal("850"), 920, new BigDecimal("3180"));
        seedCostAndOperation(r5, months, new BigDecimal("3800"), new BigDecimal("4200"), new BigDecimal("2100"), new BigDecimal("2400"), new BigDecimal("700"), 320, new BigDecimal("1820"));

        seedSettlements(r1, months, yongxing);
        seedSettlements(r2, months, yongxing);
        seedSettlements(r3, months, shuangqiao);
        seedSettlements(r4, months, shuangqiao);
        seedSettlements(r5, months, baiguo);

        log.info("示例数据初始化完成：3个乡镇、5条专线、3个月数据");
    }

    private void seedCostAndOperation(Route route, List<String> months,
                                       BigDecimal fuelBase, BigDecimal driverBase,
                                       BigDecimal escortBase, BigDecimal maintBase,
                                       BigDecimal insBase, int tripsBase, BigDecimal mileageBase) {
        for (int i = 0; i < months.size(); i++) {
            String month = months.get(i);
            double fluctuation = 0.92 + i * 0.06;

            monthlyCostRepository.save(MonthlyCost.builder()
                    .route(route)
                    .costMonth(month)
                    .fuelCost(fuelBase.multiply(BigDecimal.valueOf(fluctuation)).setScale(2, java.math.RoundingMode.HALF_UP))
                    .driverWage(driverBase.multiply(BigDecimal.valueOf(fluctuation)).setScale(2, java.math.RoundingMode.HALF_UP))
                    .escortWage(escortBase.multiply(BigDecimal.valueOf(fluctuation)).setScale(2, java.math.RoundingMode.HALF_UP))
                    .maintenanceCost(maintBase.multiply(BigDecimal.valueOf(fluctuation + 0.03 * i)).setScale(2, java.math.RoundingMode.HALF_UP))
                    .insuranceCost(insBase.setScale(2, java.math.RoundingMode.HALF_UP))
                    .build());

            int trips = (int) (tripsBase * (0.88 + i * 0.08));
            BigDecimal mileage = mileageBase.multiply(BigDecimal.valueOf(0.9 + i * 0.07)).setScale(2, java.math.RoundingMode.HALF_UP);

            monthlyOperationRepository.save(MonthlyOperation.builder()
                    .route(route)
                    .operationMonth(month)
                    .studentTrips(trips)
                    .operatingMileage(mileage)
                    .build());
        }
    }

    private void seedSettlements(Route route, List<String> months, Township township) {
        for (int i = 0; i < months.size(); i++) {
            String month = months.get(i);
            MonthlyCost cost = monthlyCostRepository.findByRouteIdAndCostMonth(route.getId(), month).orElseThrow();
            MonthlyOperation op = monthlyOperationRepository.findByRouteIdAndOperationMonth(route.getId(), month).orElseThrow();

            SubsidyRateVersion rateVersion = subsidyRateVersionRepository.findEffectiveVersion(month).orElseThrow();
            BigDecimal ratePerStudent = rateVersion.getRatePerStudent();
            BigDecimal ratePerKm = rateVersion.getRatePerKm();

            BigDecimal totalCost = cost.getTotalCost();

            BigDecimal studentBasedSubsidy = ratePerStudent
                    .multiply(BigDecimal.valueOf(op.getStudentTrips()))
                    .setScale(2, java.math.RoundingMode.HALF_UP);
            BigDecimal kmBasedSubsidy = ratePerKm
                    .multiply(op.getOperatingMileage())
                    .setScale(2, java.math.RoundingMode.HALF_UP);
            BigDecimal approvedSubsidy = studentBasedSubsidy.max(kmBasedSubsidy).min(totalCost);

            SettlementStatus status;
            LocalDateTime confirmedAt = null;
            LocalDateTime disbursedAt = null;

            if (i == 0) {
                status = SettlementStatus.DISBURSED;
                confirmedAt = LocalDateTime.of(2026, 2, 5, 10, 0);
                disbursedAt = LocalDateTime.of(2026, 2, 20, 14, 30);
            } else if (i == 1) {
                status = SettlementStatus.CONFIRMED;
                confirmedAt = LocalDateTime.of(2026, 3, 6, 9, 15);
            } else {
                status = SettlementStatus.PENDING;
            }

            settlementRepository.save(Settlement.builder()
                    .route(route)
                    .settlementMonth(month)
                    .transportCompany(route.getTransportCompany())
                    .totalCost(totalCost)
                    .subsidyRatePerStudent(ratePerStudent)
                    .subsidyRatePerKm(ratePerKm)
                    .studentBasedSubsidy(studentBasedSubsidy)
                    .kmBasedSubsidy(kmBasedSubsidy)
                    .approvedSubsidy(approvedSubsidy)
                    .status(status)
                    .createdAt(LocalDateTime.of(2026, i + 1, 28, 8, 0))
                    .confirmedAt(confirmedAt)
                    .disbursedAt(disbursedAt)
                    .build());
        }
    }
}
