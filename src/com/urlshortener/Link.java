package com.urlshortener;

import java.time.LocalDateTime;

public class Link {
    private String shortCode;
    private String originalUrl;
    private String userId;
    private int clickLimit;
    private int clickCount;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;

    public Link(String shortCode, String originalUrl, String userId, int clickLimit, LocalDateTime expiresAt) {
        this.shortCode = shortCode;
        this.originalUrl = originalUrl;
        this.userId = userId;
        this.clickLimit = clickLimit;
        this.clickCount = 0;
        this.createdAt = LocalDateTime.now();
        this.expiresAt = expiresAt;
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean isLimitReached() {
        return clickCount >= clickLimit;
    }

    public boolean canUse() {
        return !isExpired() && !isLimitReached();
    }

    public void incrementClick() {
        clickCount++;
    }

    public String getShortCode() {
        return shortCode;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public String getUserId() {
        return userId;
    }

    public int getClickLimit() {
        return clickLimit;
    }

    public int getClickCount() {
        return clickCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
}

