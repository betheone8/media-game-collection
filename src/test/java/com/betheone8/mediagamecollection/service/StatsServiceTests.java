package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.repository.CollectionItemRepository;
import com.betheone8.mediagamecollection.repository.ExperienceLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatsServiceTests {

    @Mock
    private CollectionItemRepository collectionItemRepository;

    @Mock
    private ExperienceLogRepository experienceLogRepository;

    @InjectMocks
    private StatsService statsService;

    @Test
    void buildsDashboardStatsFromAggregations() {
        when(collectionItemRepository.count()).thenReturn(5L);
        when(collectionItemRepository.countByMediaType(MediaType.BOOK)).thenReturn(2L);
        when(collectionItemRepository.countByMediaType(MediaType.MOVIE)).thenReturn(1L);
        when(collectionItemRepository.countByMediaType(MediaType.SERIES)).thenReturn(0L);
        when(collectionItemRepository.countByMediaType(MediaType.GAME)).thenReturn(2L);
        when(collectionItemRepository.countByCollectionStatus(CollectionStatus.WISHLIST)).thenReturn(0L);
        when(collectionItemRepository.countByCollectionStatus(CollectionStatus.OWNED)).thenReturn(0L);
        when(collectionItemRepository.countByCollectionStatus(CollectionStatus.IN_PROGRESS)).thenReturn(3L);
        when(collectionItemRepository.countByCollectionStatus(CollectionStatus.COMPLETED)).thenReturn(2L);
        when(collectionItemRepository.countByCollectionStatus(CollectionStatus.ON_HOLD)).thenReturn(0L);
        when(collectionItemRepository.countByCollectionStatus(CollectionStatus.DROPPED)).thenReturn(0L);
        when(collectionItemRepository.findAllRatings()).thenReturn(List.of(
                new BigDecimal("1.5"),
                new BigDecimal("3.5"),
                new BigDecimal("5.5"),
                new BigDecimal("7.5"),
                new BigDecimal("9.5"),
                new BigDecimal("10.0")
        ));
        when(collectionItemRepository.findAllPlatforms()).thenReturn(List.of("PC", "PC", "Steam", "Switch"));
        when(collectionItemRepository.countCompletedByYear()).thenReturn(List.of(
                new Object[]{2026, 3L},
                new Object[]{2025, 2L}
        ));
        when(collectionItemRepository.findTop5ByOrderByCreatedAtDesc()).thenReturn(List.of());
        when(collectionItemRepository.findTop5ByFinishDateIsNotNullOrderByFinishDateDesc()).thenReturn(List.of());
        when(experienceLogRepository.findTop5ByOrderByRecordedAtDesc()).thenReturn(List.of());

        DashboardStats stats = statsService.getDashboardStats();

        assertEquals(5L, stats.totalCount());
        assertEquals(2L, stats.mediaTypeCounts().get(MediaType.BOOK));
        assertEquals(2L, stats.statusCounts().get(CollectionStatus.COMPLETED));
        assertEquals(1L, stats.ratingBuckets().get(0).count());
        assertEquals(2L, stats.ratingBuckets().get(4).count());
        assertEquals("PC", stats.platformCounts().get(0).name());
        assertEquals(2L, stats.platformCounts().get(0).count());
        assertEquals(2025, stats.yearlyCompletions().get(0).year());
        assertEquals(3L, stats.yearlyCompletions().get(1).count());
    }

    @Test
    void returnsEmptyStatsWhenCollectionIsEmpty() {
        when(collectionItemRepository.count()).thenReturn(0L);
        when(collectionItemRepository.countByMediaType(MediaType.BOOK)).thenReturn(0L);
        when(collectionItemRepository.countByMediaType(MediaType.MOVIE)).thenReturn(0L);
        when(collectionItemRepository.countByMediaType(MediaType.SERIES)).thenReturn(0L);
        when(collectionItemRepository.countByMediaType(MediaType.GAME)).thenReturn(0L);
        when(collectionItemRepository.countByCollectionStatus(CollectionStatus.WISHLIST)).thenReturn(0L);
        when(collectionItemRepository.countByCollectionStatus(CollectionStatus.OWNED)).thenReturn(0L);
        when(collectionItemRepository.countByCollectionStatus(CollectionStatus.IN_PROGRESS)).thenReturn(0L);
        when(collectionItemRepository.countByCollectionStatus(CollectionStatus.COMPLETED)).thenReturn(0L);
        when(collectionItemRepository.countByCollectionStatus(CollectionStatus.ON_HOLD)).thenReturn(0L);
        when(collectionItemRepository.countByCollectionStatus(CollectionStatus.DROPPED)).thenReturn(0L);
        when(collectionItemRepository.findAllRatings()).thenReturn(List.of());
        when(collectionItemRepository.findAllPlatforms()).thenReturn(List.of());
        when(collectionItemRepository.countCompletedByYear()).thenReturn(List.of());
        when(collectionItemRepository.findTop5ByOrderByCreatedAtDesc()).thenReturn(List.of());
        when(collectionItemRepository.findTop5ByFinishDateIsNotNullOrderByFinishDateDesc()).thenReturn(List.of());
        when(experienceLogRepository.findTop5ByOrderByRecordedAtDesc()).thenReturn(List.of());

        DashboardStats stats = statsService.getDashboardStats();

        assertEquals(0L, stats.totalCount());
        assertEquals(5, stats.ratingBuckets().size());
        assertEquals(0L, stats.ratingBuckets().stream().mapToLong(RatingBucket::count).sum());
        assertEquals(0, stats.platformCounts().size());
        assertEquals(0, stats.yearlyCompletions().size());
    }
}
