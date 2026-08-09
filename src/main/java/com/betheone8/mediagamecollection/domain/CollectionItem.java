package com.betheone8.mediagamecollection.domain;

import jakarta.persistence.Column;
import jakarta.persistence.CheckConstraint;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Set;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(
        name = "collection_items",
        check = @CheckConstraint(constraint = "rating is null or (rating >= 0.0 and rating <= 10.0)")
)
public class CollectionItem {

    private static final BigDecimal MIN_RATING = new BigDecimal("0.0");
    private static final BigDecimal MAX_RATING = new BigDecimal("10.0");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(name = "original_title", length = 255)
    private String originalTitle;

    @Enumerated(EnumType.STRING)
    @Column(name = "media_type", nullable = false, length = 20)
    private MediaType mediaType;

    @Enumerated(EnumType.STRING)
    @Column(name = "collection_status", nullable = false, length = 20)
    private CollectionStatus collectionStatus;

    @Column(name = "cover_url", length = 1000)
    private String coverUrl;

    @Lob
    private String description;

    @Column(precision = 3, scale = 1)
    private BigDecimal rating;

    @Column(length = 255)
    private String platform;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "finish_date")
    private LocalDate finishDate;

    @Lob
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToOne(mappedBy = "collectionItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private BookDetail bookDetail;

    @OneToOne(mappedBy = "collectionItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private ScreenDetail screenDetail;

    @OneToOne(mappedBy = "collectionItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private GameDetail gameDetail;

    @ManyToMany
    @JoinTable(
            name = "collection_item_tags",
            joinColumns = @JoinColumn(name = "collection_item_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags = new LinkedHashSet<>();

    @OneToMany(mappedBy = "collectionItem", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("recordedAt DESC")
    private List<ExperienceLog> experienceLogs = new ArrayList<>();

    protected CollectionItem() {
    }

    public CollectionItem(String title, MediaType mediaType, CollectionStatus collectionStatus) {
        setTitle(title);
        setMediaType(mediaType);
        setCollectionStatus(collectionStatus);
    }

    @PrePersist
    void onCreate() {
        prepareForWrite();
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        prepareForWrite();
        updatedAt = LocalDateTime.now();
    }

    private void prepareForWrite() {
        title = requireTitle(title);
        mediaType = Objects.requireNonNull(mediaType, "mediaType must not be null");
        collectionStatus = Objects.requireNonNull(collectionStatus, "collectionStatus must not be null");
        rating = normalizeRating(rating);
    }

    private static String requireTitle(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        return value;
    }

    private static BigDecimal normalizeRating(BigDecimal value) {
        if (value == null) {
            return null;
        }

        BigDecimal normalized;
        try {
            normalized = value.setScale(1, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("rating must have at most one decimal place", exception);
        }

        if (normalized.compareTo(MIN_RATING) < 0 || normalized.compareTo(MAX_RATING) > 0) {
            throw new IllegalArgumentException("rating must be between 0.0 and 10.0");
        }
        return normalized;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = requireTitle(title);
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
        this.mediaType = Objects.requireNonNull(mediaType, "mediaType must not be null");
    }

    public CollectionStatus getCollectionStatus() {
        return collectionStatus;
    }

    public void setCollectionStatus(CollectionStatus collectionStatus) {
        this.collectionStatus = Objects.requireNonNull(collectionStatus, "collectionStatus must not be null");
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
        this.rating = normalizeRating(rating);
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public BookDetail getBookDetail() {
        return bookDetail;
    }

    public void setBookDetail(BookDetail bookDetail) {
        if (bookDetail != null) {
            bookDetail.setCollectionItem(this);
        }
        this.bookDetail = bookDetail;
    }

    public ScreenDetail getScreenDetail() {
        return screenDetail;
    }

    public void setScreenDetail(ScreenDetail screenDetail) {
        if (screenDetail != null) {
            screenDetail.setCollectionItem(this);
        }
        this.screenDetail = screenDetail;
    }

    public GameDetail getGameDetail() {
        return gameDetail;
    }

    public void setGameDetail(GameDetail gameDetail) {
        if (gameDetail != null) {
            gameDetail.setCollectionItem(this);
        }
        this.gameDetail = gameDetail;
    }

    public Set<Tag> getTags() {
        return tags;
    }

    public void addTag(Tag tag) {
        tags.add(tag);
    }

    public void removeTag(Tag tag) {
        tags.remove(tag);
    }

    public void replaceTags(Set<Tag> newTags) {
        tags.clear();
        if (newTags != null) {
            tags.addAll(newTags);
        }
    }

    public List<ExperienceLog> getExperienceLogs() {
        return experienceLogs;
    }

    public void addExperienceLog(ExperienceLog log) {
        log.setCollectionItem(this);
        experienceLogs.add(log);
    }

    public void removeExperienceLog(Long logId) {
        experienceLogs.removeIf(log -> log.getId() != null && log.getId().equals(logId));
    }
}
