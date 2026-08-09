package com.betheone8.mediagamecollection.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "game_details")
public class GameDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "collection_item_id", nullable = false, unique = true)
    private CollectionItem collectionItem;

    @Column(length = 255)
    private String developer;

    @Column(length = 255)
    private String publisher;

    @Column(name = "release_date")
    private LocalDate releaseDate;

    @Column(name = "playtime_hours", precision = 7, scale = 1)
    private BigDecimal playtimeHours;

    @Column(columnDefinition = "tinyint(1)")
    private Boolean completed;

    @Column(name = "all_achievements", columnDefinition = "tinyint(1)")
    private Boolean allAchievements;

    @Column(name = "progress_percent")
    private Integer progressPercent;

    protected GameDetail() {
    }

    public GameDetail(CollectionItem collectionItem) {
        this.collectionItem = collectionItem;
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

    public String getDeveloper() {
        return developer;
    }

    public void setDeveloper(String developer) {
        this.developer = developer;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    public BigDecimal getPlaytimeHours() {
        return playtimeHours;
    }

    public void setPlaytimeHours(BigDecimal playtimeHours) {
        this.playtimeHours = playtimeHours;
    }

    public Boolean getCompleted() {
        return completed;
    }

    public void setCompleted(Boolean completed) {
        this.completed = completed;
    }

    public Boolean getAllAchievements() {
        return allAchievements;
    }

    public void setAllAchievements(Boolean allAchievements) {
        this.allAchievements = allAchievements;
    }

    public Integer getProgressPercent() {
        return progressPercent;
    }

    public void setProgressPercent(Integer progressPercent) {
        this.progressPercent = progressPercent;
    }
}
