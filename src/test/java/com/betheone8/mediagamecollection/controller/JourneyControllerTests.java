package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.service.JourneyDashboard;
import com.betheone8.mediagamecollection.service.JourneyItem;
import com.betheone8.mediagamecollection.service.JourneyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.sameInstance;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(JourneyController.class)
class JourneyControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JourneyService journeyService;

    @Test
    void showsFocusProgressFiltersAndUpdateLinks() throws Exception {
        CollectionItem item = new CollectionItem("群星航程", MediaType.BOOK, CollectionStatus.IN_PROGRESS);
        JourneyItem journey = new JourneyItem(item, 78, "234 / 300 页", "阅读航标", true);
        JourneyDashboard dashboard = new JourneyDashboard(
                1, 1, 0, 1, 1, 78, journey, List.of(journey), List.of()
        );
        when(journeyService.getDashboard()).thenReturn(dashboard);

        mockMvc.perform(get("/journeys"))
                .andExpect(status().isOk())
                .andExpect(view().name("journeys/index"))
                .andExpect(model().attribute("journeys", sameInstance(dashboard)))
                .andExpect(content().string(containsString("体验航程台")))
                .andExpect(content().string(containsString("群星航程")))
                .andExpect(content().string(containsString("234 / 300 页")))
                .andExpect(content().string(containsString("data-journey-board")))
                .andExpect(content().string(containsString("data-journey-filter=\"IN_PROGRESS\"")))
                .andExpect(content().string(containsString("data-journey-item")))
                .andExpect(content().string(containsString("data-cover-fallback")))
                .andExpect(content().string(containsString("更新进度")))
                .andExpect(content().string(containsString("src=\"/js/app.js\"")));
    }

    @Test
    void showsActionableEmptyHarbor() throws Exception {
        JourneyDashboard dashboard = new JourneyDashboard(
                0, 0, 0, 0, 0, 0, null, List.of(), List.of()
        );
        when(journeyService.getDashboard()).thenReturn(dashboard);

        mockMvc.perform(get("/journeys"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("航程台还在等待第一束信号")))
                .andExpect(content().string(containsString("href=\"/items/new\"")))
                .andExpect(content().string(containsString("href=\"/help\"")));
    }
}
