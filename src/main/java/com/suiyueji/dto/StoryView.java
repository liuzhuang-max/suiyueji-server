package com.suiyueji.dto;

import java.time.Instant;

public record StoryView(Long id, String title, String content, String storyType, String visibility,
                        String placeName, Double latitude, Double longitude, String province, String city,
                        Instant createdAt, Instant updatedAt) {
}