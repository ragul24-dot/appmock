package com.findora.app.model;

import java.util.Objects;

/**
 * Represents an in-app notification delivered to a Findora user.
 */
public class Notification {

    public static final String TYPE_MATCH = "MATCH";
    public static final String TYPE_CLAIM = "CLAIM";
    public static final String TYPE_STATUS_UPDATE = "STATUS_UPDATE";
    public static final String TYPE_SYSTEM = "SYSTEM";

    private String notificationId;
    private String userId;
    private String relatedReportId;
    private String title;
    private String message;
    private String type;
    private boolean read;
    private long createdAt;

    public Notification() {
        this.notificationId = "";
        this.userId = "";
        this.relatedReportId = "";
        this.title = "";
        this.message = "";
        this.type = TYPE_SYSTEM;
        this.read = false;
        this.createdAt = 0L;
    }

    public Notification(
            String notificationId,
            String userId,
            String relatedReportId,
            String title,
            String message,
            String type,
            boolean read,
            long createdAt
    ) {
        this.notificationId = notificationId;
        this.userId = userId;
        this.relatedReportId = relatedReportId;
        this.title = title;
        this.message = message;
        this.type = type;
        this.read = read;
        this.createdAt = createdAt;
    }

    public String getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(String notificationId) {
        this.notificationId = notificationId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getRelatedReportId() {
        return relatedReportId;
    }

    public void setRelatedReportId(String relatedReportId) {
        this.relatedReportId = relatedReportId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Notification)) return false;
        Notification that = (Notification) o;
        return Objects.equals(notificationId, that.notificationId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(notificationId);
    }

    @Override
    public String toString() {
        return "Notification{notificationId='" + notificationId + "', title='" + title + "', type='" + type + "', read=" + read + "}";
    }
}
