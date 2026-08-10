package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.domain.Tag;
import com.betheone8.mediagamecollection.web.form.CollectionItemForm;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class SmartFillService {

    private static final int MAX_INPUT_LENGTH = 30_000;
    private static final int MAX_UNMATCHED_LINES = 8;
    private static final Pattern LABELED_LINE = Pattern.compile("^\\s*([^:：=]{1,30})\\s*[:：=]\\s*(.*)$");
    private static final Pattern INTEGER_VALUE = Pattern.compile("[-+]?\\d[\\d,]*");
    private static final Pattern DECIMAL_VALUE = Pattern.compile("[-+]?\\d[\\d,]*(?:\\.\\d+)?");
    private static final Set<Field> MULTILINE_FIELDS = EnumSet.of(Field.DESCRIPTION, Field.NOTES, Field.SCREEN_CAST);
    private static final Map<String, Field> FIELD_ALIASES = aliases();

    public SmartFillResult parse(String source, List<Tag> availableTags) {
        CollectionItemForm form = new CollectionItemForm();
        List<String> matchedFields = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        List<String> unmatchedLines = new ArrayList<>();
        Map<Field, String> values = segment(source, warnings, unmatchedLines);
        EnumSet<MediaType> typeSignals = EnumSet.noneOf(MediaType.class);

        values.forEach((field, value) -> apply(
                field,
                value,
                form,
                availableTags == null ? List.of() : availableTags,
                matchedFields,
                warnings,
                typeSignals
        ));

        if (form.getMediaType() == null && typeSignals.size() == 1) {
            form.setMediaType(typeSignals.iterator().next());
            matchedFields.add("媒体类型（自动推断）");
        } else if (form.getMediaType() == null && typeSignals.size() > 1) {
            warnings.add("检测到多种媒体的专属字段，无法可靠推断媒体类型，请手动选择。");
        }
        if (!matchedFields.isEmpty() && form.getCollectionStatus() == null) {
            form.setCollectionStatus(CollectionStatus.WISHLIST);
            matchedFields.add("收藏状态（默认：想要体验）");
        }

        return new SmartFillResult(
                form,
                List.copyOf(matchedFields),
                List.copyOf(warnings),
                List.copyOf(unmatchedLines)
        );
    }

    private Map<Field, String> segment(String source, List<String> warnings, List<String> unmatchedLines) {
        Map<Field, String> values = new LinkedHashMap<>();
        if (source == null || source.isBlank()) {
            warnings.add("没有可匹配的内容，请先粘贴带字段名的文本。");
            return values;
        }

        String normalizedSource = source;
        if (source.length() > MAX_INPUT_LENGTH) {
            normalizedSource = source.substring(0, MAX_INPUT_LENGTH);
            warnings.add("粘贴内容超过 30000 个字符，只处理了前 30000 个字符。");
        }

        Field activeMultilineField = null;
        for (String rawLine : normalizedSource.split("\\R", -1)) {
            String line = rawLine.strip();
            if (line.isEmpty()) {
                if (activeMultilineField != null && values.containsKey(activeMultilineField)) {
                    values.put(activeMultilineField, values.get(activeMultilineField) + "\n");
                }
                continue;
            }

            Matcher matcher = LABELED_LINE.matcher(line);
            if (matcher.matches()) {
                Field field = FIELD_ALIASES.get(normalize(matcher.group(1)));
                if (field == null) {
                    rememberUnmatched(line, unmatchedLines);
                    activeMultilineField = null;
                    continue;
                }
                String value = matcher.group(2).strip();
                if (values.containsKey(field)) {
                    warnings.add("字段“" + field.displayName + "”出现多次，已保留第一次内容。");
                    activeMultilineField = null;
                    continue;
                }
                values.put(field, value);
                activeMultilineField = MULTILINE_FIELDS.contains(field) ? field : null;
                continue;
            }

            if (activeMultilineField != null) {
                String previous = values.get(activeMultilineField);
                values.put(activeMultilineField, previous.isEmpty() ? line : previous + "\n" + line);
            } else {
                rememberUnmatched(line, unmatchedLines);
            }
        }
        return values;
    }

    private void apply(
            Field field,
            String value,
            CollectionItemForm form,
            List<Tag> availableTags,
            List<String> matchedFields,
            List<String> warnings,
            Set<MediaType> typeSignals
    ) {
        if (value.isBlank()) {
            warnings.add("字段“" + field.displayName + "”没有内容，已跳过。");
            return;
        }

        switch (field) {
            case TITLE -> setText(value, form::setTitle, field, matchedFields);
            case ORIGINAL_TITLE -> setText(value, form::setOriginalTitle, field, matchedFields);
            case MEDIA_TYPE -> parseMediaType(value, form, matchedFields, warnings);
            case STATUS -> parseStatus(value, form, matchedFields, warnings);
            case COVER_URL -> setText(value, form::setCoverUrl, field, matchedFields);
            case DESCRIPTION -> setText(value, form::setDescription, field, matchedFields);
            case RATING -> parseDecimal(value, form::setRating, field, matchedFields, warnings);
            case PLATFORM -> setText(value, form::setPlatform, field, matchedFields);
            case START_DATE -> parseDate(value, form::setStartDate, field, matchedFields, warnings);
            case FINISH_DATE -> parseDate(value, form::setFinishDate, field, matchedFields, warnings);
            case NOTES -> setText(value, form::setNotes, field, matchedFields);
            case BOOK_AUTHOR -> {
                setText(value, form::setBookAuthor, field, matchedFields);
                typeSignals.add(MediaType.BOOK);
            }
            case BOOK_PUBLISHER -> {
                setText(value, form::setBookPublisher, field, matchedFields);
                typeSignals.add(MediaType.BOOK);
            }
            case BOOK_ISBN -> {
                setText(value, form::setBookIsbn, field, matchedFields);
                typeSignals.add(MediaType.BOOK);
            }
            case BOOK_PUBLICATION_DATE -> {
                parseDate(value, form::setBookPublicationDate, field, matchedFields, warnings);
                typeSignals.add(MediaType.BOOK);
            }
            case BOOK_TOTAL_PAGES -> {
                parseInteger(value, form::setBookTotalPages, field, matchedFields, warnings);
                typeSignals.add(MediaType.BOOK);
            }
            case BOOK_CURRENT_PAGES -> {
                parseInteger(value, form::setBookCurrentPages, field, matchedFields, warnings);
                typeSignals.add(MediaType.BOOK);
            }
            case SCREEN_DIRECTOR -> setText(value, form::setScreenDirector, field, matchedFields);
            case SCREEN_CAST -> setText(value, form::setScreenCast, field, matchedFields);
            case SCREEN_RELEASE_DATE -> parseDate(value, form::setScreenReleaseDate, field, matchedFields, warnings);
            case MOVIE_RELEASE_DATE -> {
                parseDate(value, form::setScreenReleaseDate, field, matchedFields, warnings);
                typeSignals.add(MediaType.MOVIE);
            }
            case SERIES_RELEASE_DATE -> {
                parseDate(value, form::setScreenReleaseDate, field, matchedFields, warnings);
                typeSignals.add(MediaType.SERIES);
            }
            case SCREEN_DURATION -> parseInteger(value, form::setScreenDurationMinutes, field, matchedFields, warnings);
            case SCREEN_TOTAL_EPISODES -> {
                parseInteger(value, form::setScreenTotalEpisodes, field, matchedFields, warnings);
                typeSignals.add(MediaType.SERIES);
            }
            case SCREEN_CURRENT_EPISODE -> {
                parseInteger(value, form::setScreenCurrentEpisode, field, matchedFields, warnings);
                typeSignals.add(MediaType.SERIES);
            }
            case GAME_DEVELOPER -> {
                setText(value, form::setGameDeveloper, field, matchedFields);
                typeSignals.add(MediaType.GAME);
            }
            case GAME_PUBLISHER -> {
                setText(value, form::setGamePublisher, field, matchedFields);
                typeSignals.add(MediaType.GAME);
            }
            case GAME_RELEASE_DATE -> {
                parseDate(value, form::setGameReleaseDate, field, matchedFields, warnings);
                typeSignals.add(MediaType.GAME);
            }
            case GAME_PLAYTIME -> {
                parseDecimal(value, form::setGamePlaytimeHours, field, matchedFields, warnings);
                typeSignals.add(MediaType.GAME);
            }
            case GAME_PROGRESS -> {
                parseInteger(value, form::setGameProgressPercent, field, matchedFields, warnings);
                typeSignals.add(MediaType.GAME);
            }
            case GAME_COMPLETED -> {
                parseBoolean(value, form::setGameCompleted, field, matchedFields, warnings);
                typeSignals.add(MediaType.GAME);
            }
            case GAME_ALL_ACHIEVEMENTS -> {
                parseBoolean(value, form::setGameAllAchievements, field, matchedFields, warnings);
                typeSignals.add(MediaType.GAME);
            }
            case TAGS -> parseTags(value, availableTags, form, matchedFields, warnings);
        }
    }

    private void parseMediaType(
            String value,
            CollectionItemForm form,
            List<String> matchedFields,
            List<String> warnings
    ) {
        MediaType type = switch (normalize(value)) {
            case "书", "书籍", "图书", "book" -> MediaType.BOOK;
            case "电影", "影片", "movie", "film" -> MediaType.MOVIE;
            case "剧集", "电视剧", "电视节目", "series", "tv", "show" -> MediaType.SERIES;
            case "游戏", "game" -> MediaType.GAME;
            default -> null;
        };
        if (type == null) {
            warnings.add("无法识别媒体类型“" + compact(value) + "”，请手动选择书籍、电影、剧集或游戏。");
            return;
        }
        form.setMediaType(type);
        matchedFields.add(Field.MEDIA_TYPE.displayName);
    }

    private void parseStatus(
            String value,
            CollectionItemForm form,
            List<String> matchedFields,
            List<String> warnings
    ) {
        CollectionStatus status = switch (normalize(value)) {
            case "想要体验", "想看", "想读", "想玩", "愿望单", "wishlist" -> CollectionStatus.WISHLIST;
            case "已收藏", "收藏", "拥有", "owned" -> CollectionStatus.OWNED;
            case "进行中", "在读", "在看", "在玩", "inprogress" -> CollectionStatus.IN_PROGRESS;
            case "已完成", "读完", "看完", "通关", "completed", "complete" -> CollectionStatus.COMPLETED;
            case "已搁置", "搁置", "暂停", "onhold" -> CollectionStatus.ON_HOLD;
            case "已放弃", "弃坑", "dropped" -> CollectionStatus.DROPPED;
            default -> null;
        };
        if (status == null) {
            warnings.add("无法识别收藏状态“" + compact(value) + "”，请手动选择。");
            return;
        }
        form.setCollectionStatus(status);
        matchedFields.add(Field.STATUS.displayName);
    }

    private void parseDate(
            String value,
            Consumer<LocalDate> setter,
            Field field,
            List<String> matchedFields,
            List<String> warnings
    ) {
        String normalized = value.strip()
                .replace('年', '-')
                .replace('月', '-')
                .replace("日", "")
                .replace('/', '-')
                .replace('.', '-');
        String[] parts = normalized.split("-");
        try {
            if (parts.length != 3) {
                throw new DateTimeException("date must contain three parts");
            }
            LocalDate date = LocalDate.of(
                    Integer.parseInt(parts[0]),
                    Integer.parseInt(parts[1]),
                    Integer.parseInt(parts[2])
            );
            setter.accept(date);
            matchedFields.add(field.displayName);
        } catch (DateTimeException | NumberFormatException exception) {
            warnings.add("字段“" + field.displayName + "”的日期无法识别，请使用 2026-08-10 这样的格式。");
        }
    }

    private void parseInteger(
            String value,
            Consumer<Integer> setter,
            Field field,
            List<String> matchedFields,
            List<String> warnings
    ) {
        Matcher matcher = INTEGER_VALUE.matcher(value);
        try {
            if (!matcher.find()) {
                throw new NumberFormatException("missing integer");
            }
            setter.accept(Integer.valueOf(matcher.group().replace(",", "")));
            matchedFields.add(field.displayName);
        } catch (NumberFormatException exception) {
            warnings.add("字段“" + field.displayName + "”需要填写数字。");
        }
    }

    private void parseDecimal(
            String value,
            Consumer<BigDecimal> setter,
            Field field,
            List<String> matchedFields,
            List<String> warnings
    ) {
        Matcher matcher = DECIMAL_VALUE.matcher(value);
        try {
            if (!matcher.find()) {
                throw new NumberFormatException("missing decimal");
            }
            setter.accept(new BigDecimal(matcher.group().replace(",", "")));
            matchedFields.add(field.displayName);
        } catch (NumberFormatException exception) {
            warnings.add("字段“" + field.displayName + "”需要填写数字。");
        }
    }

    private void parseBoolean(
            String value,
            Consumer<Boolean> setter,
            Field field,
            List<String> matchedFields,
            List<String> warnings
    ) {
        String normalized = normalize(value);
        if (Set.of("是", "已", "有", "true", "yes", "y", "1", "完成").contains(normalized)) {
            setter.accept(true);
            matchedFields.add(field.displayName);
        } else if (Set.of("否", "未", "无", "false", "no", "n", "0", "未完成").contains(normalized)) {
            setter.accept(false);
            matchedFields.add(field.displayName);
        } else {
            warnings.add("字段“" + field.displayName + "”无法识别，请填写“是”或“否”。");
        }
    }

    private void parseTags(
            String value,
            List<Tag> availableTags,
            CollectionItemForm form,
            List<String> matchedFields,
            List<String> warnings
    ) {
        Map<String, Tag> tagsByName = new LinkedHashMap<>();
        availableTags.forEach(tag -> tagsByName.put(tag.getName().strip().toLowerCase(Locale.ROOT), tag));
        Set<Long> selectedIds = new LinkedHashSet<>();
        List<String> missingNames = new ArrayList<>();
        for (String name : value.split("[，,、;；]")) {
            String trimmed = name.strip();
            if (trimmed.isEmpty()) {
                continue;
            }
            Tag tag = tagsByName.get(trimmed.toLowerCase(Locale.ROOT));
            if (tag == null || tag.getId() == null) {
                missingNames.add(trimmed);
            } else {
                selectedIds.add(tag.getId());
            }
        }
        if (!selectedIds.isEmpty()) {
            form.setSelectedTagIds(selectedIds);
            matchedFields.add(Field.TAGS.displayName);
        }
        if (!missingNames.isEmpty()) {
            warnings.add("以下标签尚未创建，未自动勾选：" + String.join("、", missingNames) + "。");
        }
    }

    private void setText(String value, Consumer<String> setter, Field field, List<String> matchedFields) {
        setter.accept(value.strip());
        matchedFields.add(field.displayName);
    }

    private static void rememberUnmatched(String line, List<String> unmatchedLines) {
        if (unmatchedLines.size() < MAX_UNMATCHED_LINES) {
            unmatchedLines.add(compact(line));
        }
    }

    private static String compact(String value) {
        String compact = value.replaceAll("\\s+", " ").strip();
        return compact.length() <= 100 ? compact : compact.substring(0, 100) + "…";
    }

    private static String normalize(String value) {
        return value.toLowerCase(Locale.ROOT).replaceAll("[\\s_\\-—/\\\\（）()【】\\[\\]]", "");
    }

    private static Map<String, Field> aliases() {
        Map<String, Field> aliases = new LinkedHashMap<>();
        register(aliases, Field.TITLE, "标题", "作品名", "名称", "title");
        register(aliases, Field.ORIGINAL_TITLE, "原始标题", "原名", "英文名", "original title");
        register(aliases, Field.MEDIA_TYPE, "媒体类型", "作品类型", "类型", "media type");
        register(aliases, Field.STATUS, "收藏状态", "状态", "进度状态", "status");
        register(aliases, Field.COVER_URL, "封面url", "封面地址", "封面", "图片", "cover url", "image");
        register(aliases, Field.DESCRIPTION, "作品简介", "简介", "介绍", "description");
        register(aliases, Field.RATING, "我的评分", "评分", "rating");
        register(aliases, Field.PLATFORM, "平台载体", "平台", "载体", "platform");
        register(aliases, Field.START_DATE, "开始日期", "开始时间", "start date");
        register(aliases, Field.FINISH_DATE, "完成日期", "完成时间", "finish date");
        register(aliases, Field.NOTES, "个人感想", "感想", "笔记", "备注", "notes");
        register(aliases, Field.BOOK_AUTHOR, "作者", "author");
        register(aliases, Field.BOOK_PUBLISHER, "出版社", "出版方", "book publisher");
        register(aliases, Field.BOOK_ISBN, "isbn", "书号");
        register(aliases, Field.BOOK_PUBLICATION_DATE, "出版日期", "出版时间", "publication date");
        register(aliases, Field.BOOK_TOTAL_PAGES, "总页数", "页数", "total pages");
        register(aliases, Field.BOOK_CURRENT_PAGES, "当前阅读页数", "当前页数", "读到", "current pages");
        register(aliases, Field.SCREEN_DIRECTOR, "导演", "director");
        register(aliases, Field.SCREEN_CAST, "主要创作者主演", "主要创作者", "主演", "演员", "主创", "cast");
        register(aliases, Field.SCREEN_RELEASE_DATE, "上映首播日期", "影视日期", "release date");
        register(aliases, Field.MOVIE_RELEASE_DATE, "上映日期", "上映时间");
        register(aliases, Field.SERIES_RELEASE_DATE, "首播日期", "首播时间");
        register(aliases, Field.SCREEN_DURATION, "片长分钟", "片长", "单集时长", "时长分钟", "duration");
        register(aliases, Field.SCREEN_TOTAL_EPISODES, "总集数", "集数", "total episodes");
        register(aliases, Field.SCREEN_CURRENT_EPISODE, "当前观看集数", "当前集数", "看到第几集", "current episode");
        register(aliases, Field.GAME_DEVELOPER, "开发商", "开发者", "developer");
        register(aliases, Field.GAME_PUBLISHER, "发行商", "game publisher");
        register(aliases, Field.GAME_RELEASE_DATE, "发售日期", "发售时间", "game release date");
        register(aliases, Field.GAME_PLAYTIME, "游玩时长小时", "游玩时长", "游戏时长", "playtime");
        register(aliases, Field.GAME_PROGRESS, "游戏进度", "进度百分比", "game progress");
        register(aliases, Field.GAME_COMPLETED, "已经通关", "是否通关", "已通关", "completed game");
        register(aliases, Field.GAME_ALL_ACHIEVEMENTS, "已达成全成就", "是否全成就", "全成就", "all achievements");
        register(aliases, Field.TAGS, "标签", "tags");
        return Map.copyOf(aliases);
    }

    private static void register(Map<String, Field> aliases, Field field, String... names) {
        for (String name : names) {
            aliases.put(normalize(name), field);
        }
    }

    private enum Field {
        TITLE("标题"),
        ORIGINAL_TITLE("原始标题"),
        MEDIA_TYPE("媒体类型"),
        STATUS("收藏状态"),
        COVER_URL("封面 URL"),
        DESCRIPTION("作品简介"),
        RATING("我的评分"),
        PLATFORM("平台 / 载体"),
        START_DATE("开始日期"),
        FINISH_DATE("完成日期"),
        NOTES("个人感想"),
        BOOK_AUTHOR("作者"),
        BOOK_PUBLISHER("出版社"),
        BOOK_ISBN("ISBN"),
        BOOK_PUBLICATION_DATE("出版日期"),
        BOOK_TOTAL_PAGES("总页数"),
        BOOK_CURRENT_PAGES("当前阅读页数"),
        SCREEN_DIRECTOR("导演"),
        SCREEN_CAST("主要创作者 / 主演"),
        SCREEN_RELEASE_DATE("上映 / 首播日期"),
        MOVIE_RELEASE_DATE("上映日期"),
        SERIES_RELEASE_DATE("首播日期"),
        SCREEN_DURATION("片长 / 单集时长"),
        SCREEN_TOTAL_EPISODES("总集数"),
        SCREEN_CURRENT_EPISODE("当前观看集数"),
        GAME_DEVELOPER("开发商"),
        GAME_PUBLISHER("发行商"),
        GAME_RELEASE_DATE("发售日期"),
        GAME_PLAYTIME("游玩时长"),
        GAME_PROGRESS("游戏进度"),
        GAME_COMPLETED("已经通关"),
        GAME_ALL_ACHIEVEMENTS("全成就"),
        TAGS("标签");

        private final String displayName;

        Field(String displayName) {
            this.displayName = displayName;
        }
    }
}
