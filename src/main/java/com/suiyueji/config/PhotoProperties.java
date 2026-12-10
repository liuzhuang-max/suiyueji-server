package com.suiyueji.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.photos")
public class PhotoProperties {

    private String dir = "data/photos";
    private int maxPerStory = 6;

    public String getDir() {
        return dir;
    }

    public void setDir(String dir) {
        this.dir = dir;
    }

    public int getMaxPerStory() {
        return maxPerStory;
    }

    public void setMaxPerStory(int maxPerStory) {
        this.maxPerStory = maxPerStory;
    }
}