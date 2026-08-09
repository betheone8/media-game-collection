package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.domain.Tag;
import com.betheone8.mediagamecollection.service.TagService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(TagController.class)
class TagControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TagService tagService;

    @Test
    void showsTagList() throws Exception {
        when(tagService.findAll()).thenReturn(List.of(new Tag("favorite")));

        mockMvc.perform(get("/tags"))
                .andExpect(status().isOk())
                .andExpect(view().name("tags/list"))
                .andExpect(model().attributeExists("tags"));
    }

    @Test
    void showsCreateForm() throws Exception {
        mockMvc.perform(get("/tags/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("tags/form"))
                .andExpect(model().attributeExists("tagForm"));
    }

    @Test
    void createsTagAndRedirectsToList() throws Exception {
        when(tagService.nameExists("favorite", null)).thenReturn(false);

        mockMvc.perform(post("/tags").param("name", "favorite"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tags"));

        verify(tagService).create("favorite");
    }

    @Test
    void rejectsDuplicateTagName() throws Exception {
        when(tagService.nameExists("favorite", null)).thenReturn(true);

        mockMvc.perform(post("/tags").param("name", "favorite"))
                .andExpect(status().isOk())
                .andExpect(view().name("tags/form"))
                .andExpect(model().attributeHasFieldErrors("tagForm", "name"));

        verify(tagService, never()).create(any());
    }

    @Test
    void updatesTagAndRedirectsToList() throws Exception {
        when(tagService.nameExists("new", 7L)).thenReturn(false);

        mockMvc.perform(post("/tags/7").param("name", "new"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tags"));

        verify(tagService).update(7L, "new");
    }

    @Test
    void deletesTagAndRedirectsToList() throws Exception {
        mockMvc.perform(post("/tags/7/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tags"));

        verify(tagService).delete(7L);
    }
}
