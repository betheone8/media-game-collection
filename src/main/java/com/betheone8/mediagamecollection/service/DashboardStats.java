package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.ExperienceLog;
import com.betheone8.mediagamecollection.domain.MediaType;

import java.util.List;
import java.util.Map;

public record DashboardStats(
        long totalCount,
        Map<MediaType, Long> mediaTypeCounts,
        Map<CollectionStatus, Long> statusCounts,
        List<RatingBucket> ratingBuckets,
        List<PlatformCount> platformCounts,
        List<YearlyCount> yearlyCompletions,
        List<CollectionItem> recentAdded,
        List<CollectionItem> recentCompleted,
        List<ExperienceLog> recentLogs
) {
}
