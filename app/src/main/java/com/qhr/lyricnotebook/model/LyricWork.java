package com.qhr.lyricnotebook.model;

public class LyricWork {
    private final long id;
    private final long collectionId;
    private final String title;
    private final Long templateId;
    private final String content;
    private final String status;
    private final long createdAt;
    private final long updatedAt;

    public LyricWork(long id, long collectionId, String title, Long templateId,
                     String content, String status, long createdAt, long updatedAt) {
        this.id = id;
        this.collectionId = collectionId;
        this.title = title;
        this.templateId = templateId;
        this.content = content;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public long getId() {
        return id;
    }

    public long getCollectionId() {
        return collectionId;
    }

    public String getTitle() {
        return title;
    }

    public Long getTemplateId() {
        return templateId;
    }

    public String getContent() {
        return content;
    }

    public String getStatus() {
        return status;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }
}
