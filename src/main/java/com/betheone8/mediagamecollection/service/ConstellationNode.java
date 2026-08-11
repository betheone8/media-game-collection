package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionItem;

import java.util.List;

public record ConstellationNode(
        CollectionItem item,
        int x,
        int y,
        int size,
        List<String> tagNames
) {
}
