package com.suiyueji.controller;

import com.suiyueji.common.BusinessException;
import com.suiyueji.config.AmapProperties;
import com.suiyueji.dto.MapConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MapControllerTest {

    @Test
    void returnsTheKeyAndSecurityCodeWhenConfigured() {
        AmapProperties properties = new AmapProperties();
        properties.setJsKey("test-key");
        properties.setJsSecurityCode("test-code");

        MapConfig config = new MapController(properties).config().getData();

        assertEquals("test-key", config.key());
        assertEquals("test-code", config.securityJsCode());
    }

    @Test
    void refusesWhenMissingOrStillAPlaceholder() {
        AmapProperties properties = new AmapProperties();
        MapController controller = new MapController(properties);
        assertEquals(1030, assertThrows(BusinessException.class, controller::config).getCode());

        properties.setJsKey("YOUR_AMAP_JS_KEY");
        properties.setJsSecurityCode("YOUR_AMAP_JS_SECURITY_CODE");
        assertEquals(1030, assertThrows(BusinessException.class, controller::config).getCode());
    }
}