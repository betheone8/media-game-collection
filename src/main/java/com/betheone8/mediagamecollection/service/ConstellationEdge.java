package com.betheone8.mediagamecollection.service;

public record ConstellationEdge(
        long sourceId,
        long targetId,
        int sourceX,
        int sourceY,
        int targetX,
        int targetY,
        int weight,
        String label,
        boolean sharedTag
) {
}
