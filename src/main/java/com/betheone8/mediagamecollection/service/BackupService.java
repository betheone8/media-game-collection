package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.BookDetail;
import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.ExperienceLog;
import com.betheone8.mediagamecollection.domain.GameDetail;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.domain.ScreenDetail;
import com.betheone8.mediagamecollection.domain.Tag;
import com.betheone8.mediagamecollection.repository.CollectionItemRepository;
import com.betheone8.mediagamecollection.repository.TagRepository;
import com.betheone8.mediagamecollection.web.form.CollectionItemForm;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

@Service
public class BackupService {

    public static final String FORMAT = "mediashelf-backup";
    public static final int VERSION = 1;

    private static final String[] CSV_HEADERS = {
            "title", "originalTitle", "mediaType", "collectionStatus", "coverUrl", "description",
            "rating", "platform", "startDate", "finishDate", "notes",
            "bookAuthor", "bookPublisher", "bookIsbn", "bookPublicationDate", "bookTotalPages", "bookCurrentPages",
            "screenDirector", "screenCast", "screenReleaseDate", "screenDurationMinutes", "screenTotalEpisodes", "screenCurrentEpisode",
            "gameDeveloper", "gamePublisher", "gameReleaseDate", "gamePlaytimeHours", "gameCompleted", "gameAllAchievements", "gameProgressPercent",
            "tags", "experienceLogs"
    };

    private final CollectionItemRepository repository;
    private final TagRepository tagRepository;
    private final CollectionItemService itemService;
    private final ObjectMapper objectMapper;

    public BackupService(
            CollectionItemRepository repository,
            TagRepository tagRepository,
            CollectionItemService itemService,
            ObjectMapper objectMapper
    ) {
        this.repository = repository;
        this.tagRepository = tagRepository;
        this.itemService = itemService;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public String exportJson() {
        BackupEnvelope envelope = new BackupEnvelope(
                FORMAT,
                VERSION,
                LocalDateTime.now().toString(),
                toRecords()
        );
        try {
            return objectMapper.writeValueAsString(envelope);
        } catch (JacksonException exception) {
            throw new IllegalStateException("无法生成 JSON 备份", exception);
        }
    }

    @Transactional(readOnly = true)
    public String exportCsv() {
        StringWriter out = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(
                out,
                CSVFormat.DEFAULT.builder().setHeader(CSV_HEADERS).get()
        )) {
            for (BackupItemRecord item : toRecords()) {
                printer.printRecord(
                        item.title(),
                        item.originalTitle(),
                        item.mediaType(),
                        item.collectionStatus(),
                        item.coverUrl(),
                        item.description(),
                        item.rating(),
                        item.platform(),
                        item.startDate(),
                        item.finishDate(),
                        item.notes(),
                        bookField(item, BackupItemRecord.BookDetail::author),
                        bookField(item, BackupItemRecord.BookDetail::publisher),
                        bookField(item, BackupItemRecord.BookDetail::isbn),
                        bookField(item, BackupItemRecord.BookDetail::publicationDate),
                        bookField(item, BackupItemRecord.BookDetail::totalPages),
                        bookField(item, BackupItemRecord.BookDetail::currentPages),
                        screenField(item, BackupItemRecord.ScreenDetail::director),
                        screenField(item, BackupItemRecord.ScreenDetail::cast),
                        screenField(item, BackupItemRecord.ScreenDetail::releaseDate),
                        screenField(item, BackupItemRecord.ScreenDetail::durationMinutes),
                        screenField(item, BackupItemRecord.ScreenDetail::totalEpisodes),
                        screenField(item, BackupItemRecord.ScreenDetail::currentEpisode),
                        gameField(item, BackupItemRecord.GameDetail::developer),
                        gameField(item, BackupItemRecord.GameDetail::publisher),
                        gameField(item, BackupItemRecord.GameDetail::releaseDate),
                        gameField(item, BackupItemRecord.GameDetail::playtimeHours),
                        gameField(item, BackupItemRecord.GameDetail::completed),
                        gameField(item, BackupItemRecord.GameDetail::allAchievements),
                        gameField(item, BackupItemRecord.GameDetail::progressPercent),
                        jsonOrEmpty(item.tags()),
                        jsonOrEmpty(item.experienceLogs())
                );
            }
        } catch (IOException exception) {
            throw new IllegalStateException("无法生成 CSV 备份", exception);
        }
        return out.toString();
    }

