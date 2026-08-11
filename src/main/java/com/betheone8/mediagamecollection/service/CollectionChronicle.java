package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.MediaType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record CollectionChronicle(
        long totalWorks,
        long completedWorks,
        long noteCount,
        long totalMoments,
        Map<MediaType, Long> mediaTypeCounts,
        List<ChronicleYear> years,
        List<ReviewMoment> moments,
        LocalDateTime firstMoment,
        LocalDateTime latestMoment
) {
    public boolean hasActivity() {
        return totalMoments > 0;
    }

    public long hiddenMomentCount() {
        return Math.max(0, totalMoments - moments.size());
    }

    public int spanYears() {
        if (firstMoment == null || latestMoment == null) {
            return 0;
        }
        return latestMoment.getYear() - firstMoment.getYear() + 1;
    }
}
