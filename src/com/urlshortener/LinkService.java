package com.urlshortener;

import java.time.LocalDateTime;
import java.util.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class LinkService {
    private Map<String, Link> links;
    private static final String BASE_URL = "clck.ru/";
    private static final int EXPIRATION_HOURS = 24;

    public LinkService() {
        this.links = new HashMap<>();
    }

    public String createShortLink(String originalUrl, String userId, int clickLimit) {
        String shortCode = generateShortCode(originalUrl, userId);
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(EXPIRATION_HOURS);
        
        Link link = new Link(shortCode, originalUrl, userId, clickLimit, expiresAt);
        links.put(shortCode, link);
        
        return BASE_URL + shortCode;
    }

    private String generateShortCode(String originalUrl, String userId) {
        try {
            String input = originalUrl + userId + System.currentTimeMillis();
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            
            StringBuilder hexString = new StringBuilder();
            for (int i = 0; i < 6; i++) {
                String hex = Integer.toHexString(0xff & hash[i]);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            
            return hexString.toString();
        } catch (Exception e) {
            return UUID.randomUUID().toString().substring(0, 8);
        }
    }

    public String processClick(String shortUrl) {
        String shortCode = extractShortCode(shortUrl);
        
        if (shortCode == null) {
            return "Ошибка: Неверный формат короткой ссылки";
        }

        Link link = links.get(shortCode);
        
        if (link == null) {
            return "Ошибка: Ссылка не найдена";
        }

        cleanupExpiredLinks();

        if (link.isExpired()) {
            links.remove(shortCode);
            return "Ошибка: Время жизни ссылки истекло";
        }

        if (link.isLimitReached()) {
            return "Ошибка: Лимит переходов исчерпан";
        }

        link.incrementClick();
        return link.getOriginalUrl();
    }

    private String extractShortCode(String shortUrl) {
        if (shortUrl.startsWith(BASE_URL)) {
            return shortUrl.substring(BASE_URL.length());
        } else if (!shortUrl.contains("/")) {
            return shortUrl;
        }
        return null;
    }

    public List<Link> getUserLinks(String userId) {
        cleanupExpiredLinks();
        List<Link> userLinks = new ArrayList<>();
        
        for (Link link : links.values()) {
            if (link.getUserId().equals(userId)) {
                userLinks.add(link);
            }
        }
        
        return userLinks;
    }

    public boolean deleteLink(String shortUrl, String userId) {
        String shortCode = extractShortCode(shortUrl);
        
        if (shortCode == null) {
            return false;
        }

        Link link = links.get(shortCode);
        
        if (link != null && link.getUserId().equals(userId)) {
            links.remove(shortCode);
            return true;
        }
        
        return false;
    }

    private void cleanupExpiredLinks() {
        links.entrySet().removeIf(entry -> entry.getValue().isExpired());
    }

    public int getTotalLinks() {
        cleanupExpiredLinks();
        return links.size();
    }
}

