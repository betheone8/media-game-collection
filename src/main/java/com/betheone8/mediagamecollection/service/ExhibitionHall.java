package com.betheone8.mediagamecollection.service;

import java.util.List;

public record ExhibitionHall(
        List<ExhibitionRoom> rooms,
        long taggedItems,
        long tagConnections
) {
    public boolean hasRooms() {
        return !rooms.isEmpty();
    }
}
