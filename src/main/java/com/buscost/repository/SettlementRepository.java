package com.buscost.repository;

import com.buscost.entity.Settlement;
import com.buscost.entity.Settlement.SettlementStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SettlementRepository extends JpaRepository<Settlement, Long> {
    Optional<Settlement> findByRouteIdAndSettlementMonth(Long routeId, String settlementMonth);
    List<Settlement> findByRouteId(Long routeId);
    List<Settlement> findBySettlementMonth(String settlementMonth);
    List<Settlement> findByStatus(SettlementStatus status);
    List<Settlement> findByRouteIdInAndSettlementMonth(List<Long> routeIds, String settlementMonth);
}
