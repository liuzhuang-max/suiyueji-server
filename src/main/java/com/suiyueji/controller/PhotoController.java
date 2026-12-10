package com.suiyueji.controller;

import com.suiyueji.common.BusinessException;
import com.suiyueji.common.Result;
import com.suiyueji.config.AuthInterceptor;
import com.suiyueji.dto.PhotoView;
import com.suiyueji.service.PhotoService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api")
public class PhotoController {

    private final PhotoService photoService;

    public PhotoController(PhotoService photoService) {
        this.photoService = photoService;
    }

    @PostMapping("/stories/{storyId}/photos")
    public Result<PhotoView> upload(@RequestAttribute(AuthInterceptor.ATTR_USER_ID) Long userId,
                                    @PathVariable Long storyId,
                                    @RequestParam("file") MultipartFile file) {
        try {
            return Result.ok(photoService.add(userId, storyId, file.getBytes()));
        } catch (IOException e) {
            throw new BusinessException(1041, "没有收到照片，请再试一次");
        }
    }

    @GetMapping("/photos/{id}")
    public ResponseEntity<byte[]> download(@RequestAttribute(AuthInterceptor.ATTR_USER_ID) Long userId,
                                           @PathVariable Long id) {
        byte[] bytes = photoService.get(userId, id);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .header(HttpHeaders.CACHE_CONTROL, "private, max-age=3600")
                .header("X-Content-Type-Options", "nosniff")
                .body(bytes);
    }
}