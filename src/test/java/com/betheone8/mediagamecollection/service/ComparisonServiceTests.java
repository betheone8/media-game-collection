package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.BookDetail;
import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.GameDetail;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.domain.Tag;
import com.betheone8.mediagamecollection.repository.CollectionItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ComparisonServiceTests {

    @Mock
    private CollectionItemRepository collectionItemRepository;

    @InjectMocks
    private ComparisonService comparisonService;

    @Test
    void comparesUniversalFactsTypeDossiersAndTagRelationships() {
        Tag shared = tag("科幻");
        Tag leftOnly = tag("纸上世界");
        Tag rightOnly = tag("开放世界");
        CollectionItem book = item(11L, "星海之书", MediaType.BOOK, "9.0", "纸质书", shared, leftOnly);
        CollectionItem game = item(12L, "星海远征", MediaType.GAME, "9.0", "PC", shared, rightOnly);
        BookDetail bookDetail = mock(BookDetail.class);
        when(bookDetail.getAuthor()).thenReturn("林舟");
        when(bookDetail.getTotalPages()).thenReturn(420);
        when(bookDetail.getCurrentPages()).thenReturn(420);
        when(book.getBookDetail()).thenReturn(bookDetail);
        GameDetail gameDetail = mock(GameDetail.class);
        when(gameDetail.getDeveloper()).thenReturn("North Studio");
        when(gameDetail.getProgressPercent()).thenReturn(86);
        when(gameDetail.getCompleted()).thenReturn(false);
        when(game.getGameDetail()).thenReturn(gameDetail);
        when(collectionItemRepository.findAllByOrderByUpdatedAtDesc()).thenReturn(List.of(game, book));
        when(collectionItemRepository.findWithDetailsById(11L)).thenReturn(Optional.of(book));
        when(collectionItemRepository.findWithDetailsById(12L)).thenReturn(Optional.of(game));

        ItemComparison comparison = comparisonService.compare(11L, 12L);

        assertTrue(comparison.ready());
        assertEquals(2, comparison.options().size());
        assertEquals(List.of("科幻"), comparison.sharedTags());
        assertEquals(List.of("纸上世界"), comparison.leftOnlyTags());
        assertEquals(List.of("开放世界"), comparison.rightOnlyTags());
        assertTrue(comparison.commonFacts().stream()
                .anyMatch(fact -> fact.label().equals("我的评分") && fact.shared()));
        assertTrue(comparison.commonFacts().stream()
                .anyMatch(fact -> fact.label().equals("媒体类型") && !fact.shared()));
        assertTrue(comparison.left().facts().stream()
                .anyMatch(fact -> fact.label().equals("阅读进度") && fact.value().equals("420 / 420 页")));
        assertTrue(comparison.right().facts().stream()
                .anyMatch(fact -> fact.label().equals("游戏进度") && fact.value().equals("86 %")));
        assertTrue(comparison.sharedSignalCount() >= 3);
        assertTrue(comparison.differenceCount() >= 3);
    }

    @Test
    void keepsPartialAndSameSelectionAsGuidedStates() {
        CollectionItem book = item(21L, "独自成册", MediaType.BOOK, null, null);
        when(collectionItemRepository.findAllByOrderByUpdatedAtDesc()).thenReturn(List.of(book));
        when(collectionItemRepository.findWithDetailsById(21L)).thenReturn(Optional.of(book));

        ItemComparison partial = comparisonService.compare(21L, null);
        ItemComparison same = comparisonService.compare(21L, 21L);

        assertFalse(partial.ready());
        assertFalse(partial.sameSelection());
        assertFalse(same.ready());
        assertTrue(same.sameSelection());
        assertEquals(0, same.sharedSignalCount());
        assertEquals(0, same.differenceCount());
    }

    @Test
    void rejectsUnknownSelectedItem() {
        when(collectionItemRepository.findAllByOrderByUpdatedAtDesc()).thenReturn(List.of());
        when(collectionItemRepository.findWithDetailsById(404L)).thenReturn(Optional.empty());

        assertThrows(CollectionItemNotFoundException.class, () -> comparisonService.compare(404L, null));
    }

    private static CollectionItem item(
            long id,
            String title,
            MediaType mediaType,
            String rating,
            String platform,
            Tag... tags
    ) {
        CollectionItem item = mock(CollectionItem.class);
        lenient().when(item.getId()).thenReturn(id);
        lenient().when(item.getTitle()).thenReturn(title);
        lenient().when(item.getMediaType()).thenReturn(mediaType);
        lenient().when(item.getCollectionStatus()).thenReturn(CollectionStatus.COMPLETED);
        lenient().when(item.getRating()).thenReturn(rating == null ? null : new BigDecimal(rating));
        lenient().when(item.getPlatform()).thenReturn(platform);
        lenient().when(item.getStartDate()).thenReturn(LocalDate.of(2026, 1, 2));
        lenient().when(item.getFinishDate()).thenReturn(LocalDate.of(2026, 4, 5));
        lenient().when(item.getCreatedAt()).thenReturn(LocalDateTime.of(2026, 1, 1, 10, 30));
        lenient().when(item.getUpdatedAt()).thenReturn(LocalDateTime.of(2026, 8, 11, 12, 0));
        lenient().when(item.getTags()).thenReturn(new LinkedHashSet<>(List.of(tags)));
        return item;
    }

    private static Tag tag(String name) {
        Tag tag = mock(Tag.class);
        when(tag.getName()).thenReturn(name);
        return tag;
    }
}
