package com.betheone8.mediagamecollection.service;

public record ImportRowResult(
        int row,
        String title,
        ImportOutcome outcome,
        String message
) {
}
