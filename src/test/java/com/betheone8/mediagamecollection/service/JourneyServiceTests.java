package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.BookDetail;
import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.GameDetail;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.domain.ScreenDetail;
import com.betheone8.mediagamecollection.repository.CollectionItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JourneyServiceTests {

    @Mock
    private CollectionItemRepository collectionItemRepository;

    @InjectMocks
    private JourneyService journeyService;

    @Test
    void buildsCrossMediaProgressWithoutInventingMoviePercentages() {
        CollectionItem book = item("深海书页", MediaType.BOOK, CollectionStatus.IN_PROGRESS);
        BookDetail bookDetail = new BookDetail(book);
        bookDetail.setCurrentPages(225);
        bookDetail.setTotalPages(300);
        book.setBookDetail(bookDetail);

        CollectionItem series = item("十二集航线", MediaType.SERIES, CollectionStatus.IN_PROGRESS);
        ScreenDetail screenDetail = new ScreenDetail(series);
        screenDetail.setCurrentEpisode(3);
        screenDetail.setTotalEpisodes(12);
        series.setScreenDetail(screenDetail);

        CollectionItem game = item("半途星港", MediaType.GAME, CollectionStatus.ON_HOLD);
        GameDetail gameDetail = new GameDetail(game);
        gameDetail.setProgressPercent(80);
        game.setGameDetail(gameDetail);

        CollectionItem movie = item("没有刻度的电影", MediaType.MOVIE, CollectionStatus.IN_PROGRESS);
        when(collectionItemRepository.findAllByOrderByUpdatedAtDesc())
                .thenReturn(List.of(book, series, game, movie));

        JourneyDashboard dashboard = journeyService.getDashboard();

        assertTrue(dashboard.hasCollection());
        assertTrue(dashboard.hasActive());
        assertEquals(3, dashboard.underwayCount());
        assertEquals(1, dashboard.heldCount());
        assertEquals(3, dashboard.measuredCount());
        assertEquals(2, dashboard.nearFinishCount());
        assertEquals(60, dashboard.averageProgress());
        assertSame(game, dashboard.focus().item());
        assertEquals(75, dashboard.activeItems().get(0).progressPercent());
        assertEquals("225 / 300 页", dashboard.activeItems().get(0).progressLabel());
        assertEquals(25, dashboard.activeItems().get(1).progressPercent());
        assertEquals(80, dashboard.activeItems().get(2).progressPercent());
        assertNull(dashboard.activeItems().get(3).progressPercent());
        assertEquals("以完成状态记录抵达", dashboard.activeItems().get(3).progressLabel());
    }

    @Test
    void keepsUnmeasuredActiveItemsAndShowsRecentCompleted() {
        CollectionItem heldBook = item("只记页码", MediaType.BOOK, CollectionStatus.ON_HOLD);
        BookDetail bookDetail = new BookDetail(heldBook);
        bookDetail.setCurrentPages(40);
        heldBook.setBookDetail(bookDetail);
        CollectionItem completed = item("抵达作品", MediaType.GAME, CollectionStatus.COMPLETED);
        GameDetail gameDetail = new GameDetail(completed);
        gameDetail.setPlaytimeHours(new BigDecimal("18.0"));
        completed.setGameDetail(gameDetail);
        when(collectionItemRepository.findAllByOrderByUpdatedAtDesc())
                .thenReturn(List.of(heldBook, completed));

        JourneyDashboard dashboard = journeyService.getDashboard();

        assertEquals(0, dashboard.measuredCount());
        assertEquals(0, dashboard.averageProgress());
        assertSame(heldBook, dashboard.focus().item());
        assertEquals("已读 40 页", dashboard.focus().progressLabel());
        assertTrue(dashboard.hasRecentCompleted());
        assertEquals("已记录 18 小时", dashboard.recentCompleted().getFirst().progressLabel());
    }

    @Test
    void returnsGuidedEmptyDashboard() {
        when(collectionItemRepository.findAllByOrderByUpdatedAtDesc()).thenReturn(List.of());

        JourneyDashboard dashboard = journeyService.getDashboard();

        assertFalse(dashboard.hasCollection());
        assertFalse(dashboard.hasActive());
        assertFalse(dashboard.hasRecentCompleted());
        assertNull(dashboard.focus());
        assertTrue(dashboard.activeItems().isEmpty());
    }

    private static CollectionItem item(String title, MediaType mediaType, CollectionStatus status) {
        return new CollectionItem(title, mediaType, status);
    }
}
