package com.betheone8.mediagamecollection.repository;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CollectionItemRepository extends JpaRepository<CollectionItem, Long>,
        JpaSpecificationExecutor<CollectionItem> {

    List<CollectionItem> findAllByOrderByUpdatedAtDesc();

    List<CollectionItem> findAllByTags_Id(Long tagId);

    @EntityGraph(attributePaths = {"tags", "experienceLogs"})
    @Query("select c from CollectionItem c where c.id = :id")
    Optional<CollectionItem> findWithDetailsById(@Param("id") Long id);
}
