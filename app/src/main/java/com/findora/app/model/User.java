package com.findora.app.model;

import java.util.Objects;

/**
 * Represents a registered Findora user profile.
 */
public class User {

    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";

    private String userId;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String profileImageUrl;
    private String locationArea;
    private String role;
    private long createdAt;
    private boolean verified;

    public User() {
        this.userId = "";
        this.fullName = "";
        this.email = "";
        this.phoneNumber = "";
        this.profileImageUrl = "";
        this.locationArea = "";
        this.role = ROLE_USER;
        this.createdAt = 0L;
        this.verified = false;
    }

    public User(String userId, String fullName, String email, String phoneNumber) {
        this(userId, fullName, email, phoneNumber, "", "", ROLE_USER, System.currentTimeMillis(), false);
    }

    public User(
            String userId,
            String fullName,
            String email,
            String phoneNumber,
            String profileImageUrl,
            String locationArea,
            String role,
            long createdAt,
            boolean verified
    ) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.profileImageUrl = profileImageUrl;
        this.locationArea = locationArea;
        this.role = role;
        this.createdAt = createdAt;
        this.verified = verified;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }

    public String getLocationArea() {
        return locationArea;
    }

    public void setLocationArea(String locationArea) {
        this.locationArea = locationArea;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        User user = (User) o;
        return Objects.equals(userId, user.userId) && Objects.equals(email, user.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, email);
    }

    @Override
    public String toString() {
        return "User{userId='" + userId + "', fullName='" + fullName + "', email='" + email + "', role='" + role + "'}";
    }
}
