package com.betheone8.mediagamecollection.service;

import java.util.List;

public record JourneyDashboard(
        int totalCount,
        long underwayCount,
        long heldCount,
        int measuredCount,
        int nearFinishCount,
        int averageProgress,
        JourneyItem focus,
        List<JourneyItem> activeItems,
        List<JourneyItem> recentCompleted
) {

    public JourneyDashboard {
        activeItems = List.copyOf(activeItems);
        recentCompleted = List.copyOf(recentCompleted);
    }

    public boolean hasCollection() {
        return totalCount > 0;
    }

    public boolean hasActive() {
        return !activeItems.isEmpty();
    }

    public boolean hasRecentCompleted() {
        return !recentCompleted.isEmpty();
    }
}
