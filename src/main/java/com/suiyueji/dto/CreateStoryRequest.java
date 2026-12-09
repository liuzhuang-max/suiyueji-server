package com.suiyueji.dto;

public record CreateStoryRequest(String title, String content, String storyType, String visibility,
                                 String placeName, Double latitude, Double longitude,
                                 String province, String city) {

    /** Convenience for a story without a location. */
    public static CreateStoryRequest of(String title, String content, String storyType, String visibility) {
        return new CreateStoryRequest(title, content, storyType, visibility, null, null, null, null, null);
    }
}