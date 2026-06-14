package com.buscost.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;

public final class AmountCalcUtil {

    public static final int DEFAULT_SCALE = 2;
    public static final RoundingMode DEFAULT_ROUNDING_MODE = RoundingMode.HALF_UP;

    private AmountCalcUtil() {
    }

    public static BigDecimal roundMoney(BigDecimal amount) {
        if (amount == null) {
            return BigDecimal.ZERO;
        }
        return amount.setScale(DEFAULT_SCALE, DEFAULT_ROUNDING_MODE);
    }

    public static BigDecimal multiplyAndRound(BigDecimal price, int quantity) {
        if (price == null) {
            return BigDecimal.ZERO;
        }
        return price.multiply(BigDecimal.valueOf(quantity))
                .setScale(DEFAULT_SCALE, DEFAULT_ROUNDING_MODE);
    }

    public static BigDecimal multiplyAndRound(BigDecimal price, BigDecimal quantity) {
        if (price == null || quantity == null) {
            return BigDecimal.ZERO;
        }
        return price.multiply(quantity)
                .setScale(DEFAULT_SCALE, DEFAULT_ROUNDING_MODE);
    }

    public static BigDecimal divideAndRound(BigDecimal total, int divisor) {
        if (total == null || divisor == 0) {
            return BigDecimal.ZERO;
        }
        return total.divide(BigDecimal.valueOf(divisor), DEFAULT_SCALE, DEFAULT_ROUNDING_MODE);
    }

    public static BigDecimal divideAndRound(BigDecimal total, BigDecimal divisor) {
        if (total == null || divisor == null || divisor.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return total.divide(divisor, DEFAULT_SCALE, DEFAULT_ROUNDING_MODE);
    }

    public static BigDecimal sumAmounts(Collection<BigDecimal> amounts) {
        if (amounts == null || amounts.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return amounts.stream()
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static BigDecimal calcStudentBasedSubsidy(BigDecimal ratePerStudent, int studentTrips) {
        return multiplyAndRound(ratePerStudent, studentTrips);
    }

    public static BigDecimal calcKmBasedSubsidy(BigDecimal ratePerKm, BigDecimal operatingMileage) {
        return multiplyAndRound(ratePerKm, operatingMileage);
    }

    public static BigDecimal calcApprovedSubsidy(BigDecimal studentBasedSubsidy,
                                                  BigDecimal kmBasedSubsidy,
                                                  BigDecimal totalCost) {
        BigDecimal studentBased = studentBasedSubsidy != null ? studentBasedSubsidy : BigDecimal.ZERO;
        BigDecimal kmBased = kmBasedSubsidy != null ? kmBasedSubsidy : BigDecimal.ZERO;
        BigDecimal cost = totalCost != null ? totalCost : BigDecimal.ZERO;
        return studentBased.max(kmBased).min(cost);
    }

    public static BigDecimal calcTotalCost(BigDecimal fuelCost,
                                           BigDecimal driverWage,
                                           BigDecimal escortWage,
                                           BigDecimal maintenanceCost,
                                           BigDecimal insuranceCost) {
        BigDecimal fuel = fuelCost != null ? fuelCost : BigDecimal.ZERO;
        BigDecimal driver = driverWage != null ? driverWage : BigDecimal.ZERO;
        BigDecimal escort = escortWage != null ? escortWage : BigDecimal.ZERO;
        BigDecimal maintenance = maintenanceCost != null ? maintenanceCost : BigDecimal.ZERO;
        BigDecimal insurance = insuranceCost != null ? insuranceCost : BigDecimal.ZERO;
        return fuel.add(driver).add(escort).add(maintenance).add(insurance);
    }

    public static SubsidyCalculation calcFullSubsidy(BigDecimal totalCost,
                                                     int studentTrips,
                                                     BigDecimal operatingMileage,
                                                     BigDecimal ratePerStudent,
                                                     BigDecimal ratePerKm) {
        BigDecimal cost = totalCost != null ? totalCost : BigDecimal.ZERO;

        BigDecimal costPerStudent = BigDecimal.ZERO;
        BigDecimal costPerKm = BigDecimal.ZERO;
        BigDecimal studentBasedSubsidy = BigDecimal.ZERO;
        BigDecimal kmBasedSubsidy = BigDecimal.ZERO;

        if (studentTrips > 0) {
            costPerStudent = divideAndRound(cost, studentTrips);
            studentBasedSubsidy = calcStudentBasedSubsidy(ratePerStudent, studentTrips);
        }

        if (operatingMileage != null && operatingMileage.compareTo(BigDecimal.ZERO) > 0) {
            costPerKm = divideAndRound(cost, operatingMileage);
            kmBasedSubsidy = calcKmBasedSubsidy(ratePerKm, operatingMileage);
        }

        BigDecimal approvedSubsidy = calcApprovedSubsidy(studentBasedSubsidy, kmBasedSubsidy, cost);

        return new SubsidyCalculation(
                costPerStudent,
                costPerKm,
                studentBasedSubsidy,
                kmBasedSubsidy,
                approvedSubsidy
        );
    }

    public static class SubsidyCalculation {
        private final BigDecimal costPerStudent;
        private final BigDecimal costPerKm;
        private final BigDecimal studentBasedSubsidy;
        private final BigDecimal kmBasedSubsidy;
        private final BigDecimal approvedSubsidy;

        public SubsidyCalculation(BigDecimal costPerStudent,
                                  BigDecimal costPerKm,
                                  BigDecimal studentBasedSubsidy,
                                  BigDecimal kmBasedSubsidy,
                                  BigDecimal approvedSubsidy) {
            this.costPerStudent = costPerStudent;
            this.costPerKm = costPerKm;
            this.studentBasedSubsidy = studentBasedSubsidy;
            this.kmBasedSubsidy = kmBasedSubsidy;
            this.approvedSubsidy = approvedSubsidy;
        }

        public BigDecimal getCostPerStudent() {
            return costPerStudent;
        }

        public BigDecimal getCostPerKm() {
            return costPerKm;
        }

        public BigDecimal getStudentBasedSubsidy() {
            return studentBasedSubsidy;
        }

        public BigDecimal getKmBasedSubsidy() {
            return kmBasedSubsidy;
        }

        public BigDecimal getApprovedSubsidy() {
            return approvedSubsidy;
        }
    }
}
