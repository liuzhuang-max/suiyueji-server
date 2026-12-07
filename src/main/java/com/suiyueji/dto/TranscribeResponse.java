package com.suiyueji.dto;

public record TranscribeResponse(String text, double seconds, long wavBytes) {
}