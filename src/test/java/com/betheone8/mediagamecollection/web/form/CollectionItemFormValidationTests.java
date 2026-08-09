package com.betheone8.mediagamecollection.web.form;

import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.MediaType;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CollectionItemFormValidationTests {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void acceptsCompleteValidForm() {
        assertTrue(validator.validate(validForm()).isEmpty());
    }

    @Test
    void rejectsBlankTitleAndMissingRequiredEnums() {
        CollectionItemForm form = validForm();
        form.setTitle("   ");
        form.setMediaType(null);
        form.setCollectionStatus(null);

        Set<ConstraintViolation<CollectionItemForm>> violations = validator.validate(form);

        assertEquals(3, violations.size());
        assertTrue(violations.stream().anyMatch(v -> "标题不能为空".equals(v.getMessage())));
        assertTrue(violations.stream().anyMatch(v -> "请选择媒体类型".equals(v.getMessage())));
        assertTrue(violations.stream().anyMatch(v -> "请选择收藏状态".equals(v.getMessage())));
    }

    @Test
    void rejectsRatingsOutsideRangeOrWithTooManyDecimalPlaces() {
        CollectionItemForm form = validForm();
        form.setRating(new BigDecimal("10.55"));
        assertTrue(validator.validate(form).stream()
                .anyMatch(v -> "评分最多保留一位小数".equals(v.getMessage())));

        form.setRating(new BigDecimal("9.5"));
        assertTrue(validator.validate(form).isEmpty());

        form.setRating(new BigDecimal("10.0"));
        assertTrue(validator.validate(form).isEmpty());

        form.setRating(new BigDecimal("-0.1"));
        assertTrue(validator.validate(form).stream()
                .anyMatch(v -> "评分不能低于 0.0".equals(v.getMessage())));

        form.setRating(new BigDecimal("10.1"));
        assertTrue(validator.validate(form).stream()
                .anyMatch(v -> "评分不能高于 10.0".equals(v.getMessage())));
    }

    @Test
    void rejectsMalformedCoverUrlButAllowsBlank() {
        CollectionItemForm form = validForm();
        form.setCoverUrl("not-a-valid-url");
        assertTrue(validator.validate(form).stream()
                .anyMatch(v -> "封面 URL 格式不正确".equals(v.getMessage())));

        form.setCoverUrl("");
        assertTrue(validator.validate(form).isEmpty());

        form.setCoverUrl(null);
        assertTrue(validator.validate(form).isEmpty());
    }

    @Test
    void rejectsFinishDateBeforeStartDate() {
        CollectionItemForm form = validForm();
        form.setStartDate(LocalDate.of(2026, 5, 2));
        form.setFinishDate(LocalDate.of(2026, 5, 1));

        assertTrue(validator.validate(form).stream()
                .anyMatch(v -> "完成日期不能早于开始日期".equals(v.getMessage())));
    }

    @Test
    void rejectsInvalidTypeDetailNumbers() {
        CollectionItemForm form = validForm();
        form.setMediaType(MediaType.BOOK);
        form.setBookTotalPages(0);
        assertTrue(validator.validate(form).stream()
                .anyMatch(v -> "总页数至少为 1".equals(v.getMessage())));

        form.setBookTotalPages(320);
        assertTrue(validator.validate(form).isEmpty());

        form.setMediaType(MediaType.GAME);
        form.setGamePlaytimeHours(new BigDecimal("-1"));
        assertTrue(validator.validate(form).stream()
                .anyMatch(v -> "游玩时长不能为负数".equals(v.getMessage())));
    }

    @Test
    void rejectsProgressBeyondTotals() {
        CollectionItemForm form = validForm();
        form.setMediaType(MediaType.BOOK);
        form.setBookTotalPages(100);
        form.setBookCurrentPages(101);
        assertTrue(validator.validate(form).stream()
                .anyMatch(v -> "当前阅读页数不能超过总页数".equals(v.getMessage())));

        form.setMediaType(MediaType.SERIES);
        form.setScreenTotalEpisodes(10);
        form.setScreenCurrentEpisode(11);
        assertTrue(validator.validate(form).stream()
                .anyMatch(v -> "当前观看集数不能超过总集数".equals(v.getMessage())));

        form.setMediaType(MediaType.GAME);
        form.setGameProgressPercent(101);
        assertTrue(validator.validate(form).stream()
                .anyMatch(v -> "游戏进度不能超过 100%".equals(v.getMessage())));
    }

    private static CollectionItemForm validForm() {
        CollectionItemForm form = new CollectionItemForm();
        form.setTitle("Sample item");
        form.setMediaType(MediaType.BOOK);
        form.setCollectionStatus(CollectionStatus.IN_PROGRESS);
        return form;
    }
}
