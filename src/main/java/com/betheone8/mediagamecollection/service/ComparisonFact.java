package com.betheone8.mediagamecollection.service;

public record ComparisonFact(
        String label,
        String leftValue,
        String rightValue,
        boolean shared
) {
}
