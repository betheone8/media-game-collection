package com.betheone8.mediagamecollection.service;

public enum ReviewMomentType {
    ADDED("入藏", "＋"),
    COMPLETED("完成", "✓"),
    NOTE("记录", "✦");

    private final String displayName;
    private final String symbol;

    ReviewMomentType(String displayName, String symbol) {
        this.displayName = displayName;
        this.symbol = symbol;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getSymbol() {
        return symbol;
    }
}
