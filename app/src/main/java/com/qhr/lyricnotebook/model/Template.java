package com.qhr.lyricnotebook.model;

public class Template {
    private final long id;
    private final String name;
    private final String structure;
    private final long createdAt;
    private final long updatedAt;

    public Template(long id, String name, String structure, long createdAt, long updatedAt) {
        this.id = id;
        this.name = name;
        this.structure = structure;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getStructure() {
        return structure;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }
}
