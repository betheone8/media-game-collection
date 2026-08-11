package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.service.DiscoveryService;
import com.betheone8.mediagamecollection.service.DiscoveryShelf;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.sameInstance;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(DiscoveryController.class)
class DiscoveryControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DiscoveryService discoveryService;

    @Test
    void showsFeaturedWorkAndCuratedRails() throws Exception {
        CollectionItem item = mock(CollectionItem.class);
        when(item.getId()).thenReturn(42L);
        when(item.getTitle()).thenReturn("群星策展");
        when(item.getMediaType()).thenReturn(MediaType.BOOK);
        when(item.getCollectionStatus()).thenReturn(CollectionStatus.IN_PROGRESS);
        when(item.getRating()).thenReturn(new BigDecimal("9.0"));
        when(item.getCoverUrl()).thenReturn("https://example.test/curation.jpg");
        when(item.getFinishDate()).thenReturn(LocalDate.of(2025, 2, 2));
        DiscoveryShelf shelf = new DiscoveryShelf(
                LocalDate.of(2026, 8, 11), 2, 3, 1, item, "今天适合重新打开",
                List.of(item), List.of(item), List.of(), List.of()
        );
        when(discoveryService.getDiscovery(2)).thenReturn(shelf);

        mockMvc.perform(get("/discover").param("seed", "2"))
                .andExpect(status().isOk())
                .andExpect(view().name("discover/index"))
                .andExpect(model().attribute("discovery", sameInstance(shelf)))
                .andExpect(content().string(containsString("今日策展厅")))
                .andExpect(content().string(containsString("群星策展")))
                .andExpect(content().string(containsString("继续未完的旅程")))
                .andExpect(content().string(containsString("和久别的作品重逢")))
                .andExpect(content().string(containsString("data-cover-image")))
                .andExpect(content().string(containsString("data-cover-fallback")))
                .andExpect(content().string(containsString("href=\"/discover?seed=3\"")))
                .andExpect(content().string(containsString("href=\"/items/42\"")));
    }

    @Test
    void showsActionableEmptyGallery() throws Exception {
        DiscoveryShelf shelf = new DiscoveryShelf(
                LocalDate.of(2026, 8, 11), 0, 1, 0, null, "",
                List.of(), List.of(), List.of(), List.of()
        );
        when(discoveryService.getDiscovery(null)).thenReturn(shelf);

        mockMvc.perform(get("/discover"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("策展厅还在等待第一件作品")))
                .andExpect(content().string(containsString("href=\"/items/new\"")))
                .andExpect(content().string(containsString("src=\"/js/app.js\"")));
    }
}
