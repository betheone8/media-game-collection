package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionItem;

import java.time.LocalDate;
import java.util.List;

public record DiscoveryShelf(
        LocalDate date,
        int seed,
        int nextSeed,
        long totalCount,
        CollectionItem featured,
        String featuredReason,
        List<CollectionItem> continueItems,
        List<CollectionItem> revisitItems,
        List<CollectionItem> unratedItems,
        List<CollectionItem> surpriseItems
) {
    public boolean hasItems() {
        return featured != null;
    }
}
