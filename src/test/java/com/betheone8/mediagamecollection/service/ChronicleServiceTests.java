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
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChronicleServiceTests {

    @Mock
    private CollectionItemRepository collectionItemRepository;

    @Mock
    private ExperienceLogRepository experienceLogRepository;

    @InjectMocks
    private ChronicleService chronicleService;

    @Test
    void buildsLifetimeYearsAndTimelineFromAllThreeMomentTypes() {
        CollectionItem book = item(
                MediaType.BOOK,
                LocalDateTime.of(2023, 2, 1, 9, 0),
                LocalDate.of(2025, 5, 2),
                new BigDecimal("9.0")
        );
        CollectionItem game = item(
                MediaType.GAME,
                LocalDateTime.of(2024, 3, 4, 10, 0),
                null,
                null
        );
        ExperienceLog note = mock(ExperienceLog.class);
        when(note.getRecordedAt()).thenReturn(LocalDateTime.of(2024, 8, 7, 20, 30));
        when(note.getCollectionItem()).thenReturn(game);
        when(note.getContent()).thenReturn("这一段旅程值得记住");
        when(collectionItemRepository.findAllByOrderByUpdatedAtDesc()).thenReturn(List.of(game, book));
        when(experienceLogRepository.findAllByOrderByRecordedAtDesc()).thenReturn(List.of(note));

        CollectionChronicle chronicle = chronicleService.getChronicle();

        assertTrue(chronicle.hasActivity());
        assertEquals(2, chronicle.totalWorks());
        assertEquals(1, chronicle.completedWorks());
        assertEquals(1, chronicle.noteCount());
        assertEquals(4, chronicle.totalMoments());
        assertEquals(1, chronicle.mediaTypeCounts().get(MediaType.BOOK));
        assertEquals(1, chronicle.mediaTypeCounts().get(MediaType.GAME));
        assertEquals(List.of(2025, 2024, 2023), chronicle.years().stream().map(ChronicleYear::year).toList());
        assertEquals(1, chronicle.years().getFirst().completedCount());
        assertEquals(2, chronicle.years().get(1).momentCount());
        assertEquals(100, chronicle.years().get(1).intensity());
        assertSame(game, chronicle.years().get(1).representative());
        assertEquals(ReviewMomentType.COMPLETED, chronicle.moments().getFirst().type());
        assertEquals("这一段旅程值得记住", chronicle.moments().get(1).summary());
        assertEquals(LocalDateTime.of(2023, 2, 1, 9, 0), chronicle.firstMoment());
        assertEquals(LocalDateTime.of(2025, 5, 2, 12, 0), chronicle.latestMoment());
        assertEquals(3, chronicle.spanYears());
    }

    @Test
    void returnsGuidedEmptyChronicleWhenArchiveHasNoWorksOrNotes() {
        when(collectionItemRepository.findAllByOrderByUpdatedAtDesc()).thenReturn(List.of());
        when(experienceLogRepository.findAllByOrderByRecordedAtDesc()).thenReturn(List.of());

        CollectionChronicle chronicle = chronicleService.getChronicle();

        assertFalse(chronicle.hasActivity());
        assertEquals(0, chronicle.totalMoments());
        assertEquals(4, chronicle.mediaTypeCounts().size());
        assertTrue(chronicle.years().isEmpty());
        assertTrue(chronicle.moments().isEmpty());
        assertNull(chronicle.firstMoment());
        assertNull(chronicle.latestMoment());
        assertEquals(0, chronicle.spanYears());
    }

    @Test
    void limitsRenderedMomentsButKeepsExactLifetimeCounts() {
        List<CollectionItem> items = new ArrayList<>();
        for (int index = 0; index < 100; index++) {
            CollectionItem item = mock(CollectionItem.class);
            LocalDateTime createdAt = LocalDateTime.of(2026, 1, 1, 0, 0).plusHours(index);
            when(item.getCreatedAt()).thenReturn(createdAt);
            when(item.getFinishDate()).thenReturn(null);
            when(item.getMediaType()).thenReturn(MediaType.BOOK);
            when(item.getRating()).thenReturn(null);
            when(item.getUpdatedAt()).thenReturn(createdAt);
            items.add(item);
        }
        when(collectionItemRepository.findAllByOrderByUpdatedAtDesc()).thenReturn(items);
        when(experienceLogRepository.findAllByOrderByRecordedAtDesc()).thenReturn(List.of());

        CollectionChronicle chronicle = chronicleService.getChronicle();

        assertEquals(100, chronicle.totalMoments());
        assertEquals(ChronicleService.MOMENT_LIMIT, chronicle.moments().size());
        assertEquals(4, chronicle.hiddenMomentCount());
        assertEquals(100, chronicle.years().getFirst().momentCount());
    }

    private static CollectionItem item(
            MediaType mediaType,
            LocalDateTime createdAt,
            LocalDate finishDate,
            BigDecimal rating
    ) {
        CollectionItem item = mock(CollectionItem.class);
        when(item.getMediaType()).thenReturn(mediaType);
        when(item.getCreatedAt()).thenReturn(createdAt);
        when(item.getFinishDate()).thenReturn(finishDate);
        if (finishDate != null) {
            when(item.getRating()).thenReturn(rating);
        }
        return item;
    }
}
