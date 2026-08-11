package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.Tag;

import java.math.BigDecimal;
import java.util.List;

public record TagExhibition(
        Tag tag,
        List<CollectionItem> items,
        List<CollectionItem> spotlightItems,
        List<ExhibitionMediaCount> mediaCounts,
        long completedCount,
        BigDecimal averageRating,
        int accent
) {
    public boolean hasItems() {
        return !items.isEmpty();
    }
}
