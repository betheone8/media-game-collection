package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.ExperienceLog;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.repository.CollectionItemRepository;
import com.betheone8.mediagamecollection.repository.ExperienceLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnnualReviewServiceTests {

    @Mock
    private CollectionItemRepository collectionItemRepository;

    @Mock
    private ExperienceLogRepository experienceLogRepository;

    @InjectMocks
    private AnnualReviewService annualReviewService;

    @Test
    void buildsAnnualReviewFromAddedCompletedAndRecordedActivity() {
        CollectionItem book = item(
                MediaType.BOOK, "9.0",
                LocalDate.of(2025, 3, 10), LocalDateTime.of(2025, 1, 4, 9, 30)
        );
        CollectionItem game = item(
                MediaType.GAME, "7.0",
                LocalDate.of(2025, 3, 20), LocalDateTime.of(2025, 2, 2, 20, 0)
        );
        ExperienceLog note = mock(ExperienceLog.class);
        when(note.getRecordedAt()).thenReturn(LocalDateTime.of(2025, 4, 8, 21, 15));
        when(note.getCollectionItem()).thenReturn(book);
        when(note.getContent()).thenReturn("这一页值得再读一次");

        when(collectionItemRepository.findAllByFinishDateBetweenOrderByFinishDateDesc(
                LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31)
        )).thenReturn(List.of(game, book));
        when(collectionItemRepository.findAllByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDesc(
                LocalDateTime.of(2025, 1, 1, 0, 0), LocalDateTime.of(2026, 1, 1, 0, 0)
        )).thenReturn(List.of(game, book));
        when(experienceLogRepository.findAllByRecordedAtGreaterThanEqualAndRecordedAtLessThanOrderByRecordedAtDesc(
                LocalDateTime.of(2025, 1, 1, 0, 0), LocalDateTime.of(2026, 1, 1, 0, 0)
        )).thenReturn(List.of(note));
        when(collectionItemRepository.countCompletedByYear()).thenReturn(List.<Object[]>of(new Object[]{2024, 1L}));
        when(collectionItemRepository.findDistinctCreatedYears()).thenReturn(List.of(2023));
        when(experienceLogRepository.findDistinctRecordedYears()).thenReturn(List.of(2022));

        AnnualReview review = annualReviewService.getReview(2025);

        assertEquals(2025, review.year());
        assertTrue(review.hasActivity());
        assertEquals(2, review.addedCount());
        assertEquals(2, review.completedCount());
        assertEquals(1, review.noteCount());
        assertEquals(new BigDecimal("8.0"), review.averageRating());
        assertEquals(1, review.mediaTypeCounts().get(MediaType.BOOK));
        assertEquals(1, review.mediaTypeCounts().get(MediaType.GAME));
        assertEquals(0, review.mediaTypeCounts().get(MediaType.MOVIE));
        assertEquals(2, review.monthlyCompletions().get(2).count());
        assertEquals(2, review.maxMonthlyCount());
        assertSame(book, review.highlights().getFirst());
        assertEquals(ReviewMomentType.NOTE, review.moments().getFirst().type());
        assertEquals("这一页值得再读一次", review.moments().getFirst().summary());
        assertEquals(Year.now().getValue(), review.availableYears().getFirst());
        assertTrue(review.availableYears().containsAll(List.of(2025, 2024, 2023, 2022)));
    }

    @Test
    void returnsCompleteEmptyYearStructureWhenThereIsNoActivity() {
        when(collectionItemRepository.findAllByFinishDateBetweenOrderByFinishDateDesc(
                LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31)
        )).thenReturn(List.of());
        when(collectionItemRepository.findAllByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDesc(
                LocalDateTime.of(2024, 1, 1, 0, 0), LocalDateTime.of(2025, 1, 1, 0, 0)
        )).thenReturn(List.of());
        when(experienceLogRepository.findAllByRecordedAtGreaterThanEqualAndRecordedAtLessThanOrderByRecordedAtDesc(
                LocalDateTime.of(2024, 1, 1, 0, 0), LocalDateTime.of(2025, 1, 1, 0, 0)
        )).thenReturn(List.of());
        when(collectionItemRepository.countCompletedByYear()).thenReturn(List.of());
        when(collectionItemRepository.findDistinctCreatedYears()).thenReturn(List.of());
        when(experienceLogRepository.findDistinctRecordedYears()).thenReturn(List.of());

        AnnualReview review = annualReviewService.getReview(2024);

        assertFalse(review.hasActivity());
        assertNull(review.averageRating());
        assertEquals(12, review.monthlyCompletions().size());
        assertEquals("1月", review.monthlyCompletions().getFirst().label());
        assertEquals("12月", review.monthlyCompletions().getLast().label());
        assertEquals(0, review.maxMonthlyCount());
        assertEquals(4, review.mediaTypeCounts().size());
        assertTrue(review.highlights().isEmpty());
        assertTrue(review.moments().isEmpty());
        assertTrue(review.availableYears().contains(2024));
        assertTrue(review.availableYears().contains(Year.now().getValue()));
    }

    private static CollectionItem item(
            MediaType mediaType,
            String rating,
            LocalDate finishDate,
            LocalDateTime createdAt
    ) {
        CollectionItem item = mock(CollectionItem.class);
        when(item.getMediaType()).thenReturn(mediaType);
        when(item.getRating()).thenReturn(new BigDecimal(rating));
        when(item.getFinishDate()).thenReturn(finishDate);
        when(item.getCreatedAt()).thenReturn(createdAt);
        return item;
    }
}
