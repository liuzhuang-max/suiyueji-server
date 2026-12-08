package com.suiyueji.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StoryTitlesTest {

    @Test
    void takesTheFirstSentence() {
        assertEquals("今天去公园散步了", StoryTitles.fromContent("今天去公园散步了。天气很好。"));
    }

    @Test
    void skipsLeadingPunctuationAndSpaces() {
        assertEquals("你好吗", StoryTitles.fromContent("  。。。你好吗？"));
        assertEquals("嗯，鬼哟", StoryTitles.fromContent("嗯，鬼哟！我靠。"));
    }

    @Test
    void stopsAtLineBreak() {
        assertEquals("第一行", StoryTitles.fromContent("第一行\n第二行"));
    }

    @Test
    void shortensLongText() {
        String longText = "我".repeat(40);
        assertEquals("我".repeat(30) + "…", StoryTitles.fromContent(longText));
    }

    @Test
    void fallsBackWhenThereIsNothingToUse() {
        assertEquals("我的故事", StoryTitles.fromContent(null));
        assertEquals("我的故事", StoryTitles.fromContent("   "));
        assertEquals("我的故事", StoryTitles.fromContent("。！？"));
    }
}