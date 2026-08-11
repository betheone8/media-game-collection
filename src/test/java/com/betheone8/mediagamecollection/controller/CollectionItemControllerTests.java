package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.domain.BookDetail;
import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.ExperienceLog;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.domain.Tag;
import com.betheone8.mediagamecollection.service.CollectionItemNotFoundException;
import com.betheone8.mediagamecollection.service.CollectionItemService;
import com.betheone8.mediagamecollection.service.DashboardStats;
import com.betheone8.mediagamecollection.service.SmartFillResult;
import com.betheone8.mediagamecollection.service.SmartFillService;
import com.betheone8.mediagamecollection.service.StatsService;
import com.betheone8.mediagamecollection.service.TagService;
import com.betheone8.mediagamecollection.web.form.CollectionItemForm;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Set;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.sameInstance;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(CollectionItemController.class)
class CollectionItemControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CollectionItemService service;

    @MockitoBean
    private TagService tagService;

    @MockitoBean
    private SmartFillService smartFillService;

    @MockitoBean
    private StatsService statsService;

    @BeforeEach
    void setUpTags() {
        when(tagService.findAll()).thenReturn(List.of());
        // Mock stats for category navigation
        when(statsService.getDashboardStats()).thenReturn(
            new DashboardStats(
                0L,
                java.util.Map.of(),
                java.util.Map.of(),
                java.util.List.of(),
                java.util.List.of(),
                java.util.List.of(),
                java.util.List.of(),
                java.util.List.of(),
                java.util.List.of()
            )
        );
    }

    @Test
    void showsCollectionListWithDefaults() throws Exception {
        Page<CollectionItem> page = new PageImpl<>(List.of(), PageRequest.of(0, 12), 0);
        when(service.search(isNull(), isNull(), isNull(), isNull(), eq("updatedAtDesc"), eq(0))).thenReturn(page);

        mockMvc.perform(get("/items"))
                .andExpect(status().isOk())
                .andExpect(view().name("items/list"))
                .andExpect(model().attribute("page", sameInstance(page)))
                .andExpect(model().attribute("sort", "updatedAtDesc"))
                .andExpect(model().attribute("view", "grid"));
    }

    @Test
    void showsFilteredSortedPaginatedListAndKeepsConditions() throws Exception {
        CollectionItem item = new CollectionItem("A book", MediaType.BOOK, CollectionStatus.COMPLETED);
        Page<CollectionItem> page = new PageImpl<>(List.of(item), PageRequest.of(1, 12), 25);
        when(service.search(
                eq("ring"),
                eq(MediaType.GAME),
                eq(CollectionStatus.IN_PROGRESS),
                isNull(),
                eq("ratingDesc"),
                eq(1)
        ))
                .thenReturn(page);

        mockMvc.perform(get("/items")
                        .param("keyword", "ring")
                        .param("mediaType", "GAME")
                        .param("collectionStatus", "IN_PROGRESS")
                        .param("sort", "ratingDesc")
                        .param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("items/list"))
                .andExpect(model().attribute("page", sameInstance(page)))
                .andExpect(model().attribute("keyword", "ring"))
                .andExpect(model().attribute("mediaType", MediaType.GAME))
                .andExpect(model().attribute("collectionStatus", CollectionStatus.IN_PROGRESS))
                .andExpect(model().attribute("sort", "ratingDesc"))
                .andExpect(content().string(containsString("keyword=ring")))
                .andExpect(content().string(containsString("mediaType=GAME")));
    }

    @Test
    void showsFilteredListByTagId() throws Exception {
        Page<CollectionItem> page = new PageImpl<>(List.of(), PageRequest.of(0, 12), 0);
        when(service.search(isNull(), isNull(), isNull(), eq(5L), eq("updatedAtDesc"), eq(0))).thenReturn(page);

        mockMvc.perform(get("/items").param("tagId", "5"))
                .andExpect(status().isOk())
                .andExpect(view().name("items/list"))
                .andExpect(model().attribute("tagId", 5L));
    }

    @Test
    void showsCompactListViewAndPreservesItInPageLinks() throws Exception {
        CollectionItem item = new CollectionItem("Compact item", MediaType.BOOK, CollectionStatus.OWNED);
        Page<CollectionItem> page = new PageImpl<>(List.of(item), PageRequest.of(0, 12), 13);
        when(service.search(isNull(), isNull(), isNull(), isNull(), eq("updatedAtDesc"), eq(0))).thenReturn(page);

        mockMvc.perform(get("/items").param("view", "list"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("view", "list"))
                .andExpect(content().string(containsString("aria-label=\"收藏显示方式\"")))
                .andExpect(content().string(matchesPattern("(?s).*aria-current=\"page\"[^>]*>紧凑列表</a>.*")))
                .andExpect(content().string(containsString("collection-list")))
                .andExpect(content().string(containsString("view=list")))
                .andExpect(content().string(not(containsString("data-cover-image"))))
                .andExpect(content().string(containsString("data-cover-fallback")))
                .andExpect(content().string(containsString("暂无封面")));
    }

    @Test
    void showsImmersiveShowcaseViewAndPreservesItInLinks() throws Exception {
        CollectionItem item = new CollectionItem("Showcase item", MediaType.GAME, CollectionStatus.IN_PROGRESS);
        item.setCoverUrl("https://example.com/showcase.jpg");
        Page<CollectionItem> page = new PageImpl<>(List.of(item), PageRequest.of(0, 12), 13);
        when(service.search(isNull(), isNull(), isNull(), isNull(), eq("updatedAtDesc"), eq(0))).thenReturn(page);

        mockMvc.perform(get("/items").param("view", "showcase"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("view", "showcase"))
                .andExpect(content().string(containsString("aria-label=\"收藏显示方式\"")))
                .andExpect(content().string(matchesPattern("(?s).*aria-current=\"page\"[^>]*>沉浸陈列</a>.*")))
                .andExpect(content().string(containsString("collection-showcase")))
                .andExpect(content().string(containsString("view=showcase")))
                .andExpect(content().string(containsString("aria-label=\"收藏条目\"")))
                .andExpect(content().string(containsString("data-cover-image")))
                .andExpect(content().string(containsString("data-cover-fallback")))
                .andExpect(content().string(containsString("hidden=\"hidden\"")))
                .andExpect(content().string(containsString("封面暂不可用")))
                .andExpect(content().string(containsString("Showcase item")));
    }

    @Test
    void returnsFriendlyBadRequestForInvalidFilterEnum() throws Exception {
        mockMvc.perform(get("/items").param("mediaType", "NOT_A_TYPE"))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("error/400"));
    }

    @Test
    void returnsFriendlyBadRequestForInvalidPageParam() throws Exception {
        mockMvc.perform(get("/items").param("page", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("error/400"));
    }

    @Test
    void showsEmptyCreateForm() throws Exception {
        mockMvc.perform(get("/items/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("items/form"))
                .andExpect(model().attributeExists("itemForm"))
                .andExpect(content().string(containsString("id=\"main-content\"")))
                .andExpect(content().string(containsString("粘贴后自动填写")))
                .andExpect(content().string(containsString("只需填写标题、类型和状态")))
                .andExpect(content().string(containsString("aria-haspopup=\"dialog\"")))
                .andExpect(content().string(containsString("aria-controls=\"smart-fill-dialog\"")))
                .andExpect(content().string(containsString("aria-labelledby=\"smart-fill-title\"")))
                .andExpect(content().string(containsString("#open-smart-fill, #reopen-smart-fill")))
                .andExpect(content().string(containsString("id=\"smartTextFallback\"")))
                .andExpect(content().string(containsString("Smart fill · 基础模式")))
                .andExpect(content().string(containsString("role=\"group\" aria-label=\"表单操作\"")))
                .andExpect(content().string(containsString("aria-current=\"step\"")));
    }

    @Test
    void smartFillPrefillsFormAndShowsReviewResultWithoutSaving() throws Exception {
        CollectionItemForm form = new CollectionItemForm();
        form.setTitle("三体");
        form.setMediaType(MediaType.BOOK);
        form.setCollectionStatus(CollectionStatus.COMPLETED);
        form.setBookAuthor("刘慈欣");
        SmartFillResult result = new SmartFillResult(
                form,
                List.of("标题", "作者", "媒体类型（自动推断）", "收藏状态"),
                List.of("以下标签尚未创建，未自动勾选：科幻。"),
                List.of("未知字段：内容")
        );
        when(smartFillService.parse(eq("标题：三体\n作者：刘慈欣"), anyList())).thenReturn(result);

        mockMvc.perform(post("/items/smart-fill")
                        .param("smartText", "标题：三体\n作者：刘慈欣"))
                .andExpect(status().isOk())
                .andExpect(view().name("items/form"))
                .andExpect(model().attribute("smartFillResult", sameInstance(result)))
                .andExpect(model().attribute("itemForm", sameInstance(form)))
                .andExpect(content().string(containsString("已匹配 4 项信息")))
                .andExpect(content().string(containsString("以下标签尚未创建")))
                .andExpect(content().string(containsString("未知字段：内容")))
                .andExpect(content().string(containsString("value=\"三体\"")));

        verify(service, never()).create(any(CollectionItemForm.class));
    }

    @Test
    void prefillsBookFormFromReviewedMetadataSuggestion() throws Exception {
        mockMvc.perform(get("/items/new")
                        .param("metadataTitle", "A Wizard of Earthsea")
                        .param("metadataAuthors", "Ursula K. Le Guin")
                        .param("metadataIsbn", "9780547773742")
                        .param("metadataCoverUrl", "https://covers.openlibrary.org/b/id/8231856-M.jpg"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("metadataPrefilledSource", "Open Library"))
                .andExpect(model().attribute("itemForm", hasProperty("title", equalTo("A Wizard of Earthsea"))))
                .andExpect(model().attribute("itemForm", hasProperty("mediaType", equalTo(MediaType.BOOK))))
                .andExpect(model().attribute("itemForm", hasProperty("collectionStatus", equalTo(CollectionStatus.WISHLIST))))
                .andExpect(model().attribute("itemForm", hasProperty("bookAuthor", equalTo("Ursula K. Le Guin"))))
                .andExpect(content().string(containsString("请核对后再保存")));
    }

    @Test
    void prefillsSeriesFormFromReviewedMetadataSuggestion() throws Exception {
        mockMvc.perform(get("/items/new")
                        .param("metadataSeriesTitle", "Dark")
                        .param("metadataSeriesReleaseDate", "2017-12-01")
                        .param("metadataSeriesDurationMinutes", "52")
                        .param("metadataSeriesCoverUrl", "https://static.tvmaze.com/dark.jpg"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("metadataPrefilledSource", "TVmaze"))
                .andExpect(model().attribute("itemForm", hasProperty("title", equalTo("Dark"))))
                .andExpect(model().attribute("itemForm", hasProperty("mediaType", equalTo(MediaType.SERIES))))
                .andExpect(model().attribute("itemForm", hasProperty("collectionStatus", equalTo(CollectionStatus.WISHLIST))))
                .andExpect(model().attribute("itemForm", hasProperty("screenReleaseDate", equalTo(java.time.LocalDate.of(2017, 12, 1)))))
                .andExpect(model().attribute("itemForm", hasProperty("screenDurationMinutes", equalTo(52))))
                .andExpect(content().string(containsString("TVmaze")));
    }

    @Test
    void createsItemAndRedirectsToItsDetail() throws Exception {
        CollectionItem created = mock(CollectionItem.class);
        when(created.getId()).thenReturn(21L);
        when(service.create(any(CollectionItemForm.class))).thenReturn(created);

        mockMvc.perform(post("/items")
                        .param("title", "New game")
                        .param("mediaType", "GAME")
                        .param("collectionStatus", "IN_PROGRESS")
                        .param("platform", "PC"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/items/21"));

        verify(service).create(org.mockito.ArgumentMatchers.argThat(form ->
                "New game".equals(form.getTitle())
                        && form.getMediaType() == MediaType.GAME
                        && form.getCollectionStatus() == CollectionStatus.IN_PROGRESS
                        && "PC".equals(form.getPlatform())
        ));
    }

    @Test
    void createsBookItemWithTypeDetails() throws Exception {
        CollectionItem created = mock(CollectionItem.class);
        when(created.getId()).thenReturn(31L);
        when(service.create(any(CollectionItemForm.class))).thenReturn(created);

        mockMvc.perform(post("/items")
                        .param("title", "A book")
                        .param("mediaType", "BOOK")
                        .param("collectionStatus", "COMPLETED")
                        .param("bookAuthor", "J.R.R. Tolkien")
                        .param("bookIsbn", "978-3-16-148410-0")
                        .param("bookTotalPages", "423"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/items/31"));

        verify(service).create(org.mockito.ArgumentMatchers.argThat(form ->
                "A book".equals(form.getTitle())
                        && "J.R.R. Tolkien".equals(form.getBookAuthor())
                        && Integer.valueOf(423).equals(form.getBookTotalPages())
        ));
    }

    @Test
    void showsItemDetail() throws Exception {
        CollectionItem item = new CollectionItem("A movie", MediaType.MOVIE, CollectionStatus.OWNED);
        item.setCoverUrl("https://example.com/movie.jpg");
        when(service.getById(22L)).thenReturn(item);

        mockMvc.perform(get("/items/22"))
                .andExpect(status().isOk())
                .andExpect(view().name("items/detail"))
                .andExpect(model().attribute("item", sameInstance(item)))
                .andExpect(content().string(containsString("id=\"main-content\"")))
                .andExpect(content().string(containsString("aria-label=\"面包屑\"")))
                .andExpect(content().string(containsString("与另一件作品对照")))
                .andExpect(content().string(containsString("Archive entry")))
                .andExpect(content().string(containsString("data-cover-image")))
                .andExpect(content().string(containsString("data-cover-fallback")))
                .andExpect(content().string(containsString("hidden=\"hidden\"")))
                .andExpect(content().string(containsString("role=\"img\"")))
                .andExpect(content().string(containsString("A movie 的电影封面暂不可用")))
                .andExpect(content().string(containsString("A movie")));
    }

    @Test
    void showsBookDetailOnItemDetailPage() throws Exception {
        CollectionItem item = new CollectionItem("A book", MediaType.BOOK, CollectionStatus.COMPLETED);
        BookDetail detail = new BookDetail(item);
        detail.setAuthor("J.R.R. Tolkien");
        detail.setPublisher("Allen & Unwin");
        detail.setTotalPages(423);
        item.setBookDetail(detail);
        when(service.getById(22L)).thenReturn(item);

        mockMvc.perform(get("/items/22"))
                .andExpect(status().isOk())
                .andExpect(view().name("items/detail"))
                .andExpect(content().string(containsString("J.R.R. Tolkien")))
                .andExpect(content().string(containsString("423")));
    }

    @Test
    void showsExperienceLogsOnDetailPage() throws Exception {
        CollectionItem item = new CollectionItem("Log item", MediaType.BOOK, CollectionStatus.COMPLETED);
        item.addExperienceLog(new ExperienceLog(item, "Great experience"));
        when(service.getById(22L)).thenReturn(item);

        mockMvc.perform(get("/items/22"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Great experience")));
    }

    @Test
    void addsExperienceLogAndRedirectsToDetail() throws Exception {
        mockMvc.perform(post("/items/22/logs").param("content", "Nice one"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/items/22"));

        verify(service).addExperienceLog(22L, "Nice one");
    }

    @Test
    void rejectsBlankExperienceLogAndRedirects() throws Exception {
        mockMvc.perform(post("/items/22/logs").param("content", "   "))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/items/22"));

        verify(service, never()).addExperienceLog(anyLong(), anyString());
    }

    @Test
    void showsFriendlyMessageWhenExperienceLogIsTooLong() throws Exception {
        String oversized = "中".repeat(86);
        doThrow(new IllegalArgumentException("体验记录内容不能超过 255 字节（中文通常占 3 字节）"))
                .when(service).addExperienceLog(22L, oversized);

        mockMvc.perform(post("/items/22/logs").param("content", oversized))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/items/22"))
                .andExpect(flash().attribute("errorMessage", containsString("255 字节")));
    }

    @Test
    void deletesExperienceLogAndRedirectsToDetail() throws Exception {
        mockMvc.perform(post("/items/22/logs/3/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/items/22"));

        verify(service).deleteExperienceLog(22L, 3L);
    }

    @Test
    void showsPopulatedEditForm() throws Exception {
        CollectionItemForm form = new CollectionItemForm();
        form.setTitle("Edit me");
        form.setMediaType(MediaType.SERIES);
        form.setCollectionStatus(CollectionStatus.ON_HOLD);
        when(service.getForm(23L)).thenReturn(form);

        mockMvc.perform(get("/items/23/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("items/form"))
                .andExpect(model().attribute("itemForm", sameInstance(form)));
    }

    @Test
    void showsPopulatedBookDetailForm() throws Exception {
        CollectionItemForm form = new CollectionItemForm();
        form.setTitle("Edit book");
        form.setMediaType(MediaType.BOOK);
        form.setCollectionStatus(CollectionStatus.COMPLETED);
        form.setBookAuthor("Ursula K. Le Guin");
        form.setBookTotalPages(320);
        form.setSelectedTagIds(Set.of(1L));
        when(service.getForm(23L)).thenReturn(form);
        when(tagService.findAll()).thenReturn(List.of(new Tag("favorite")));

        mockMvc.perform(get("/items/23/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("items/form"))
                .andExpect(content().string(containsString("Ursula K. Le Guin")))
                .andExpect(content().string(containsString("book-detail-panel")))
                .andExpect(content().string(containsString("favorite")));
    }

    @Test
    void updatesItemAndRedirectsToItsDetail() throws Exception {
        CollectionItem updated = mock(CollectionItem.class);
        when(updated.getId()).thenReturn(24L);
        when(service.update(org.mockito.ArgumentMatchers.eq(24L), any(CollectionItemForm.class)))
                .thenReturn(updated);

        mockMvc.perform(post("/items/24")
                        .param("title", "Updated title")
                        .param("mediaType", "BOOK")
                        .param("collectionStatus", "COMPLETED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/items/24"));

        verify(service).update(org.mockito.ArgumentMatchers.eq(24L), org.mockito.ArgumentMatchers.argThat(form ->
                "Updated title".equals(form.getTitle())
                        && form.getMediaType() == MediaType.BOOK
                        && form.getCollectionStatus() == CollectionStatus.COMPLETED
        ));
    }

    @Test
    void rejectsInvalidCreateFormAndKeepsEnteredValues() throws Exception {
        mockMvc.perform(post("/items")
                        .param("title", "   ")
                        .param("mediaType", "MOVIE")
                        .param("collectionStatus", "COMPLETED")
                        .param("rating", "10.55")
                        .param("coverUrl", "not-a-valid-url")
                        .param("description", "keep me"))
                .andExpect(status().isOk())
                .andExpect(view().name("items/form"))
                .andExpect(model().attributeHasFieldErrors("itemForm", "title", "rating", "coverUrl"))
                .andExpect(content().string(containsString("role=\"alert\"")))
                .andExpect(model().attribute("itemForm", hasProperty("description", equalTo("keep me"))));

        verify(service, never()).create(any(CollectionItemForm.class));
    }

    @Test
    void rejectsFinishDateBeforeStartDateWithGlobalError() throws Exception {
        mockMvc.perform(post("/items")
                        .param("title", "Valid title")
                        .param("mediaType", "BOOK")
                        .param("collectionStatus", "COMPLETED")
                        .param("startDate", "2026-03-10")
                        .param("finishDate", "2026-03-09"))
                .andExpect(status().isOk())
                .andExpect(view().name("items/form"))
                .andExpect(model().attributeHasFieldErrorCode("itemForm", "dateRangeValid", "AssertTrue"));

        verify(service, never()).create(any(CollectionItemForm.class));
    }

    @Test
    void rejectsInvalidUpdateFormAndKeepsEnteredValues() throws Exception {
        mockMvc.perform(post("/items/24")
                        .param("title", "")
                        .param("mediaType", "SERIES")
                        .param("collectionStatus", "WISHLIST")
                        .param("notes", "keep me"))
                .andExpect(status().isOk())
                .andExpect(view().name("items/form"))
                .andExpect(model().attributeHasFieldErrors("itemForm", "title"))
                .andExpect(model().attribute("itemForm", hasProperty("notes", equalTo("keep me"))));

        verify(service, never()).update(anyLong(), any(CollectionItemForm.class));
    }

    @Test
    void deletesItemAndRedirectsToList() throws Exception {
        mockMvc.perform(post("/items/25/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/items"));

        verify(service).delete(25L);
    }

    @Test
    void returnsNotFoundForMissingItem() throws Exception {
        when(service.getById(404L)).thenThrow(new CollectionItemNotFoundException(404L));

        mockMvc.perform(get("/items/404"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/404"));
    }

    @Test
    void returnsFriendlyBadRequestPageForMalformedId() throws Exception {
        mockMvc.perform(get("/items/not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("error/400"));
    }
}
