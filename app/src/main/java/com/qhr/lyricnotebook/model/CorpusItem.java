package com.qhr.lyricnotebook.model;

import java.util.List;

public class CorpusItem {
    private final long id;
    private final String text;
    private final String note;
    private final List<Long> tagIds;
    private final List<Long> linkedWorkIds;
    private final long createdAt;
    private final long updatedAt;

    public CorpusItem(long id, String text, String note, List<Long> tagIds,
                      List<Long> linkedWorkIds, long createdAt, long updatedAt) {
        this.id = id;
        this.text = text;
        this.note = note;
        this.tagIds = tagIds;
        this.linkedWorkIds = linkedWorkIds;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public long getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public String getNote() {
        return note;
    }

    public List<Long> getTagIds() {
        return tagIds;
    }

    public List<Long> getLinkedWorkIds() {
        return linkedWorkIds;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }
}
