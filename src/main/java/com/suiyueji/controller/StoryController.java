package com.suiyueji.controller;

import com.suiyueji.common.Result;
import com.suiyueji.config.AuthInterceptor;
import com.suiyueji.dto.CreateStoryRequest;
import com.suiyueji.dto.StoryView;
import com.suiyueji.dto.UpdateVisibilityRequest;
import com.suiyueji.service.StoryService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stories")
public class StoryController {

    private final StoryService storyService;

    public StoryController(StoryService storyService) {
        this.storyService = storyService;
    }

    @PostMapping
    public Result<StoryView> create(@RequestAttribute(AuthInterceptor.ATTR_USER_ID) Long userId,
                                    @RequestBody CreateStoryRequest request) {
        return Result.ok(storyService.create(userId, request));
    }

    @GetMapping("/mine")
    public Result<List<StoryView>> mine(@RequestAttribute(AuthInterceptor.ATTR_USER_ID) Long userId,
                                        @RequestParam(required = false) Long beforeId,
                                        @RequestParam(required = false) Integer limit) {
        return Result.ok(storyService.listMine(userId, beforeId, limit));
    }

    @PatchMapping("/{id}/visibility")
    public Result<StoryView> changeVisibility(@RequestAttribute(AuthInterceptor.ATTR_USER_ID) Long userId,
                                              @PathVariable Long id,
                                              @RequestBody UpdateVisibilityRequest request) {
        return Result.ok(storyService.changeVisibility(userId, id, request.visibility()));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@RequestAttribute(AuthInterceptor.ATTR_USER_ID) Long userId,
                               @PathVariable Long id) {
        storyService.delete(userId, id);
        return Result.ok();
    }
}