    @Transactional
    public ImportResult importJson(String payload) {
        Objects.requireNonNull(payload, "payload must not be null");
        BackupEnvelope envelope;
        try {
            envelope = objectMapper.readValue(payload, BackupEnvelope.class);
        } catch (JacksonException exception) {
            throw new IllegalArgumentException("JSON 文件无法解析，请确认是 MediaShelf 导出的备份文件。");
        }
        if (envelope == null || !FORMAT.equals(envelope.format())) {
            throw new IllegalArgumentException("不是 MediaShelf 备份文件（缺少 format 标识）。");
        }
        if (envelope.version() != VERSION) {
            throw new IllegalArgumentException("不支持的备份版本：" + envelope.version() + "，当前支持版本 1。");
        }
        List<BackupItemRecord> items = envelope.items() == null ? List.of() : envelope.items();
        List<ImportRowResult> rows = new ArrayList<>();
        for (int index = 0; index < items.size(); index++) {
            importItem(items.get(index), index + 1, rows);
        }
        return new ImportResult(List.copyOf(rows));
    }

    @Transactional
    public ImportResult importCsv(String payload) {
        Objects.requireNonNull(payload, "payload must not be null");
        if (payload.isBlank()) {
            throw new IllegalArgumentException("CSV 文件为空。");
        }
        List<ImportRowResult> rows = new ArrayList<>();
        try (CSVParser parser = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .get()
                .parse(new StringReader(payload))) {
            List<String> headers = parser.getHeaderNames();
            if (!headers.contains("title") || !headers.contains("mediaType") || !headers.contains("collectionStatus")) {
                throw new IllegalArgumentException("CSV 缺少必要列（title / mediaType / collectionStatus）。");
            }
            int rowNumber = 1;
            for (CSVRecord record : parser) {
                try {
                    importItem(fromCsvRecord(record), rowNumber, rows);
                } catch (RuntimeException exception) {
                    String title = getOptional(record, "title");
                    rows.add(new ImportRowResult(
                            rowNumber,
                            title == null || title.isBlank() ? "第 " + rowNumber + " 行" : title,
                            ImportOutcome.FAILED,
                            exception.getMessage()
                    ));
                }
                rowNumber++;
            }
        } catch (IOException exception) {
            throw new IllegalArgumentException("CSV 文件无法解析：" + exception.getMessage());
        }
        return new ImportResult(List.copyOf(rows));
    }

    private void importItem(BackupItemRecord item, int rowNumber, List<ImportRowResult> rows) {
        String title = item == null ? null : item.title();
        try {
            ImportIdentity identity = parseImportIdentity(item);
            if (repository.existsByMediaTypeAndTitle(identity.mediaType(), identity.title())) {
                rows.add(new ImportRowResult(
                        rowNumber,
                        identity.title(),
                        ImportOutcome.SKIPPED_DUPLICATE,
                        "已跳过（与现有条目重复）"
                ));
                return;
            }
            CollectionItemForm form = toForm(item);
            CollectionItem saved = itemService.create(form);
            attachLogs(saved, item.experienceLogs());
            rows.add(new ImportRowResult(rowNumber, identity.title(), ImportOutcome.IMPORTED, "已导入"));
        } catch (RuntimeException exception) {
            rows.add(new ImportRowResult(
                    rowNumber,
                    title == null || title.isBlank() ? "第 " + rowNumber + " 行" : title,
                    ImportOutcome.FAILED,
                    exception.getMessage()
            ));
        }
    }

