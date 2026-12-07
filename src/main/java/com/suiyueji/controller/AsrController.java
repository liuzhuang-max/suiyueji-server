package com.suiyueji.controller;

import com.suiyueji.common.Result;
import com.suiyueji.dto.TranscribeResponse;
import com.suiyueji.service.AsrService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/asr")
public class AsrController {

    private final AsrService asrService;

    public AsrController(AsrService asrService) {
        this.asrService = asrService;
    }

    @PostMapping("/transcribe")
    public Result<TranscribeResponse> transcribe(@RequestParam("file") MultipartFile file) {
        return Result.ok(asrService.transcribe(file));
    }
}