package com.qhr.lyricnotebook.model;

public class ManuscriptCollection {
    private final long id;
    private final String name;
    private final String description;
    private final long createdAt;
    private final long updatedAt;

    public ManuscriptCollection(long id, String name, String description, long createdAt, long updatedAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }
}
