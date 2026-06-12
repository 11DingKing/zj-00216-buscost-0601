package com.buscost.repository;

import com.buscost.entity.SubsidyRateVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SubsidyRateVersionRepository extends JpaRepository<SubsidyRateVersion, Long> {

    List<SubsidyRateVersion> findAllByOrderByEffectiveFromDesc();

    @Query("SELECT v FROM SubsidyRateVersion v WHERE v.effectiveFrom <= :month AND (v.effectiveTo IS NULL OR v.effectiveTo >= :month) ORDER BY v.effectiveFrom DESC")
    List<SubsidyRateVersion> findEffectiveVersions(@Param("month") String month);

    default Optional<SubsidyRateVersion> findEffectiveVersion(String month) {
        List<SubsidyRateVersion> versions = findEffectiveVersions(month);
        return versions.isEmpty() ? Optional.empty() : Optional.of(versions.get(0));
    }
}
