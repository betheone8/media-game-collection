package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.service.CollectionConstellation;
import com.betheone8.mediagamecollection.service.ConstellationEdge;
import com.betheone8.mediagamecollection.service.ConstellationNode;
import com.betheone8.mediagamecollection.service.ConstellationService;
import com.betheone8.mediagamecollection.service.TagFrequency;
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

@WebMvcTest(ConstellationController.class)
class ConstellationControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ConstellationService constellationService;

    @Test
    void rendersInteractiveMapAndReadableIndex() throws Exception {
        CollectionItem book = item(31L, "星际漫游", MediaType.BOOK, "https://example.test/star.jpg");
        CollectionItem movie = item(32L, "银幕宇宙", MediaType.MOVIE, null);
        CollectionConstellation constellation = new CollectionConstellation(
                2,
                List.of(
                        new ConstellationNode(book, 24, 28, 15, List.of("科幻", "旅程")),
                        new ConstellationNode(movie, 72, 28, 13, List.of("科幻"))
                ),
                List.of(new ConstellationEdge(31, 32, 24, 28, 72, 28, 1, "科幻", true)),
                List.of(new TagFrequency(7L, "科幻", 2))
        );
        when(constellationService.getConstellation()).thenReturn(constellation);

        mockMvc.perform(get("/constellation"))
                .andExpect(status().isOk())
                .andExpect(view().name("constellation/index"))
                .andExpect(model().attribute("constellation", sameInstance(constellation)))
                .andExpect(content().string(containsString("让收藏，")))
                .andExpect(content().string(containsString("data-constellation")))
                .andExpect(content().string(containsString("data-constellation-filter=\"BOOK\"")))
                .andExpect(content().string(containsString("data-node-id=\"31\"")))
                .andExpect(content().string(containsString("data-source=\"31\" data-target=\"32\"")))
                .andExpect(content().string(containsString("关系索引")))
                .andExpect(content().string(containsString("最强信号")))
                .andExpect(content().string(containsString("href=\"/exhibitions/7\"")))
                .andExpect(content().string(containsString("data-cover-image")))
                .andExpect(content().string(containsString("href=\"/items/31\"")));
    }

    @Test
    void rendersActionableEmptyUniverse() throws Exception {
        CollectionConstellation constellation = new CollectionConstellation(0, List.of(), List.of(), List.of());
        when(constellationService.getConstellation()).thenReturn(constellation);

        mockMvc.perform(get("/constellation"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("宇宙还没有第一颗星")))
                .andExpect(content().string(containsString("href=\"/items/new\"")))
                .andExpect(content().string(containsString("src=\"/js/app.js\"")));
    }

    private static CollectionItem item(long id, String title, MediaType type, String coverUrl) {
        CollectionItem item = mock(CollectionItem.class);
        when(item.getId()).thenReturn(id);
        when(item.getTitle()).thenReturn(title);
        when(item.getMediaType()).thenReturn(type);
        when(item.getCollectionStatus()).thenReturn(CollectionStatus.COMPLETED);
        when(item.getCoverUrl()).thenReturn(coverUrl);
        return item;
    }
}
