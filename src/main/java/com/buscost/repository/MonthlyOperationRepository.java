package com.buscost.repository;

import com.buscost.entity.MonthlyOperation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MonthlyOperationRepository extends JpaRepository<MonthlyOperation, Long> {
    Optional<MonthlyOperation> findByRouteIdAndOperationMonth(Long routeId, String operationMonth);
    List<MonthlyOperation> findByRouteId(Long routeId);
    List<MonthlyOperation> findByOperationMonth(String operationMonth);
    List<MonthlyOperation> findByRouteIdInAndOperationMonth(List<Long> routeIds, String operationMonth);
}
