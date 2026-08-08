package com.betheone8.mediagamecollection.domain;

public enum CollectionStatus {
    WISHLIST("想要体验"),
    OWNED("已收藏"),
    IN_PROGRESS("进行中"),
    COMPLETED("已完成"),
    ON_HOLD("已搁置"),
    DROPPED("已放弃");

    private final String displayName;

    CollectionStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
