package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionItem;

import java.util.List;

public record ItemComparison(
        List<CollectionItem> options,
        ComparisonProfile left,
        ComparisonProfile right,
        List<ComparisonFact> commonFacts,
        List<String> sharedTags,
        List<String> leftOnlyTags,
        List<String> rightOnlyTags,
        boolean sameSelection
) {

    public boolean hasItems() {
        return !options.isEmpty();
    }

    public boolean ready() {
        return left != null && right != null && !sameSelection;
    }

    public int sharedSignalCount() {
        if (!ready()) {
            return 0;
        }
        return (int) commonFacts.stream().filter(ComparisonFact::shared).count() + sharedTags.size();
    }

    public int differenceCount() {
        if (!ready()) {
            return 0;
        }
        return (int) commonFacts.stream().filter(fact -> !fact.shared()).count()
                + leftOnlyTags.size() + rightOnlyTags.size();
    }
}
