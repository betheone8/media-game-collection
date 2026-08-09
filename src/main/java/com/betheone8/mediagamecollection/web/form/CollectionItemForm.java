package com.betheone8.mediagamecollection.web.form;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.MediaType;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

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

    @AssertTrue(message = "完成日期不能早于开始日期")
    public boolean isDateRangeValid() {
        return finishDate == null || startDate == null || !finishDate.isBefore(startDate);
    }
}
