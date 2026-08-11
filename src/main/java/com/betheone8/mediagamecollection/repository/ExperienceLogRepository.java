package com.betheone8.mediagamecollection.repository;

import com.betheone8.mediagamecollection.domain.ExperienceLog;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.Query;

public interface ExperienceLogRepository extends JpaRepository<ExperienceLog, Long> {

    @EntityGraph(attributePaths = "collectionItem")
    List<ExperienceLog> findTop5ByOrderByRecordedAtDesc();

    @EntityGraph(attributePaths = "collectionItem")
    List<ExperienceLog> findAllByOrderByRecordedAtDesc();

    @EntityGraph(attributePaths = "collectionItem")
    List<ExperienceLog> findAllByRecordedAtGreaterThanEqualAndRecordedAtLessThanOrderByRecordedAtDesc(
            LocalDateTime start,
            LocalDateTime end
    );

    @Query("select distinct year(e.recordedAt) from ExperienceLog e order by year(e.recordedAt) desc")
    List<Integer> findDistinctRecordedYears();
}
