package com.buscost.repository;

import com.buscost.entity.MonthlyCost;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MonthlyCostRepository extends JpaRepository<MonthlyCost, Long> {
    Optional<MonthlyCost> findByRouteIdAndCostMonth(Long routeId, String costMonth);
    List<MonthlyCost> findByRouteId(Long routeId);
    List<MonthlyCost> findByCostMonth(String costMonth);
    List<MonthlyCost> findByRouteIdInAndCostMonth(List<Long> routeIds, String costMonth);
}
