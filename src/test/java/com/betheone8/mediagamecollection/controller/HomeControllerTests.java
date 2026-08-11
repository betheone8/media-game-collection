package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.service.DashboardStats;
import com.betheone8.mediagamecollection.service.StatsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.sameInstance;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(HomeController.class)
class HomeControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StatsService statsService;

    @Test
    void showsDashboardWithStats() throws Exception {
        DashboardStats stats = new DashboardStats(
                0,
                Map.of(),
                Map.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of()
        );
        when(statsService.getDashboardStats()).thenReturn(stats);

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attribute("stats", sameInstance(stats)))
                .andExpect(model().attribute("maxRatingBucket", 0L))
                .andExpect(model().attribute("maxYearly", 0L))
                .andExpect(content().string(containsString("id=\"main-content\"")))
                .andExpect(content().string(containsString("Private archive")))
                .andExpect(content().string(containsString("href=\"#main-content\"")))
                .andExpect(content().string(matchesPattern("(?s).*aria-current=\"page\"[^>]*>首页</a>.*")))
                .andExpect(content().string(containsString("aria-expanded=\"false\"")))
                .andExpect(content().string(containsString("aria-controls=\"site-nav\"")))
                .andExpect(content().string(containsString("id=\"site-nav\" aria-label=\"主导航\"")))
                .andExpect(content().string(containsString("id=\"open-command-palette\"")))
                .andExpect(content().string(containsString("aria-haspopup=\"dialog\" aria-controls=\"command-palette\"")))
                .andExpect(content().string(containsString("id=\"command-palette\" aria-labelledby=\"command-palette-title\"")))
                .andExpect(content().string(containsString("id=\"command-search-input\"")))
                .andExpect(content().string(containsString("aria-label=\"快速前往结果\"")))
                .andExpect(content().string(containsString("data-command-recent-list")))
                .andExpect(content().string(containsString("data-command-library-search")))
                .andExpect(content().string(containsString("data-command-query")))
                .andExpect(content().string(containsString("data-command-search=\"添加 新建 条目 add create 自动填写\"")))
                .andExpect(content().string(containsString("data-command-search=\"年度回顾 review 年终总结 时光回廊 统计 timeline\"")))
                .andExpect(content().string(containsString("data-command-search=\"典藏年轮 chronicle 编年史 时间线 生涯 历史 archive\"")))
                .andExpect(content().string(containsString("data-command-search=\"今日策展 discover 发现 推荐 随机 继续体验 重逢\"")))
                .andExpect(content().string(containsString("data-command-search=\"收藏星图 constellation 宇宙 关系 标签 图谱 atlas\"")))
                .andExpect(content().string(containsString("data-command-search=\"主题展厅 exhibitions 标签 策展 专题 画廊 gallery museum\"")))
                .andExpect(content().string(containsString("data-command-search=\"作品对照 compare 比较 差异 共同点 并排 versus\"")))
                .andExpect(content().string(containsString("data-command-search=\"体验航程 journeys progress 进度 阅读 集数 游戏 进行中 搁置 voyage\"")))
                .andExpect(content().string(containsString("href=\"/review\"")))
                .andExpect(content().string(containsString("href=\"/chronicle\"")))
                .andExpect(content().string(containsString("href=\"/discover\"")))
                .andExpect(content().string(containsString("href=\"/constellation\"")))
                .andExpect(content().string(containsString("href=\"/exhibitions\"")))
                .andExpect(content().string(containsString("href=\"/compare\"")))
                .andExpect(content().string(containsString("href=\"/journeys\"")))
                .andExpect(content().string(containsString("src=\"/js/app.js\"")));
    }

    @Test
    void showsRecentCollectionAsHeroArchiveWall() throws Exception {
        CollectionItem item = mock(CollectionItem.class);
        when(item.getId()).thenReturn(42L);
        when(item.getTitle()).thenReturn("A recent archive");
        when(item.getMediaType()).thenReturn(MediaType.BOOK);
        when(item.getCoverUrl()).thenReturn("https://example.com/recent.jpg");
        DashboardStats stats = new DashboardStats(
                1,
                Map.of(MediaType.BOOK, 1L),
                Map.of(CollectionStatus.IN_PROGRESS, 1L, CollectionStatus.COMPLETED, 0L),
                List.of(),
                List.of(),
                List.of(),
                List.of(item),
                List.of(),
                List.of()
        );
        when(statsService.getDashboardStats()).thenReturn(stats);

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("aria-label=\"最近加入的收藏展墙\"")))
                .andExpect(content().string(containsString("A recent archive")))
                .andExpect(content().string(containsString("aria-label=\"打开 A recent archive\"")))
                .andExpect(content().string(containsString("src=\"https://example.com/recent.jpg\"")))
                .andExpect(content().string(containsString("data-cover-image")))
                .andExpect(content().string(containsString("data-cover-fallback")))
                .andExpect(content().string(containsString("hidden=\"hidden\"")))
                .andExpect(content().string(containsString("封面暂不可用")))
                .andExpect(content().string(containsString("href=\"/items/42\"")));
    }
}
