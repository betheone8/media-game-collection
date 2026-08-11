package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.domain.Tag;
import com.betheone8.mediagamecollection.service.ExhibitionHall;
import com.betheone8.mediagamecollection.service.ExhibitionMediaCount;
import com.betheone8.mediagamecollection.service.ExhibitionRoom;
import com.betheone8.mediagamecollection.service.ExhibitionService;
import com.betheone8.mediagamecollection.service.TagExhibition;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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

@WebMvcTest(ExhibitionController.class)
class ExhibitionControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ExhibitionService exhibitionService;

    @Test
    void rendersHallWithLinkedRoomsAndEmptyRoomState() throws Exception {
        Tag science = tag(7L, "科幻");
        Tag empty = tag(8L, "待策展");
        CollectionItem item = item(41L, "星海档案", MediaType.BOOK, "https://example.test/m18.jpg");
        ExhibitionHall hall = new ExhibitionHall(
                List.of(
                        new ExhibitionRoom(science, 1, 1, new BigDecimal("9.0"), 3, List.of(item)),
                        new ExhibitionRoom(empty, 0, 0, null, 0, List.of())
                ),
                1,
                1
        );
        when(exhibitionService.getHall()).thenReturn(hall);

        mockMvc.perform(get("/exhibitions"))
                .andExpect(status().isOk())
                .andExpect(view().name("exhibitions/index"))
                .andExpect(model().attribute("hall", sameInstance(hall)))
                .andExpect(content().string(containsString("把标签，")))
                .andExpect(content().string(containsString("href=\"/exhibitions/7\"")))
                .andExpect(content().string(containsString("data-empty=\"true\"")))
                .andExpect(content().string(containsString("data-cover-image")))
                .andExpect(content().string(containsString("等待第一件作品入展")));
    }

    @Test
    void rendersInteractiveExhibitionAndReadableCatalog() throws Exception {
        Tag science = tag(7L, "科幻");
        CollectionItem item = item(51L, "群星展品", MediaType.GAME, "https://example.test/broken.jpg");
        TagExhibition exhibition = new TagExhibition(
                science,
                List.of(item),
                List.of(item),
                List.of(
                        new ExhibitionMediaCount(MediaType.BOOK, 0, 0),
                        new ExhibitionMediaCount(MediaType.MOVIE, 0, 0),
                        new ExhibitionMediaCount(MediaType.SERIES, 0, 0),
                        new ExhibitionMediaCount(MediaType.GAME, 1, 100)
                ),
                1,
                new BigDecimal("9.0"),
                3
        );
        when(exhibitionService.getExhibition(7L)).thenReturn(exhibition);

        mockMvc.perform(get("/exhibitions/7"))
                .andExpect(status().isOk())
                .andExpect(view().name("exhibitions/detail"))
                .andExpect(model().attribute("exhibition", sameInstance(exhibition)))
                .andExpect(content().string(containsString("群星展品")))
                .andExpect(content().string(containsString("data-exhibition-gallery")))
                .andExpect(content().string(containsString("data-exhibition-filter=\"GAME\"")))
                .andExpect(content().string(containsString("aria-live=\"polite\"")))
                .andExpect(content().string(containsString("data-exhibition-item")))
                .andExpect(content().string(containsString("展览目录")))
                .andExpect(content().string(containsString("href=\"/items/51\"")))
                .andExpect(content().string(containsString("data-cover-fallback")));
    }

    private static Tag tag(long id, String name) {
        Tag tag = mock(Tag.class);
        when(tag.getId()).thenReturn(id);
        when(tag.getName()).thenReturn(name);
        return tag;
    }

    private static CollectionItem item(long id, String title, MediaType mediaType, String coverUrl) {
        CollectionItem item = mock(CollectionItem.class);
        when(item.getId()).thenReturn(id);
        when(item.getTitle()).thenReturn(title);
        when(item.getMediaType()).thenReturn(mediaType);
        when(item.getCollectionStatus()).thenReturn(CollectionStatus.COMPLETED);
        when(item.getRating()).thenReturn(new BigDecimal("9.0"));
        when(item.getCoverUrl()).thenReturn(coverUrl);
        when(item.getUpdatedAt()).thenReturn(LocalDateTime.of(2026, 8, 11, 10, 0));
        return item;
    }
}