    private static ImportIdentity parseImportIdentity(BackupItemRecord item) {
        if (item == null) {
            throw new IllegalArgumentException("条目数据为空");
        }
        String title = require(trimToNull(item.title()), "标题不能为空");
        if (title.length() > 255) {
            throw new IllegalArgumentException("标题不能超过 255 个字符");
        }
        MediaType mediaType = parseEnum(
                MediaType.class,
                require(trimToNull(item.mediaType()), "媒体类型不能为空"),
                "媒体类型不正确"
        );
        return new ImportIdentity(title, mediaType);
    }

    private List<BackupItemRecord> toRecords() {
        List<BackupItemRecord> records = new ArrayList<>();
        for (CollectionItem item : repository.findAllByOrderByUpdatedAtDesc()) {
            records.add(toRecord(item));
        }
        return records;
    }

    private static BackupItemRecord toRecord(CollectionItem item) {
        BackupItemRecord.BookDetail book = null;
        if (item.getBookDetail() != null) {
            BookDetail detail = item.getBookDetail();
            book = new BackupItemRecord.BookDetail(
                    detail.getAuthor(),
                    detail.getPublisher(),
                    detail.getIsbn(),
                    toDateString(detail.getPublicationDate()),
                    detail.getTotalPages(),
                    detail.getCurrentPages()
            );
        }
        BackupItemRecord.ScreenDetail screen = null;
        if (item.getScreenDetail() != null) {
            ScreenDetail detail = item.getScreenDetail();
            screen = new BackupItemRecord.ScreenDetail(
                    detail.getDirector(),
                    detail.getCast(),
                    toDateString(detail.getReleaseDate()),
                    detail.getDurationMinutes(),
                    detail.getTotalEpisodes(),
                    detail.getCurrentEpisode()
            );
        }
        BackupItemRecord.GameDetail game = null;
        if (item.getGameDetail() != null) {
            GameDetail detail = item.getGameDetail();
            game = new BackupItemRecord.GameDetail(
                    detail.getDeveloper(),
                    detail.getPublisher(),
                    toDateString(detail.getReleaseDate()),
                    detail.getPlaytimeHours(),
                    detail.getCompleted(),
                    detail.getAllAchievements(),
                    detail.getProgressPercent()
            );
        }
        List<String> tags = item.getTags().stream()
                .map(Tag::getName)
                .sorted()
                .toList();
        List<BackupItemRecord.ExperienceLogRecord> logs = item.getExperienceLogs().stream()
                .map(log -> new BackupItemRecord.ExperienceLogRecord(log.getContent(), log.getRecordedAt().toString()))
                .toList();
        return new BackupItemRecord(
                item.getTitle(),
                item.getOriginalTitle(),
                item.getMediaType().name(),
                item.getCollectionStatus().name(),
                item.getCoverUrl(),
                item.getDescription(),
                item.getRating(),
                item.getPlatform(),
                toDateString(item.getStartDate()),
                toDateString(item.getFinishDate()),
                item.getNotes(),
                book,
                screen,
                game,
                tags,
                logs
        );
    }

