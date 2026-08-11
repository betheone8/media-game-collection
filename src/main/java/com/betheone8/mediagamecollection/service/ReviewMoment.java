package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionItem;

import java.time.LocalDateTime;

public record ReviewMoment(
        LocalDateTime occurredAt,
        ReviewMomentType type,
        CollectionItem item,
        String summary
) {
}
