package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.Tag;

import java.math.BigDecimal;
import java.util.List;

public record ExhibitionRoom(
        Tag tag,
        int itemCount,
        int mediaKinds,
        BigDecimal averageRating,
        int accent,
        List<CollectionItem> previewItems
) {
    public boolean hasItems() {
        return itemCount > 0;
    }
}
