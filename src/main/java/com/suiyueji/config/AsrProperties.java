package com.suiyueji.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.asr")
public class AsrProperties {

    private String ffmpegPath = "ffmpeg";
    private int timeoutSeconds = 30;
    private String deepseekUrl = "https://api.deepseek.com/v1/tools/asr";
    private int deepseekTimeoutSeconds = 60;

    public String getFfmpegPath() {
        return ffmpegPath;
    }

    public void setFfmpegPath(String ffmpegPath) {
        this.ffmpegPath = ffmpegPath;
    }

    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public void setTimeoutSeconds(int timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }

    public String getDeepseekUrl() {
        return deepseekUrl;
    }

    public void setDeepseekUrl(String deepseekUrl) {
        this.deepseekUrl = deepseekUrl;
    }

    public int getDeepseekTimeoutSeconds() {
        return deepseekTimeoutSeconds;
    }

    public void setDeepseekTimeoutSeconds(int deepseekTimeoutSeconds) {
        this.deepseekTimeoutSeconds = deepseekTimeoutSeconds;
    }
}