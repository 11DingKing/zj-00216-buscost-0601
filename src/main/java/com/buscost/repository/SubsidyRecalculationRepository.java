package com.buscost.repository;

import com.buscost.entity.SubsidyRecalculation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubsidyRecalculationRepository extends JpaRepository<SubsidyRecalculation, Long> {

    List<SubsidyRecalculation> findByBatchIdOrderByMonthAscRouteIdAsc(String batchId);

    List<SubsidyRecalculation> findByRouteIdAndMonthOrderByRecalculatedAtDesc(Long routeId, String month);

    List<SubsidyRecalculation> findAllByOrderByRecalculatedAtDesc();
}
