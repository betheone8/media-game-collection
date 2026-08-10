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
                .andExpect(content().string(containsString("href=\"/items/new\"")));
    }
}
