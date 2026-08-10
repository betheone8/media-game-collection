package com.betheone8.mediagamecollection.metadata;

public record BookMetadataSuggestion(
        String title,
        String authors,
        Integer firstPublishYear,
        String isbn,
        String coverUrl,
        String sourceUrl
) {
}
