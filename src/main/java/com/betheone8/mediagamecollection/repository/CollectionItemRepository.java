package com.betheone8.mediagamecollection.repository;

import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.MediaType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public interface CollectionItemRepository extends JpaRepository<CollectionItem, Long>,
        JpaSpecificationExecutor<CollectionItem> {

    List<CollectionItem> findAllByOrderByUpdatedAtDesc();

    @EntityGraph(attributePaths = "tags")
    @Query("select distinct c from CollectionItem c order by c.updatedAt desc")
    List<CollectionItem> findAllWithTagsOrderByUpdatedAtDesc();

    List<CollectionItem> findAllByTags_Id(Long tagId);

    @EntityGraph(attributePaths = "tags")
    List<CollectionItem> findAllByTags_IdOrderByUpdatedAtDesc(Long tagId);

    boolean existsByMediaTypeAndTitle(MediaType mediaType, String title);

    long countByMediaType(MediaType mediaType);

    long countByCollectionStatus(CollectionStatus collectionStatus);

    @Query("select c.rating from CollectionItem c where c.rating is not null")
    List<BigDecimal> findAllRatings();

    @Query("select c.platform from CollectionItem c where c.platform is not null and c.platform <> ''")
    List<String> findAllPlatforms();

    @Query("""
            select year(c.finishDate) as completionYear, count(c)
            from CollectionItem c
            where c.finishDate is not null
            group by year(c.finishDate)
            order by completionYear
            """)
    List<Object[]> countCompletedByYear();

    List<CollectionItem> findTop5ByOrderByCreatedAtDesc();

    List<CollectionItem> findTop5ByFinishDateIsNotNullOrderByFinishDateDesc();

    List<CollectionItem> findAllByFinishDateBetweenOrderByFinishDateDesc(LocalDate start, LocalDate end);

    List<CollectionItem> findAllByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDesc(
            LocalDateTime start,
            LocalDateTime end
    );

    @Query("select distinct year(c.createdAt) from CollectionItem c order by year(c.createdAt) desc")
    List<Integer> findDistinctCreatedYears();

    @EntityGraph(attributePaths = {"tags", "experienceLogs"})
    @Query("select c from CollectionItem c where c.id = :id")
    Optional<CollectionItem> findWithDetailsById(@Param("id") Long id);
}
