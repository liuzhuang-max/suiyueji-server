package com.suiyueji.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "amap")
public class AmapProperties {

    private String jsKey;
    private String jsSecurityCode;

    public String getJsKey() {
        return jsKey;
    }

    public void setJsKey(String jsKey) {
        this.jsKey = jsKey;
    }

    public String getJsSecurityCode() {
        return jsSecurityCode;
    }

    public void setJsSecurityCode(String jsSecurityCode) {
        this.jsSecurityCode = jsSecurityCode;
    }
}