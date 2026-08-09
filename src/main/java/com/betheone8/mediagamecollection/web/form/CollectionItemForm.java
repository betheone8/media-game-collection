package com.betheone8.mediagamecollection.web.form;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.domain.Tag;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class CollectionItemForm {

    @NotBlank(message = "标题不能为空")
    @Size(max = 255, message = "标题不能超过 255 个字符")
    private String title;

    @Size(max = 255, message = "原始标题不能超过 255 个字符")
    private String originalTitle;

    @NotNull(message = "请选择媒体类型")
    private MediaType mediaType;

    @NotNull(message = "请选择收藏状态")
    private CollectionStatus collectionStatus;

    @Size(max = 1000, message = "封面 URL 不能超过 1000 个字符")
    @URL(message = "封面 URL 格式不正确")
    private String coverUrl;

    @Size(max = 10000, message = "作品简介不能超过 10000 个字符")
    private String description;

    @DecimalMin(value = "0.0", message = "评分不能低于 0.0")
    @DecimalMax(value = "10.0", message = "评分不能高于 10.0")
    @Digits(integer = 2, fraction = 1, message = "评分最多保留一位小数")
    private BigDecimal rating;

    @Size(max = 255, message = "平台信息不能超过 255 个字符")
    private String platform;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate finishDate;

    @Size(max = 10000, message = "个人感想不能超过 10000 个字符")
    private String notes;

    @Size(max = 255, message = "作者不能超过 255 个字符")
    private String bookAuthor;

    @Size(max = 255, message = "出版社不能超过 255 个字符")
    private String bookPublisher;

    @Size(max = 32, message = "ISBN 不能超过 32 个字符")
    private String bookIsbn;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate bookPublicationDate;

    @Min(value = 1, message = "总页数至少为 1")
    @Max(value = 1000000, message = "总页数不能超过 1000000")
    private Integer bookTotalPages;

    @Size(max = 255, message = "导演不能超过 255 个字符")
    private String screenDirector;

    @Size(max = 1000, message = "主要创作者不能超过 1000 个字符")
    private String screenCast;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate screenReleaseDate;

    @Min(value = 1, message = "片长至少为 1 分钟")
    @Max(value = 100000, message = "片长不能超过 100000 分钟")
    private Integer screenDurationMinutes;

    @Min(value = 1, message = "总集数至少为 1")
    @Max(value = 10000, message = "总集数不能超过 10000")
    private Integer screenTotalEpisodes;

    @Size(max = 255, message = "开发商不能超过 255 个字符")
    private String gameDeveloper;

    @Size(max = 255, message = "发行商不能超过 255 个字符")
    private String gamePublisher;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate gameReleaseDate;

    @DecimalMin(value = "0.0", message = "游玩时长不能为负数")
    @DecimalMax(value = "100000.0", message = "游玩时长不能超过 100000 小时")
    @Digits(integer = 6, fraction = 1, message = "游玩时长最多保留一位小数")
    private BigDecimal gamePlaytimeHours;

    private Boolean gameCompleted;

    private Boolean gameAllAchievements;

    private Set<Long> selectedTagIds = new LinkedHashSet<>();

    @Min(value = 0, message = "当前阅读页数不能为负数")
    @Max(value = 1000000, message = "当前阅读页数不能超过 1000000")
    private Integer bookCurrentPages;

    @Min(value = 0, message = "当前观看集数不能为负数")
    @Max(value = 10000, message = "当前观看集数不能超过 10000")
    private Integer screenCurrentEpisode;

    @Min(value = 0, message = "游戏进度不能小于 0%")
    @Max(value = 100, message = "游戏进度不能超过 100%")
    private Integer gameProgressPercent;

    public static CollectionItemForm from(CollectionItem item) {
        CollectionItemForm form = new CollectionItemForm();
        form.setTitle(item.getTitle());
        form.setOriginalTitle(item.getOriginalTitle());
        form.setMediaType(item.getMediaType());
        form.setCollectionStatus(item.getCollectionStatus());
        form.setCoverUrl(item.getCoverUrl());
        form.setDescription(item.getDescription());
        form.setRating(item.getRating());
        form.setPlatform(item.getPlatform());
        form.setStartDate(item.getStartDate());
        form.setFinishDate(item.getFinishDate());
        form.setNotes(item.getNotes());
        if (item.getBookDetail() != null) {
            form.setBookAuthor(item.getBookDetail().getAuthor());
            form.setBookPublisher(item.getBookDetail().getPublisher());
            form.setBookIsbn(item.getBookDetail().getIsbn());
            form.setBookPublicationDate(item.getBookDetail().getPublicationDate());
            form.setBookTotalPages(item.getBookDetail().getTotalPages());
        }
        if (item.getScreenDetail() != null) {
            form.setScreenDirector(item.getScreenDetail().getDirector());
            form.setScreenCast(item.getScreenDetail().getCast());
            form.setScreenReleaseDate(item.getScreenDetail().getReleaseDate());
            form.setScreenDurationMinutes(item.getScreenDetail().getDurationMinutes());
            form.setScreenTotalEpisodes(item.getScreenDetail().getTotalEpisodes());
        }
        if (item.getGameDetail() != null) {
            form.setGameDeveloper(item.getGameDetail().getDeveloper());
            form.setGamePublisher(item.getGameDetail().getPublisher());
            form.setGameReleaseDate(item.getGameDetail().getReleaseDate());
            form.setGamePlaytimeHours(item.getGameDetail().getPlaytimeHours());
            form.setGameCompleted(item.getGameDetail().getCompleted());
            form.setGameAllAchievements(item.getGameDetail().getAllAchievements());
            form.setGameProgressPercent(item.getGameDetail().getProgressPercent());
        }
        form.setSelectedTagIds(item.getTags().stream()
                .map(Tag::getId)
                .collect(Collectors.toCollection(LinkedHashSet::new)));
        if (item.getBookDetail() != null) {
            form.setBookCurrentPages(item.getBookDetail().getCurrentPages());
        }
        if (item.getScreenDetail() != null) {
            form.setScreenCurrentEpisode(item.getScreenDetail().getCurrentEpisode());
        }
        return form;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getOriginalTitle() {
        return originalTitle;
    }

    public void setOriginalTitle(String originalTitle) {
        this.originalTitle = originalTitle;
    }

    public MediaType getMediaType() {
        return mediaType;
    }

    public void setMediaType(MediaType mediaType) {
        this.mediaType = mediaType;
    }

    public CollectionStatus getCollectionStatus() {
        return collectionStatus;
    }

    public void setCollectionStatus(CollectionStatus collectionStatus) {
        this.collectionStatus = collectionStatus;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getFinishDate() {
        return finishDate;
    }

    public void setFinishDate(LocalDate finishDate) {
        this.finishDate = finishDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getBookAuthor() {
        return bookAuthor;
    }

    public void setBookAuthor(String bookAuthor) {
        this.bookAuthor = bookAuthor;
    }

    public String getBookPublisher() {
        return bookPublisher;
    }

    public void setBookPublisher(String bookPublisher) {
        this.bookPublisher = bookPublisher;
    }

    public String getBookIsbn() {
        return bookIsbn;
    }

    public void setBookIsbn(String bookIsbn) {
        this.bookIsbn = bookIsbn;
    }

    public LocalDate getBookPublicationDate() {
        return bookPublicationDate;
    }

    public void setBookPublicationDate(LocalDate bookPublicationDate) {
        this.bookPublicationDate = bookPublicationDate;
    }

    public Integer getBookTotalPages() {
        return bookTotalPages;
    }

    public void setBookTotalPages(Integer bookTotalPages) {
        this.bookTotalPages = bookTotalPages;
    }

    public String getScreenDirector() {
        return screenDirector;
    }

    public void setScreenDirector(String screenDirector) {
        this.screenDirector = screenDirector;
    }

    public String getScreenCast() {
        return screenCast;
    }

    public void setScreenCast(String screenCast) {
        this.screenCast = screenCast;
    }

    public LocalDate getScreenReleaseDate() {
        return screenReleaseDate;
    }

    public void setScreenReleaseDate(LocalDate screenReleaseDate) {
        this.screenReleaseDate = screenReleaseDate;
    }

    public Integer getScreenDurationMinutes() {
        return screenDurationMinutes;
    }

    public void setScreenDurationMinutes(Integer screenDurationMinutes) {
        this.screenDurationMinutes = screenDurationMinutes;
    }

    public Integer getScreenTotalEpisodes() {
        return screenTotalEpisodes;
    }

    public void setScreenTotalEpisodes(Integer screenTotalEpisodes) {
        this.screenTotalEpisodes = screenTotalEpisodes;
    }

    public String getGameDeveloper() {
        return gameDeveloper;
    }

    public void setGameDeveloper(String gameDeveloper) {
        this.gameDeveloper = gameDeveloper;
    }

    public String getGamePublisher() {
        return gamePublisher;
    }

    public void setGamePublisher(String gamePublisher) {
        this.gamePublisher = gamePublisher;
    }

    public LocalDate getGameReleaseDate() {
        return gameReleaseDate;
    }

    public void setGameReleaseDate(LocalDate gameReleaseDate) {
        this.gameReleaseDate = gameReleaseDate;
    }

    public BigDecimal getGamePlaytimeHours() {
        return gamePlaytimeHours;
    }

    public void setGamePlaytimeHours(BigDecimal gamePlaytimeHours) {
        this.gamePlaytimeHours = gamePlaytimeHours;
    }

    public Boolean getGameCompleted() {
        return gameCompleted;
    }

    public void setGameCompleted(Boolean gameCompleted) {
        this.gameCompleted = gameCompleted;
    }

    public Boolean getGameAllAchievements() {
        return gameAllAchievements;
    }

    public void setGameAllAchievements(Boolean gameAllAchievements) {
        this.gameAllAchievements = gameAllAchievements;
    }

    public Set<Long> getSelectedTagIds() {
        return selectedTagIds;
    }

    public void setSelectedTagIds(Set<Long> selectedTagIds) {
        this.selectedTagIds = selectedTagIds == null ? new LinkedHashSet<>() : selectedTagIds;
    }

    public Integer getBookCurrentPages() {
        return bookCurrentPages;
    }

    public void setBookCurrentPages(Integer bookCurrentPages) {
        this.bookCurrentPages = bookCurrentPages;
    }

    public Integer getScreenCurrentEpisode() {
        return screenCurrentEpisode;
    }

    public void setScreenCurrentEpisode(Integer screenCurrentEpisode) {
        this.screenCurrentEpisode = screenCurrentEpisode;
    }

    public Integer getGameProgressPercent() {
        return gameProgressPercent;
    }

    public void setGameProgressPercent(Integer gameProgressPercent) {
        this.gameProgressPercent = gameProgressPercent;
    }

    @AssertTrue(message = "当前阅读页数不能超过总页数")
    public boolean isBookProgressValid() {
        return bookCurrentPages == null || bookTotalPages == null || bookCurrentPages <= bookTotalPages;
    }

    @AssertTrue(message = "当前观看集数不能超过总集数")
    public boolean isScreenProgressValid() {
        return screenCurrentEpisode == null || screenTotalEpisodes == null
                || screenCurrentEpisode <= screenTotalEpisodes;
    }

    @AssertTrue(message = "完成日期不能早于开始日期")
    public boolean isDateRangeValid() {
        return finishDate == null || startDate == null || !finishDate.isBefore(startDate);
    }
}
