package com.suiyueji.controller;

import com.suiyueji.common.BusinessException;
import com.suiyueji.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("status", "UP");
        data.put("app", "suiyueji-server");
        data.put("time", Instant.now().toString());
        return Result.ok(data);
    }

    // TEMPORARY test endpoints: only for checking error handling. Remove in a later step.
    @GetMapping("/health/fail")
    public Result<Void> fail() {
        throw new BusinessException(1001, "This is a test business error");
    }

    @GetMapping("/health/crash")
    public Result<Void> crash() {
        throw new IllegalStateException("test crash");
    }
}