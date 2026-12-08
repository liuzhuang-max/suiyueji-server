package com.suiyueji.dto;

import java.time.Instant;

public record StoryView(Long id, String title, String content, String storyType, String visibility,
                        Instant createdAt, Instant updatedAt) {
}