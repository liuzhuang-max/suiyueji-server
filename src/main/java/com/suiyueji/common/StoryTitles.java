package com.suiyueji.common;

public final class StoryTitles {

    private static final int MAX_LENGTH = 30;
    private static final String FALLBACK = "我的故事";

    private StoryTitles() {
    }

    /** Makes a short title from the first sentence of the story. */
    public static String fromContent(String content) {
        if (content == null) {
            return FALLBACK;
        }
        String first = null;
        for (String part : content.strip().split("[。！？!?\\r\\n]+")) {
            if (!part.isBlank()) {
                first = part.strip();
                break;
            }
        }
        if (first == null) {
            return FALLBACK;
        }
        if (first.codePointCount(0, first.length()) > MAX_LENGTH) {
            int end = first.offsetByCodePoints(0, MAX_LENGTH);
            first = first.substring(0, end) + "…";
        }
        return first;
    }
}