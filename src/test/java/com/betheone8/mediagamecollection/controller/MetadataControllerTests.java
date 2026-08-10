package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.metadata.BookMetadataSuggestion;
import com.betheone8.mediagamecollection.metadata.MetadataLookupException;
import com.betheone8.mediagamecollection.metadata.OpenLibraryMetadataService;
import com.betheone8.mediagamecollection.metadata.ScreenMetadataSuggestion;
import com.betheone8.mediagamecollection.metadata.TvMazeMetadataService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(MetadataController.class)
class MetadataControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OpenLibraryMetadataService metadataService;

    @MockitoBean
    private TvMazeMetadataService tvMazeMetadataService;

    @Test
    void showsMetadataSourceHub() throws Exception {
        mockMvc.perform(get("/metadata"))
                .andExpect(status().isOk())
                .andExpect(view().name("metadata/index"))
                .andExpect(content().string(containsString("查询书籍")))
                .andExpect(content().string(containsString("查询剧集")));
    }

    @Test
    void showsBookSuggestionsAndPrefillLink() throws Exception {
        when(metadataService.searchBooks("Earthsea")).thenReturn(List.of(new BookMetadataSuggestion(
                "A Wizard of Earthsea",
                "Ursula K. Le Guin",
                1968,
                "9780547773742",
                "https://covers.openlibrary.org/b/id/8231856-M.jpg",
                "https://openlibrary.org/works/OL598181W"
        )));

        mockMvc.perform(get("/metadata/books").param("query", "Earthsea"))
                .andExpect(status().isOk())
                .andExpect(view().name("metadata/books"))
                .andExpect(content().string(containsString("A Wizard of Earthsea")))
                .andExpect(content().string(containsString("Ursula K. Le Guin")))
                .andExpect(content().string(containsString("data-cover-image")))
                .andExpect(content().string(containsString("data-cover-fallback")))
                .andExpect(content().string(containsString("hidden=\"hidden\"")))
                .andExpect(content().string(containsString("A Wizard of Earthsea 封面暂不可用")))
                .andExpect(content().string(containsString("metadataTitle=A%20Wizard%20of%20Earthsea")));
    }

    @Test
    void showsFriendlyMessageWhenProviderIsUnavailable() throws Exception {
        when(metadataService.searchBooks("offline")).thenThrow(new MetadataLookupException(
                "Open Library 暂时无法访问，请稍后重试；本地收藏功能不受影响。",
                new IllegalStateException("provider unavailable")
        ));

        mockMvc.perform(get("/metadata/books").param("query", "offline"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("lookupError"))
                .andExpect(content().string(containsString("本地收藏功能不受影响")));
    }

    @Test
    void showsSeriesSuggestionsAndPrefillLink() throws Exception {
        when(tvMazeMetadataService.searchSeries("Dark")).thenReturn(List.of(new ScreenMetadataSuggestion(
                "Dark",
                LocalDate.of(2017, 12, 1),
                52,
                "Drama、Science-Fiction",
                "German",
                "https://static.tvmaze.com/uploads/images/medium_portrait/111/278698.jpg",
                "https://www.tvmaze.com/shows/17861/dark"
        )));

        mockMvc.perform(get("/metadata/series").param("query", "Dark"))
                .andExpect(status().isOk())
                .andExpect(view().name("metadata/series"))
                .andExpect(content().string(containsString("Drama、Science-Fiction")))
                .andExpect(content().string(containsString("data-cover-image")))
                .andExpect(content().string(containsString("data-cover-fallback")))
                .andExpect(content().string(containsString("hidden=\"hidden\"")))
                .andExpect(content().string(containsString("Dark 封面暂不可用")))
                .andExpect(content().string(containsString("metadataSeriesTitle=Dark")))
                .andExpect(content().string(containsString("metadataSeriesDurationMinutes=52")));
    }

    @Test
    void showsFriendlyMessageWhenTvMazeIsUnavailable() throws Exception {
        when(tvMazeMetadataService.searchSeries("offline")).thenThrow(new MetadataLookupException(
                "TVmaze 暂时无法访问，请稍后重试；本地收藏功能不受影响。",
                new IllegalStateException("provider unavailable")
        ));

        mockMvc.perform(get("/metadata/series").param("query", "offline"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("lookupError"))
                .andExpect(content().string(containsString("本地收藏功能不受影响")));
    }
}
