package com.betheone8.mediagamecollection.service;

import java.util.List;

public record CollectionConstellation(
        long totalCount,
        List<ConstellationNode> nodes,
        List<ConstellationEdge> edges,
        List<TagFrequency> topTags
) {
    public boolean hasItems() {
        return !nodes.isEmpty();
    }
}
