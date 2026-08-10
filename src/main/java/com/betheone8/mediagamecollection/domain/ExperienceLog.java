package com.betheone8.mediagamecollection.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Entity
@Table(name = "experience_logs")
public class ExperienceLog {

    public static final int MAX_CONTENT_BYTES = 255;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "collection_item_id", nullable = false)
    private CollectionItem collectionItem;

    @Lob
    @Column(nullable = false)
    private String content;

    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;

    protected ExperienceLog() {
    }

    public ExperienceLog(CollectionItem collectionItem, String content) {
        this(collectionItem, content, LocalDateTime.now());
    }

    public ExperienceLog(CollectionItem collectionItem, String content, LocalDateTime recordedAt) {
        this.collectionItem = collectionItem;
        setContent(content);
        this.recordedAt = recordedAt != null ? recordedAt : LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public CollectionItem getCollectionItem() {
        return collectionItem;
    }

    public void setCollectionItem(CollectionItem collectionItem) {
        this.collectionItem = collectionItem;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("请填写记录内容");
        }
        String normalized = content.trim();
        if (normalized.getBytes(StandardCharsets.UTF_8).length > MAX_CONTENT_BYTES) {
            throw new IllegalArgumentException("体验记录内容不能超过 255 字节（中文通常占 3 字节）");
        }
        this.content = normalized;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }
}
