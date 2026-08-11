package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionItem;

public record ChronicleYear(
        int year,
        long addedCount,
        long completedCount,
        long noteCount,
        long momentCount,
        int intensity,
        CollectionItem representative
) {
    public boolean hasRepresentative() {
        return representative != null;
    }
}
