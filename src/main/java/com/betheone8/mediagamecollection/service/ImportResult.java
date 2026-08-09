package com.betheone8.mediagamecollection.service;

import java.util.List;

public record ImportResult(List<ImportRowResult> rows) {

    public int total() {
        return rows.size();
    }

    public int importedCount() {
        return count(ImportOutcome.IMPORTED);
    }

    public int skippedDuplicatesCount() {
        return count(ImportOutcome.SKIPPED_DUPLICATE);
    }

    public int failedCount() {
        return count(ImportOutcome.FAILED);
    }

    private int count(ImportOutcome outcome) {
        return (int) rows.stream().filter(row -> row.outcome() == outcome).count();
    }
}
