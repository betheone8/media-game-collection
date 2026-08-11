package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionItem;

public record JourneyItem(
        CollectionItem item,
        Integer progressPercent,
        String progressLabel,
        String progressKind,
        boolean nearFinish
) {

    public boolean hasMeasuredProgress() {
        return progressPercent != null;
    }
}
