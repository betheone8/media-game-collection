package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionItem;

import java.util.List;

public record ComparisonProfile(
        CollectionItem item,
        List<ProfileFact> facts
) {
}
