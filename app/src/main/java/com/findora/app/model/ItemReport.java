package com.findora.app.model;

import java.util.Objects;

/**
 * Represents a lost or found item report submitted on Findora.
 */
public class ItemReport {

    public static final String TYPE_LOST = "LOST";
    public static final String TYPE_FOUND = "FOUND";

    public static final String STATUS_OPEN = "OPEN";
    public static final String STATUS_CLAIMED = "CLAIMED";
    public static final String STATUS_RESOLVED = "RESOLVED";

    private String reportId;
    private String userId;
    private String reporterName;
    private String reporterContact;
    private String title;
    private String description;
    private String type;
    private String status;
    private String categoryId;
    private String categoryName;
    private String location;
    private double latitude;
    private double longitude;
    private String imageUrl;
    private long eventDateMillis;
    private long createdAt;
    private long updatedAt;
    private String rewardNote;
    private boolean contactVisible;

    public ItemReport() {
        this.reportId = "";
        this.userId = "";
        this.reporterName = "";
        this.reporterContact = "";
        this.title = "";
        this.description = "";
        this.type = TYPE_LOST;
        this.status = STATUS_OPEN;
        this.categoryId = "";
        this.categoryName = "";
        this.location = "";
        this.latitude = 0.0;
        this.longitude = 0.0;
        this.imageUrl = "";
        this.eventDateMillis = 0L;
        this.createdAt = 0L;
        this.updatedAt = 0L;
        this.rewardNote = "";
        this.contactVisible = false;
    }

    public ItemReport(
            String reportId,
            String userId,
            String reporterName,
            String reporterContact,
            String title,
            String description,
            String type,
            String status,
            String categoryId,
            String categoryName,
            String location,
            double latitude,
            double longitude,
            String imageUrl,
            long eventDateMillis,
            long createdAt,
            long updatedAt,
            String rewardNote
    ) {
        this.reportId = reportId;
        this.userId = userId;
        this.reporterName = reporterName;
        this.reporterContact = reporterContact;
        this.title = title;
        this.description = description;
        this.type = type;
        this.status = status;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
        this.imageUrl = imageUrl;
        this.eventDateMillis = eventDateMillis;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.rewardNote = rewardNote;
        this.contactVisible = false;
    }

    public boolean isContactVisible() {
        return contactVisible;
    }

    public void setContactVisible(boolean contactVisible) {
        this.contactVisible = contactVisible;
    }

    public String getReportId() {
        return reportId;
    }

    public void setReportId(String reportId) {
        this.reportId = reportId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getReporterName() {
        return reporterName;
    }

    public void setReporterName(String reporterName) {
        this.reporterName = reporterName;
    }

    public String getReporterContact() {
        return reporterContact;
    }

    public void setReporterContact(String reporterContact) {
        this.reporterContact = reporterContact;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public long getEventDateMillis() {
        return eventDateMillis;
    }

    public void setEventDateMillis(long eventDateMillis) {
        this.eventDateMillis = eventDateMillis;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getRewardNote() {
        return rewardNote;
    }

    public void setRewardNote(String rewardNote) {
        this.rewardNote = rewardNote;
    }

    public boolean isLost() {
        return TYPE_LOST.equalsIgnoreCase(type);
    }

    public boolean isResolved() {
        return STATUS_RESOLVED.equalsIgnoreCase(status);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ItemReport)) return false;
        ItemReport that = (ItemReport) o;
        return Objects.equals(reportId, that.reportId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(reportId);
    }

    @Override
    public String toString() {
        return "ItemReport{reportId='" + reportId + "', title='" + title + "', type='" + type + "', status='" + status + "'}";
    }
}
