package com.betheone8.mediagamecollection.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

@WebMvcTest(HelpController.class)
class HelpControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void showsTaskOrientedHelpAndSmartFillExample() throws Exception {
        mockMvc.perform(get("/help"))
                .andExpect(status().isOk())
                .andExpect(view().name("help/index"))
                .andExpect(content().string(containsString("三步就能开始")))
                .andExpect(content().string(containsString("标题：三体")))
                .andExpect(content().string(containsString("自动填写会直接保存吗")))
                .andExpect(content().string(containsString("href=\"/items/new\"")))
                .andExpect(content().string(containsString("href=\"/review\"")))
                .andExpect(content().string(containsString("href=\"/chronicle\"")))
                .andExpect(content().string(containsString("href=\"/discover\"")))
                .andExpect(content().string(containsString("href=\"/constellation\"")))
                .andExpect(content().string(containsString("href=\"/exhibitions\"")))
                .andExpect(content().string(containsString("href=\"/compare\"")))
                .andExpect(content().string(containsString("href=\"/journeys\"")))
                .andExpect(content().string(containsString("href=\"/favicon.svg\"")))
                .andExpect(content().string(containsString("src=\"/js/theme-init.js\"")))
                .andExpect(content().string(containsString("id=\"theme-control\"")))
                .andExpect(content().string(containsString("data-theme-label")));
    }

    @Test
    void servesProgressiveEnhancementAssets() throws Exception {
        mockMvc.perform(get("/js/app.js"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", containsString("javascript")))
                .andExpect(content().string(containsString("prefers-reduced-motion")))
                .andExpect(content().string(containsString("setupPageTransitions")))
                .andExpect(content().string(containsString("page-transition-fallback")))
                .andExpect(content().string(containsString("is-page-leaving")))
                .andExpect(content().string(containsString("setupNavigation")))
                .andExpect(content().string(containsString("setupThemeControl")))
                .andExpect(content().string(containsString("document.startViewTransition")))
                .andExpect(content().string(containsString("setupCommandPalette")))
                .andExpect(content().string(containsString("fuzzyMatches")))
                .andExpect(content().string(containsString("mediashelf.recent-items")))
                .andExpect(content().string(containsString("currentItemPath")))
                .andExpect(content().string(containsString("data-command-library-search")))
                .andExpect(content().string(containsString("command-ready")))
                .andExpect(content().string(containsString("setupCoverFallbacks")))
                .andExpect(content().string(containsString("setupConstellation")))
                .andExpect(content().string(containsString("setupExhibitionGallery")))
                .andExpect(content().string(containsString("setupChronicleFilters")))
                .andExpect(content().string(containsString("setupComparison")))
                .andExpect(content().string(containsString("setupJourneyFilters")))
                .andExpect(content().string(containsString("setupFormGuidance")))
                .andExpect(content().string(containsString("[data-cover-image]")))
                .andExpect(content().string(containsString("[data-cover-fallback]")));

        mockMvc.perform(get("/js/theme-init.js"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", containsString("javascript")))
                .andExpect(content().string(containsString("mediashelf.theme")))
                .andExpect(content().string(containsString("prefers-color-scheme: dark")))
                .andExpect(content().string(containsString("style.backgroundColor")))
                .andExpect(content().string(containsString("onpageswap")))
                .andExpect(content().string(containsString("view-transition-name: root")))
                .andExpect(content().string(containsString("dataset.themePreference")));

        mockMvc.perform(get("/favicon.svg"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", containsString("image/svg+xml")))
                .andExpect(content().string(containsString("viewBox=\"0 0 64 64\"")));

        mockMvc.perform(get("/css/app.css"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", containsString("text/css")))
                .andExpect(content().string(containsString("@media (prefers-reduced-motion: reduce)")))
                .andExpect(content().string(containsString(":focus-visible")))
                .andExpect(content().string(containsString("[hidden]")))
                .andExpect(content().string(containsString("@media (forced-colors: active)")))
                .andExpect(content().string(containsString("@view-transition")))
                .andExpect(content().string(containsString("::view-transition-group(root)")))
                .andExpect(content().string(containsString(".page-transition-fallback.is-page-leaving")))
                .andExpect(content().string(containsString("fallback-page-enter")))
                .andExpect(content().string(containsString("outline: 3px solid Highlight")))
                .andExpect(content().string(containsString(".command-palette")))
                .andExpect(content().string(containsString(".command-recent")))
                .andExpect(content().string(containsString(".command-library-search")))
                .andExpect(content().string(containsString("command-palette-arrive")))
                .andExpect(content().string(containsString(":root[data-theme=\"dark\"]")))
                .andExpect(content().string(containsString(".theme-control")))
                .andExpect(content().string(containsString("theme-reveal")))
                .andExpect(content().string(containsString("@media (max-width: 360px)")))
                .andExpect(content().string(containsString(".collection-grid.collection-list")))
                .andExpect(content().string(containsString("prefers-contrast: more")));
    }
}