    private BackupItemRecord fromCsvRecord(CSVRecord record) {
        return new BackupItemRecord(
                trimToNull(getOptional(record, "title")),
                trimToNull(getOptional(record, "originalTitle")),
                trimToNull(getOptional(record, "mediaType")),
                trimToNull(getOptional(record, "collectionStatus")),
                trimToNull(getOptional(record, "coverUrl")),
                trimToNull(getOptional(record, "description")),
                parseDecimal(getOptional(record, "rating")),
                trimToNull(getOptional(record, "platform")),
                trimToNull(getOptional(record, "startDate")),
                trimToNull(getOptional(record, "finishDate")),
                trimToNull(getOptional(record, "notes")),
                new BackupItemRecord.BookDetail(
                        trimToNull(getOptional(record, "bookAuthor")),
                        trimToNull(getOptional(record, "bookPublisher")),
                        trimToNull(getOptional(record, "bookIsbn")),
                        trimToNull(getOptional(record, "bookPublicationDate")),
                        parseInt(getOptional(record, "bookTotalPages")),
                        parseInt(getOptional(record, "bookCurrentPages"))
                ),
                new BackupItemRecord.ScreenDetail(
                        trimToNull(getOptional(record, "screenDirector")),
                        trimToNull(getOptional(record, "screenCast")),
                        trimToNull(getOptional(record, "screenReleaseDate")),
                        parseInt(getOptional(record, "screenDurationMinutes")),
                        parseInt(getOptional(record, "screenTotalEpisodes")),
                        parseInt(getOptional(record, "screenCurrentEpisode"))
                ),
                new BackupItemRecord.GameDetail(
                        trimToNull(getOptional(record, "gameDeveloper")),
                        trimToNull(getOptional(record, "gamePublisher")),
                        trimToNull(getOptional(record, "gameReleaseDate")),
                        parseDecimal(getOptional(record, "gamePlaytimeHours")),
                        parseBoolean(getOptional(record, "gameCompleted")),
                        parseBoolean(getOptional(record, "gameAllAchievements")),
                        parseInt(getOptional(record, "gameProgressPercent"))
                ),
                parseStringList(getOptional(record, "tags")),
                parseLogList(getOptional(record, "experienceLogs"))
        );
    }

    private CollectionItemForm toForm(BackupItemRecord item) {
        if (item == null) {
            throw new IllegalArgumentException("条目数据为空");
        }
        String title = require(trimToNull(item.title()), "标题不能为空");
        if (title.length() > 255) {
            throw new IllegalArgumentException("标题不能超过 255 个字符");
        }
        MediaType mediaType = parseEnum(
                MediaType.class,
                require(trimToNull(item.mediaType()), "媒体类型不能为空"),
                "媒体类型不正确"
        );
        CollectionStatus status = parseEnum(
                CollectionStatus.class,
                require(trimToNull(item.collectionStatus()), "收藏状态不能为空"),
                "收藏状态不正确"
        );
        LocalDate startDate = parseDateOrNull(item.startDate(), "开始日期");
        LocalDate finishDate = parseDateOrNull(item.finishDate(), "完成日期");
        if (startDate != null && finishDate != null && finishDate.isBefore(startDate)) {
            throw new IllegalArgumentException("完成日期不能早于开始日期");
        }
        validateExperienceLogs(item.experienceLogs());

        CollectionItemForm form = new CollectionItemForm();
        form.setTitle(title);
        form.setOriginalTitle(optionalLength(item.originalTitle(), 255, "原始标题"));
        form.setMediaType(mediaType);
        form.setCollectionStatus(status);
        form.setCoverUrl(optionalLength(item.coverUrl(), 1000, "封面 URL"));
        form.setDescription(optionalLength(item.description(), 10000, "作品简介"));
        form.setRating(parseDecimalRange(item.rating(), "评分", new BigDecimal("0.0"), new BigDecimal("10.0"), 1));
        form.setPlatform(optionalLength(item.platform(), 255, "平台信息"));
        form.setStartDate(startDate);
        form.setFinishDate(finishDate);
        form.setNotes(optionalLength(item.notes(), 10000, "个人感想"));
        applyBook(form, item.bookDetail());
        applyScreen(form, item.screenDetail());
        applyGame(form, item.gameDetail());
        form.setSelectedTagIds(resolveTags(item.tags()));
        return form;
    }

    private static void applyBook(CollectionItemForm form, BackupItemRecord.BookDetail detail) {
        if (detail == null) {
            return;
        }
        form.setBookAuthor(optionalLength(detail.author(), 255, "作者"));
        form.setBookPublisher(optionalLength(detail.publisher(), 255, "出版社"));
        form.setBookIsbn(optionalLength(detail.isbn(), 32, "ISBN"));
        form.setBookPublicationDate(parseDateOrNull(detail.publicationDate(), "出版日期"));
        Integer totalPages = parseIntRange(detail.totalPages(), "总页数", 1, 1000000);
        Integer currentPages = parseIntRange(detail.currentPages(), "当前阅读页数", 0, 1000000);
        if (totalPages != null && currentPages != null && currentPages > totalPages) {
            throw new IllegalArgumentException("当前阅读页数不能超过总页数");
        }
        form.setBookTotalPages(totalPages);
        form.setBookCurrentPages(currentPages);
    }

