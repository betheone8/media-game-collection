package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.service.ChronicleService;
import com.betheone8.mediagamecollection.service.ChronicleYear;
import com.betheone8.mediagamecollection.service.CollectionChronicle;
import com.betheone8.mediagamecollection.service.ReviewMoment;
import com.betheone8.mediagamecollection.service.ReviewMomentType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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

@WebMvcTest(ChronicleController.class)
class ChronicleControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ChronicleService chronicleService;

    @Test
    void rendersLifetimeYearRingsFiltersAndReadableTimeline() throws Exception {
        CollectionItem item = mock(CollectionItem.class);
        when(item.getId()).thenReturn(71L);
        when(item.getTitle()).thenReturn("跨年群星档案");
        when(item.getMediaType()).thenReturn(MediaType.BOOK);
        when(item.getCoverUrl()).thenReturn("https://example.test/m19.jpg");
        when(item.getRating()).thenReturn(new BigDecimal("9.0"));
        CollectionChronicle chronicle = new CollectionChronicle(
                1,
                1,
                1,
                3,
                typeCounts(1, 0, 0, 0),
                List.of(new ChronicleYear(2025, 1, 1, 1, 3, 100, item)),
                List.of(new ReviewMoment(
                        LocalDateTime.of(2025, 8, 8, 21, 0),
                        ReviewMomentType.NOTE,
                        item,
                        "这是一条跨年的体验记录"
                )),
                LocalDateTime.of(2023, 1, 2, 9, 0),
                LocalDateTime.of(2025, 8, 8, 21, 0)
        );
        when(chronicleService.getChronicle()).thenReturn(chronicle);

        mockMvc.perform(get("/chronicle"))
                .andExpect(status().isOk())
                .andExpect(view().name("chronicle/index"))
                .andExpect(model().attribute("chronicle", sameInstance(chronicle)))
                .andExpect(content().string(containsString("典藏年轮")))
                .andExpect(content().string(containsString("href=\"/review?year=2025\"")))
                .andExpect(content().string(containsString("data-chronicle-timeline")))
                .andExpect(content().string(containsString("data-chronicle-filter=\"NOTE\"")))
                .andExpect(content().string(containsString("aria-live=\"polite\"")))
                .andExpect(content().string(containsString("data-moment-type=\"NOTE\"")))
                .andExpect(content().string(containsString("这是一条跨年的体验记录")))
                .andExpect(content().string(containsString("href=\"/items/71\"")))
                .andExpect(content().string(containsString("data-cover-image")))
                .andExpect(content().string(containsString("data-cover-fallback")))
                .andExpect(content().string(containsString("src=\"/js/app.js\"")));
    }

    @Test
    void rendersGuidedFirstPageForEmptyArchive() throws Exception {
        CollectionChronicle chronicle = new CollectionChronicle(
                0, 0, 0, 0, typeCounts(0, 0, 0, 0), List.of(), List.of(), null, null
        );
        when(chronicleService.getChronicle()).thenReturn(chronicle);

        mockMvc.perform(get("/chronicle"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("年轮会从第一件作品开始生长")))
                .andExpect(content().string(containsString("href=\"/items/new\"")))
                .andExpect(content().string(containsString("href=\"/review\"")));
    }

    private static Map<MediaType, Long> typeCounts(long books, long movies, long series, long games) {
        Map<MediaType, Long> counts = new LinkedHashMap<>();
        counts.put(MediaType.BOOK, books);
        counts.put(MediaType.MOVIE, movies);
        counts.put(MediaType.SERIES, series);
        counts.put(MediaType.GAME, games);
        return counts;
    }
}
