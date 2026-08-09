package com.betheone8.mediagamecollection.service;

import java.math.BigDecimal;
import java.util.List;

public record BackupItemRecord(
        String title,
        String originalTitle,
        String mediaType,
        String collectionStatus,
        String coverUrl,
        String description,
        BigDecimal rating,
        String platform,
        String startDate,
        String finishDate,
        String notes,
        BookDetail bookDetail,
        ScreenDetail screenDetail,
        GameDetail gameDetail,
        List<String> tags,
        List<ExperienceLogRecord> experienceLogs
) {

    public record BookDetail(
            String author,
            String publisher,
            String isbn,
            String publicationDate,
            Integer totalPages,
            Integer currentPages
    ) {
    }

    public record ScreenDetail(
            String director,
            String cast,
            String releaseDate,
            Integer durationMinutes,
            Integer totalEpisodes,
            Integer currentEpisode
    ) {
    }

    public record GameDetail(
            String developer,
            String publisher,
            String releaseDate,
            BigDecimal playtimeHours,
            Boolean completed,
            Boolean allAchievements,
            Integer progressPercent
    ) {
    }

    public record ExperienceLogRecord(String content, String recordedAt) {
    }
}
