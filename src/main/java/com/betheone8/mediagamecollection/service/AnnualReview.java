package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.MediaType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record AnnualReview(
        int year,
        List<Integer> availableYears,
        long addedCount,
        long completedCount,
        long noteCount,
        BigDecimal averageRating,
        Map<MediaType, Long> mediaTypeCounts,
        List<MonthlyCount> monthlyCompletions,
        List<CollectionItem> highlights,
        List<ReviewMoment> moments
) {
    public boolean hasActivity() {
        return addedCount > 0 || completedCount > 0 || noteCount > 0;
    }

    public long maxMonthlyCount() {
        return monthlyCompletions.stream().mapToLong(MonthlyCount::count).max().orElse(0);
    }
}
