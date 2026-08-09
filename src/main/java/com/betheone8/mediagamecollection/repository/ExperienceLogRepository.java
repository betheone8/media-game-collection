package com.betheone8.mediagamecollection.repository;

import com.betheone8.mediagamecollection.domain.ExperienceLog;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExperienceLogRepository extends JpaRepository<ExperienceLog, Long> {

    @EntityGraph(attributePaths = "collectionItem")
    List<ExperienceLog> findTop5ByOrderByRecordedAtDesc();
}
