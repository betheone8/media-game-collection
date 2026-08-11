package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.repository.CollectionItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DiscoveryServiceTests {

    @Mock
    private CollectionItemRepository collectionItemRepository;

    @InjectMocks
    private DiscoveryService discoveryService;

    @Test
    void curatesExplainableRailsAndStableDailyFeature() {
        CollectionItem active = item(11L, CollectionStatus.IN_PROGRESS, null, null);
        CollectionItem held = item(12L, CollectionStatus.ON_HOLD, "8.0", null);
        CollectionItem oldCompleted = item(13L, CollectionStatus.COMPLETED, "9.0", LocalDate.of(2022, 2, 2));
        CollectionItem newCompleted = item(14L, CollectionStatus.COMPLETED, null, LocalDate.of(2025, 5, 5));
        when(collectionItemRepository.findAllByOrderByUpdatedAtDesc())
                .thenReturn(List.of(active, held, newCompleted, oldCompleted));

        LocalDate date = LocalDate.of(2026, 8, 11);
        DiscoveryShelf first = discoveryService.getDiscovery(7, date);
        DiscoveryShelf repeated = discoveryService.getDiscovery(7, date);

        assertTrue(first.hasItems());
        assertEquals(4, first.totalCount());
        assertSame(first.featured(), repeated.featured());
        assertEquals(List.of(active, held), first.continueItems());
        assertEquals(List.of(oldCompleted, newCompleted), first.revisitItems());
        assertEquals(List.of(active, newCompleted), first.unratedItems());
        assertEquals(3, first.surpriseItems().size());
        assertFalse(first.surpriseItems().contains(first.featured()));
        assertFalse(first.featuredReason().isBlank());
        assertEquals(8, first.nextSeed());
    }

    @Test
    void returnsGuidedEmptyShelfAndNormalizesSeed() {
        when(collectionItemRepository.findAllByOrderByUpdatedAtDesc()).thenReturn(List.of());

        DiscoveryShelf shelf = discoveryService.getDiscovery(-1, LocalDate.of(2026, 8, 11));

        assertFalse(shelf.hasItems());
        assertEquals(9_999, shelf.seed());
        assertEquals(0, shelf.nextSeed());
        assertTrue(shelf.continueItems().isEmpty());
        assertTrue(shelf.surpriseItems().isEmpty());
    }

    private static CollectionItem item(
            long id,
            CollectionStatus status,
            String rating,
            LocalDate finishDate
    ) {
        CollectionItem item = mock(CollectionItem.class);
        when(item.getId()).thenReturn(id);
        when(item.getCollectionStatus()).thenReturn(status);
        when(item.getRating()).thenReturn(rating == null ? null : new BigDecimal(rating));
        if (finishDate != null) {
            when(item.getFinishDate()).thenReturn(finishDate);
        }
        return item;
    }
}
