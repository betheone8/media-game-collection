package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.service.AnnualReview;
import com.betheone8.mediagamecollection.service.AnnualReviewService;
import com.betheone8.mediagamecollection.service.MonthlyCount;
import com.betheone8.mediagamecollection.service.ReviewMoment;
import com.betheone8.mediagamecollection.service.ReviewMomentType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.sameInstance;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(AnnualReviewController.class)
class AnnualReviewControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AnnualReviewService annualReviewService;

    @Test
    void showsAnnualArchiveWithMetricsHighlightsAndTimeline() throws Exception {
        CollectionItem item = mock(CollectionItem.class);
        when(item.getId()).thenReturn(42L);
        when(item.getTitle()).thenReturn("群星档案");
        when(item.getMediaType()).thenReturn(MediaType.BOOK);
        when(item.getFinishDate()).thenReturn(LocalDate.of(2025, 3, 10));
        when(item.getRating()).thenReturn(new BigDecimal("9.0"));
        when(item.getCoverUrl()).thenReturn("https://example.test/cover.jpg");
        AnnualReview review = new AnnualReview(
                2025,
                List.of(2026, 2025),
                3,
                2,
                1,
                new BigDecimal("8.5"),
                typeCounts(1, 0, 0, 1),
                months(2),
                List.of(item),
                List.of(new ReviewMoment(
                        LocalDateTime.of(2025, 4, 8, 21, 15),
                        ReviewMomentType.NOTE,
                        item,
                        "这一页值得再读一次"
                ))
        );
        when(annualReviewService.getReview(2025)).thenReturn(review);

        mockMvc.perform(get("/review").param("year", "2025"))
                .andExpect(status().isOk())
                .andExpect(view().name("review/index"))
                .andExpect(model().attribute("review", sameInstance(review)))
                .andExpect(content().string(containsString("2025 年度回顾")))
                .andExpect(content().string(containsString("年度时光回廊")))
                .andExpect(content().string(containsString("十二个月的完成节奏")))
                .andExpect(content().string(containsString("值得再次看见的作品")))
                .andExpect(content().string(containsString("群星档案")))
                .andExpect(content().string(containsString("data-cover-image")))
                .andExpect(content().string(containsString("data-cover-fallback")))
                .andExpect(content().string(containsString("hidden=\"hidden\"")))
                .andExpect(content().string(containsString("这一页值得再读一次")))
                .andExpect(content().string(containsString("href=\"/items/42\"")))
                .andExpect(content().string(containsString("href=\"/chronicle\"")))
                .andExpect(content().string(containsString("src=\"/js/app.js\"")));
    }

    @Test
    void showsGuidedEmptyStateForQuietYear() throws Exception {
        AnnualReview review = new AnnualReview(
                2024,
                List.of(2026, 2024),
                0,
                0,
                0,
                null,
                typeCounts(0, 0, 0, 0),
                months(0),
                List.of(),
                List.of()
        );
        when(annualReviewService.getReview(2024)).thenReturn(review);

        mockMvc.perform(get("/review").param("year", "2024"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("2024 年还没有留下足迹")))
                .andExpect(content().string(containsString("href=\"/items/new\"")))
                .andExpect(content().string(containsString("href=\"/items\"")))
                .andExpect(content().string(containsString("选择回望年份")));
    }

    private static Map<MediaType, Long> typeCounts(long books, long movies, long series, long games) {
        Map<MediaType, Long> counts = new LinkedHashMap<>();
        counts.put(MediaType.BOOK, books);
        counts.put(MediaType.MOVIE, movies);
        counts.put(MediaType.SERIES, series);
        counts.put(MediaType.GAME, games);
        return counts;
    }

    private static List<MonthlyCount> months(long marchCount) {
        return Arrays.stream(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12})
                .mapToObj(month -> new MonthlyCount(month, month + "月", month == 3 ? marchCount : 0))
                .toList();
    }
}
