package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.service.ComparisonFact;
import com.betheone8.mediagamecollection.service.ComparisonProfile;
import com.betheone8.mediagamecollection.service.ComparisonService;
import com.betheone8.mediagamecollection.service.ItemComparison;
import com.betheone8.mediagamecollection.service.ProfileFact;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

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

@WebMvcTest(ComparisonController.class)
class ComparisonControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ComparisonService comparisonService;

    @Test
    void rendersReadableComparisonAndProgressiveSelector() throws Exception {
        CollectionItem book = item(31L, "纸上银河", MediaType.BOOK, "https://example.test/book.jpg");
        CollectionItem game = item(32L, "掌中宇宙", MediaType.GAME, null);
        ItemComparison comparison = new ItemComparison(
                List.of(book, game),
                new ComparisonProfile(book, List.of(new ProfileFact("作者", "林舟"))),
                new ComparisonProfile(game, List.of(new ProfileFact("开发商", "North Studio"))),
                List.of(
                        new ComparisonFact("媒体类型", "书籍", "游戏", false),
                        new ComparisonFact("我的评分", "9.0 / 10.0", "9.0 / 10.0", true)
                ),
                List.of("科幻"),
                List.of("纸上世界"),
                List.of("开放世界"),
                false
        );
        when(comparisonService.compare(31L, 32L)).thenReturn(comparison);

        mockMvc.perform(get("/compare").param("leftId", "31").param("rightId", "32"))
                .andExpect(status().isOk())
                .andExpect(view().name("compare/index"))
                .andExpect(model().attribute("comparison", sameInstance(comparison)))
                .andExpect(content().string(containsString("让两件作品")))
                .andExpect(content().string(containsString("data-compare-selector")))
                .andExpect(content().string(containsString("name=\"leftId\"")))
                .andExpect(content().string(containsString("name=\"rightId\"")))
                .andExpect(content().string(containsString("data-compare-swap")))
                .andExpect(content().string(containsString("共同刻度与不同坐标")))
                .andExpect(content().string(containsString("标签共鸣图谱")))
                .andExpect(content().string(containsString("科幻")))
                .andExpect(content().string(containsString("开发商")))
                .andExpect(content().string(containsString("data-cover-image")))
                .andExpect(content().string(containsString("data-cover-fallback")))
                .andExpect(content().string(containsString("href=\"/items/31\"")))
                .andExpect(content().string(containsString("src=\"/js/app.js\"")));
    }

    @Test
    void rendersActionableEmptyRoom() throws Exception {
        ItemComparison comparison = new ItemComparison(
                List.of(), null, null, List.of(), List.of(), List.of(), List.of(), false
        );
        when(comparisonService.compare(null, null)).thenReturn(comparison);

        mockMvc.perform(get("/compare"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("对照室还没有藏品")))
                .andExpect(content().string(containsString("href=\"/items/new\"")))
                .andExpect(content().string(containsString("src=\"/js/app.js\"")));
    }

    private static CollectionItem item(long id, String title, MediaType mediaType, String coverUrl) {
        CollectionItem item = mock(CollectionItem.class);
        when(item.getId()).thenReturn(id);
        when(item.getTitle()).thenReturn(title);
        when(item.getMediaType()).thenReturn(mediaType);
        when(item.getCollectionStatus()).thenReturn(CollectionStatus.COMPLETED);
        when(item.getCoverUrl()).thenReturn(coverUrl);
        return item;
    }
}