    private static void applyScreen(CollectionItemForm form, BackupItemRecord.ScreenDetail detail) {
        if (detail == null) {
            return;
        }
        form.setScreenDirector(optionalLength(detail.director(), 255, "导演"));
        form.setScreenCast(optionalLength(detail.cast(), 1000, "主要创作者"));
        form.setScreenReleaseDate(parseDateOrNull(detail.releaseDate(), "上映日期"));
        form.setScreenDurationMinutes(parseIntRange(detail.durationMinutes(), "片长", 1, 100000));
        Integer totalEpisodes = parseIntRange(detail.totalEpisodes(), "总集数", 1, 10000);
        Integer currentEpisode = parseIntRange(detail.currentEpisode(), "当前观看集数", 0, 10000);
        if (totalEpisodes != null && currentEpisode != null && currentEpisode > totalEpisodes) {
            throw new IllegalArgumentException("当前观看集数不能超过总集数");
        }
        form.setScreenTotalEpisodes(totalEpisodes);
        form.setScreenCurrentEpisode(currentEpisode);
    }

    private static void applyGame(CollectionItemForm form, BackupItemRecord.GameDetail detail) {
        if (detail == null) {
            return;
        }
        form.setGameDeveloper(optionalLength(detail.developer(), 255, "开发商"));
        form.setGamePublisher(optionalLength(detail.publisher(), 255, "发行商"));
        form.setGameReleaseDate(parseDateOrNull(detail.releaseDate(), "发售日期"));
        form.setGamePlaytimeHours(parseDecimalRange(
                detail.playtimeHours(),
                "游玩时长",
                new BigDecimal("0.0"),
                new BigDecimal("100000.0"),
                1
        ));
        form.setGameCompleted(detail.completed());
        form.setGameAllAchievements(detail.allAchievements());
        form.setGameProgressPercent(parseIntRange(detail.progressPercent(), "游戏进度", 0, 100));
    }

