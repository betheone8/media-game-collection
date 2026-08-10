package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.domain.Tag;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SmartFillServiceTests {

    private final SmartFillService service = new SmartFillService();

    @Test
    void parsesBookFieldsInfersTypeDefaultsStatusAndKeepsMultilineDescription() {
        Tag scienceFiction = tag(8L, "科幻");

        SmartFillResult result = service.parse("""
                标题：三体
                作者：刘慈欣
                出版社 = 重庆出版社
                ISBN: 9787536692930
                出版日期：2008年1月1日
                总页数：302 页
                当前页数：120
                评分：9.2 / 10
                简介：文明在宇宙中寻找彼此。
                第二行仍属于简介。
                标签：科幻、尚未创建
                """, List.of(scienceFiction));

        assertEquals("三体", result.form().getTitle());
        assertEquals(MediaType.BOOK, result.form().getMediaType());
        assertEquals(CollectionStatus.WISHLIST, result.form().getCollectionStatus());
        assertEquals("刘慈欣", result.form().getBookAuthor());
        assertEquals(LocalDate.of(2008, 1, 1), result.form().getBookPublicationDate());
        assertEquals(302, result.form().getBookTotalPages());
        assertEquals(120, result.form().getBookCurrentPages());
        assertEquals(new BigDecimal("9.2"), result.form().getRating());
        assertEquals("文明在宇宙中寻找彼此。\n第二行仍属于简介。", result.form().getDescription());
        assertEquals(List.of(8L), result.form().getSelectedTagIds().stream().toList());
        assertTrue(result.matchedFields().contains("媒体类型（自动推断）"));
        assertTrue(result.matchedFields().contains("收藏状态（默认：想要体验）"));
        assertTrue(result.warnings().stream().anyMatch(message -> message.contains("尚未创建")));
    }

    @Test
    void parsesExplicitGameFieldsWithUnitsAndBooleanValues() {
        SmartFillResult result = service.parse("""
                title: Hades
                media type: game
                status: in progress
                developer: Supergiant Games
                game release date: 2020/09/17
                playtime: 42.5 小时
                game progress: 75%
                completed game: no
                all achievements: 否
                """, List.of());

        assertEquals("Hades", result.form().getTitle());
        assertEquals(MediaType.GAME, result.form().getMediaType());
        assertEquals(CollectionStatus.IN_PROGRESS, result.form().getCollectionStatus());
        assertEquals("Supergiant Games", result.form().getGameDeveloper());
        assertEquals(LocalDate.of(2020, 9, 17), result.form().getGameReleaseDate());
        assertEquals(new BigDecimal("42.5"), result.form().getGamePlaytimeHours());
        assertEquals(75, result.form().getGameProgressPercent());
        assertFalse(result.form().getGameCompleted());
        assertFalse(result.form().getGameAllAchievements());
        assertTrue(result.warnings().isEmpty());
    }

    @Test
    void infersSeriesFromEpisodeFields() {
        SmartFillResult result = service.parse("""
                标题：漫长的季节
                首播日期：2023-04-22
                总集数：12
                当前集数：6
                """, List.of());

        assertEquals(MediaType.SERIES, result.form().getMediaType());
        assertEquals(LocalDate.of(2023, 4, 22), result.form().getScreenReleaseDate());
        assertEquals(12, result.form().getScreenTotalEpisodes());
        assertEquals(6, result.form().getScreenCurrentEpisode());
    }

    @Test
    void reportsConflictingSignalsInvalidValuesAndUnmatchedLinesWithoutGuessingType() {
        SmartFillResult result = service.parse("""
                标题：混合测试
                作者：某作者
                开发商：某工作室
                开始日期：下周一
                神秘字段：不会匹配
                一段没有字段名的文字
                """, List.of());

        assertNull(result.form().getMediaType());
        assertNull(result.form().getStartDate());
        assertEquals(CollectionStatus.WISHLIST, result.form().getCollectionStatus());
        assertTrue(result.warnings().stream().anyMatch(message -> message.contains("多种媒体")));
        assertTrue(result.warnings().stream().anyMatch(message -> message.contains("日期无法识别")));
        assertEquals(2, result.unmatchedLines().size());
    }

    @Test
    void explainsBlankInputInsteadOfCreatingDefaults() {
        SmartFillResult result = service.parse("  ", List.of());

        assertEquals(0, result.matchedFieldCount());
        assertNull(result.form().getCollectionStatus());
        assertTrue(result.warnings().stream().anyMatch(message -> message.contains("没有可匹配")));
    }

    private static Tag tag(long id, String name) {
        Tag tag = mock(Tag.class);
        when(tag.getId()).thenReturn(id);
        when(tag.getName()).thenReturn(name);
        return tag;
    }
}
