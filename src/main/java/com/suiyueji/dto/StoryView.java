package com.suiyueji.dto;

import java.time.Instant;
import java.util.List;

public record StoryView(Long id, String title, String content, String storyType, String visibility,
                        String placeName, Double latitude, Double longitude, String province, String city,
                        List<Long> photoIds, Instant createdAt, Instant updatedAt) {
}