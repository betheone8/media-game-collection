package com.betheone8.mediagamecollection.metadata;

import java.time.LocalDate;

public record ScreenMetadataSuggestion(
        String title,
        LocalDate releaseDate,
        Integer durationMinutes,
        String genres,
        String language,
        String coverUrl,
        String sourceUrl
) {
}
