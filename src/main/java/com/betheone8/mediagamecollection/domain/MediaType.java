package com.betheone8.mediagamecollection.domain;

public enum MediaType {
    BOOK("书籍"),
    MOVIE("电影"),
    SERIES("剧集"),
    GAME("游戏");

    private final String displayName;

    MediaType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