    private Set<Long> resolveTags(List<String> names) {
        Set<Long> ids = new LinkedHashSet<>();
        if (names == null || names.isEmpty()) {
            return ids;
        }
        for (String raw : names) {
            String name = trimToNull(raw);
            if (name == null) {
                continue;
            }
            if (name.length() > 50) {
                throw new IllegalArgumentException("标签名称不能超过 50 个字符：" + name);
            }
            Tag tag = tagRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> tagRepository.save(new Tag(name)));
            ids.add(tag.getId());
        }
        return ids;
    }

    private void attachLogs(CollectionItem item, List<BackupItemRecord.ExperienceLogRecord> logs) {
        if (logs == null || logs.isEmpty()) {
            return;
        }
        for (BackupItemRecord.ExperienceLogRecord log : logs) {
            item.addExperienceLog(new ExperienceLog(
                    item,
                    log.content(),
                    parseDateTimeOrNull(log.recordedAt(), "体验记录时间")
            ));
        }
        repository.save(item);
    }

    private static void validateExperienceLogs(List<BackupItemRecord.ExperienceLogRecord> logs) {
        if (logs == null) {
            return;
        }
        for (BackupItemRecord.ExperienceLogRecord log : logs) {
            if (log == null || log.content() == null || log.content().isBlank()) {
                throw new IllegalArgumentException("体验记录内容不能为空");
            }
            if (log.content().trim().getBytes(StandardCharsets.UTF_8).length > 255) {
                throw new IllegalArgumentException("体验记录内容不能超过 255 字节");
            }
            if (parseDateTimeOrNull(log.recordedAt(), "体验记录时间") == null) {
                throw new IllegalArgumentException("体验记录时间不能为空或格式不正确");
            }
        }
    }

    private static String bookField(
            BackupItemRecord item,
            java.util.function.Function<BackupItemRecord.BookDetail, Object> getter
    ) {
        BackupItemRecord.BookDetail detail = item.bookDetail();
        Object value = detail == null ? null : getter.apply(detail);
        return value == null ? "" : String.valueOf(value);
    }

    private static String screenField(
            BackupItemRecord item,
            java.util.function.Function<BackupItemRecord.ScreenDetail, Object> getter
    ) {
        BackupItemRecord.ScreenDetail detail = item.screenDetail();
        Object value = detail == null ? null : getter.apply(detail);
        return value == null ? "" : String.valueOf(value);
    }

    private static String gameField(
            BackupItemRecord item,
            java.util.function.Function<BackupItemRecord.GameDetail, Object> getter
    ) {
        BackupItemRecord.GameDetail detail = item.gameDetail();
        Object value = detail == null ? null : getter.apply(detail);
        return value == null ? "" : String.valueOf(value);
    }

    private String jsonOrEmpty(Object value) {
        if (value == null) {
            return "";
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JacksonException exception) {
            throw new IllegalStateException("无法序列化备份字段", exception);
        }
    }

    private List<String> parseStringList(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {
            });
        } catch (JacksonException exception) {
            throw new IllegalArgumentException("标签字段格式不正确");
        }
    }

    private List<BackupItemRecord.ExperienceLogRecord> parseLogList(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<BackupItemRecord.ExperienceLogRecord>>() {
            });
        } catch (JacksonException exception) {
            throw new IllegalArgumentException("体验记录字段格式不正确");
        }
    }

    private static String getOptional(CSVRecord record, String name) {
        try {
            return record.get(name);
        } catch (IllegalArgumentException exception) {
            return "";
        }
    }

    private static String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private static String require(String value, String message) {
        if (value == null) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    private static String optionalLength(String value, int maxLength, String field) {
        String trimmed = trimToNull(value);
        if (trimmed != null && trimmed.length() > maxLength) {
            throw new IllegalArgumentException(field + "不能超过 " + maxLength + " 个字符");
        }
        return trimmed;
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> type, String value, String message) {
        try {
            return Enum.valueOf(type, value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(message);
        }
    }

    private static Integer parseIntRange(Integer value, String field, int min, int max) {
        if (value == null) {
            return null;
        }
        if (value < min || value > max) {
            throw new IllegalArgumentException(field + "必须在 " + min + " 到 " + max + " 之间");
        }
        return value;
    }

    private static BigDecimal parseDecimalRange(
            BigDecimal value,
            String field,
            BigDecimal min,
            BigDecimal max,
            int maxScale
    ) {
        if (value == null) {
            return null;
        }
        if (value.scale() > maxScale) {
            throw new IllegalArgumentException(field + "最多保留 " + maxScale + " 位小数");
        }
        if (value.compareTo(min) < 0 || value.compareTo(max) > 0) {
            throw new IllegalArgumentException(field + "必须在 " + min + " 到 " + max + " 之间");
        }
        return value;
    }

    private static LocalDate parseDateOrNull(String raw, String field) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException(field + "格式不正确，应为 yyyy-MM-dd");
        }
    }

    private static LocalDateTime parseDateTimeOrNull(String raw, String field) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(raw.trim());
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException(field + "格式不正确");
        }
    }

    private static BigDecimal parseDecimal(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(raw.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("数字格式不正确：" + raw);
        }
    }

    private static Integer parseInt(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("整数格式不正确：" + raw);
        }
    }

    private static Boolean parseBoolean(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String value = raw.trim().toLowerCase(Locale.ROOT);
        if ("true".equals(value) || "false".equals(value)) {
            return Boolean.valueOf(value);
        }
        throw new IllegalArgumentException("布尔值格式不正确：" + raw);
    }

    private static String toDateString(LocalDate date) {
        return date == null ? null : date.toString();
    }

    private record ImportIdentity(String title, MediaType mediaType) {
    }
}
