package com.suiyueji.controller;

import com.suiyueji.common.BusinessException;
import com.suiyueji.common.Result;
import com.suiyueji.config.AmapProperties;
import com.suiyueji.dto.MapConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/map")
public class MapController {

    private static final Logger log = LoggerFactory.getLogger(MapController.class);

    private final AmapProperties amapProperties;

    public MapController(AmapProperties amapProperties) {
        this.amapProperties = amapProperties;
    }

    /** Gives a logged-in page what it needs to load the Amap JS API. */
    @GetMapping("/config")
    public Result<MapConfig> config() {
        String key = amapProperties.getJsKey();
        String securityCode = amapProperties.getJsSecurityCode();
        if (isMissing(key) || isMissing(securityCode)) {
            log.error("amap.js-key or amap.js-security-code is not configured in application-local.yml");
            throw new BusinessException(1030, "地图暂时不能用");
        }
        return Result.ok(new MapConfig(key, securityCode));
    }

    private static boolean isMissing(String value) {
        return value == null || value.isBlank() || value.startsWith("YOUR_");
    }
}