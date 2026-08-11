package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.BookDetail;
import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.GameDetail;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.domain.ScreenDetail;
import com.betheone8.mediagamecollection.domain.Tag;
import com.betheone8.mediagamecollection.repository.CollectionItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class ComparisonService {

    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final CollectionItemRepository collectionItemRepository;

    public ComparisonService(CollectionItemRepository collectionItemRepository) {
        this.collectionItemRepository = collectionItemRepository;
    }

    @Transactional(readOnly = true)
    public ItemComparison compare(Long leftId, Long rightId) {
        List<CollectionItem> options = collectionItemRepository.findAllByOrderByUpdatedAtDesc();
        ComparisonProfile left = leftId == null ? null : profile(load(leftId));
        ComparisonProfile right = rightId == null ? null : profile(load(rightId));
        boolean sameSelection = leftId != null && leftId.equals(rightId);

        if (left == null || right == null || sameSelection) {
            return new ItemComparison(options, left, right, List.of(), List.of(), List.of(), List.of(), sameSelection);
        }

        TagComparison tags = compareTags(left.item(), right.item());
        return new ItemComparison(
                options,
                left,
                right,
                commonFacts(left.item(), right.item()),
                tags.shared(),
                tags.leftOnly(),
                tags.rightOnly(),
                false
        );
    }

    private CollectionItem load(Long id) {
        return collectionItemRepository.findWithDetailsById(id)
                .orElseThrow(() -> new CollectionItemNotFoundException(id));
    }

    private static ComparisonProfile profile(CollectionItem item) {
        List<ProfileFact> facts = new ArrayList<>();
        switch (item.getMediaType()) {
            case BOOK -> addBookFacts(facts, item.getBookDetail());
            case MOVIE, SERIES -> addScreenFacts(facts, item.getScreenDetail(), item.getMediaType() == MediaType.SERIES);
            case GAME -> addGameFacts(facts, item.getGameDetail());
        }
        return new ComparisonProfile(item, List.copyOf(facts));
    }

    private static List<ComparisonFact> commonFacts(CollectionItem left, CollectionItem right) {
        List<ComparisonFact> facts = new ArrayList<>();
        addComparison(facts, "媒体类型", left.getMediaType().getDisplayName(), right.getMediaType().getDisplayName());
        addComparison(facts, "收藏状态", left.getCollectionStatus().getDisplayName(), right.getCollectionStatus().getDisplayName());
        addComparison(facts, "我的评分", rating(left.getRating()), rating(right.getRating()));
        addComparison(facts, "平台 / 载体", left.getPlatform(), right.getPlatform());
        addComparison(facts, "开始日期", date(left.getStartDate()), date(right.getStartDate()));
        addComparison(facts, "完成日期", date(left.getFinishDate()), date(right.getFinishDate()));
        addComparison(facts, "加入收藏", dateTime(left.getCreatedAt()), dateTime(right.getCreatedAt()));
        return List.copyOf(facts);
    }

    private static void addComparison(List<ComparisonFact> facts, String label, String left, String right) {
        String normalizedLeft = blankToNull(left);
        String normalizedRight = blankToNull(right);
        if (normalizedLeft == null && normalizedRight == null) {
            return;
        }
        facts.add(new ComparisonFact(
                label,
                normalizedLeft == null ? "尚未记录" : normalizedLeft,
                normalizedRight == null ? "尚未记录" : normalizedRight,
                normalizedLeft != null && normalizedLeft.equalsIgnoreCase(normalizedRight)
        ));
    }

    private static void addBookFacts(List<ProfileFact> facts, BookDetail detail) {
        if (detail == null) {
            return;
        }
        addFact(facts, "作者", detail.getAuthor());
        addFact(facts, "出版社", detail.getPublisher());
        addFact(facts, "ISBN", detail.getIsbn());
        addFact(facts, "出版日期", date(detail.getPublicationDate()));
        addFact(facts, "总页数", unit(detail.getTotalPages(), "页"));
        if (detail.getCurrentPages() != null) {
            String progress = detail.getTotalPages() == null
                    ? detail.getCurrentPages() + " 页"
                    : detail.getCurrentPages() + " / " + detail.getTotalPages() + " 页";
            addFact(facts, "阅读进度", progress);
        }
    }

    private static void addScreenFacts(List<ProfileFact> facts, ScreenDetail detail, boolean series) {
        if (detail == null) {
            return;
        }
        addFact(facts, "导演 / 主创", detail.getDirector());
        addFact(facts, series ? "首播日期" : "上映日期", date(detail.getReleaseDate()));
        addFact(facts, "单集 / 片长", unit(detail.getDurationMinutes(), "分钟"));
        addFact(facts, "主要演员", detail.getCast());
        addFact(facts, "总集数", unit(detail.getTotalEpisodes(), "集"));
        if (detail.getCurrentEpisode() != null) {
            String progress = detail.getTotalEpisodes() == null
                    ? "第 " + detail.getCurrentEpisode() + " 集"
                    : detail.getCurrentEpisode() + " / " + detail.getTotalEpisodes() + " 集";
            addFact(facts, "观看进度", progress);
        }
    }

    private static void addGameFacts(List<ProfileFact> facts, GameDetail detail) {
        if (detail == null) {
            return;
        }
        addFact(facts, "开发商", detail.getDeveloper());
        addFact(facts, "发行商", detail.getPublisher());
        addFact(facts, "发售日期", date(detail.getReleaseDate()));
        addFact(facts, "游玩时长", decimalUnit(detail.getPlaytimeHours(), "小时"));
        addFact(facts, "游戏进度", unit(detail.getProgressPercent(), "%"));
        addFact(facts, "通关状态", booleanLabel(detail.getCompleted(), "已通关", "未通关"));
        addFact(facts, "成就状态", booleanLabel(detail.getAllAchievements(), "已达成全成就", "未达成全成就"));
    }

    private static void addFact(List<ProfileFact> facts, String label, String value) {
        String normalized = blankToNull(value);
        if (normalized != null) {
            facts.add(new ProfileFact(label, normalized));
        }
    }

    private static TagComparison compareTags(CollectionItem left, CollectionItem right) {
        Set<String> leftTags = tagNames(left);
        Set<String> rightTags = tagNames(right);
        List<String> shared = leftTags.stream().filter(rightTags::contains).sorted(String.CASE_INSENSITIVE_ORDER).toList();
        List<String> leftOnly = leftTags.stream().filter(tag -> !rightTags.contains(tag)).sorted(String.CASE_INSENSITIVE_ORDER).toList();
        List<String> rightOnly = rightTags.stream().filter(tag -> !leftTags.contains(tag)).sorted(String.CASE_INSENSITIVE_ORDER).toList();
        return new TagComparison(shared, leftOnly, rightOnly);
    }

    private static Set<String> tagNames(CollectionItem item) {
        Set<String> names = new LinkedHashSet<>();
        if (item.getTags() != null) {
            item.getTags().stream()
                    .map(Tag::getName)
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .filter(name -> !name.isEmpty())
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .forEach(names::add);
        }
        return names;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static String date(LocalDate value) {
        return value == null ? null : value.toString();
    }

    private static String dateTime(LocalDateTime value) {
        return value == null ? null : value.format(DATE_TIME_FORMAT);
    }

    private static String rating(BigDecimal value) {
        return value == null ? null : value.toPlainString() + " / 10.0";
    }

    private static String unit(Integer value, String unit) {
        return value == null ? null : value + " " + unit;
    }

    private static String decimalUnit(BigDecimal value, String unit) {
        return value == null ? null : value.toPlainString() + " " + unit;
    }

    private static String booleanLabel(Boolean value, String trueLabel, String falseLabel) {
        return value == null ? null : Boolean.TRUE.equals(value) ? trueLabel : falseLabel;
    }

    private record TagComparison(List<String> shared, List<String> leftOnly, List<String> rightOnly) {
    }
}
