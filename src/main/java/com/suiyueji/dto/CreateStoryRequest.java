package com.suiyueji.dto;

public record CreateStoryRequest(String title, String content, String storyType, String visibility) {
}