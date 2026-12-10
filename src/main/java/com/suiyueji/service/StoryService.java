package com.suiyueji.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.suiyueji.common.BusinessException;
import com.suiyueji.common.StoryTitles;
import com.suiyueji.dto.CreateStoryRequest;
import com.suiyueji.dto.StoryView;
import com.suiyueji.entity.Story;
import com.suiyueji.entity.StoryType;
import com.suiyueji.entity.Visibility;
import com.suiyueji.mapper.StoryMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class StoryService {

    private static final int MAX_CONTENT_LENGTH = 10_000;
    private static final int MAX_TITLE_LENGTH = 100;
    private static final int MAX_PLACE_NAME_LENGTH = 100;
    private static final int MAX_REGION_LENGTH = 30;
    private static final int DEFAULT_LIMIT = 20;
    private static final int MAX_LIMIT = 50;

    private final StoryMapper storyMapper;
    private final PhotoService photoService;

    public StoryService(StoryMapper storyMapper, PhotoService photoService) {
        this.storyMapper = storyMapper;
        this.photoService = photoService;
    }

    public StoryView create(Long userId, CreateStoryRequest request) {
        String content = request.content() == null ? "" : request.content().trim();
        if (content.isEmpty()) {
            throw new BusinessException(1020, "请先说一段话再保存");
        }
        if (content.length() > MAX_CONTENT_LENGTH) {
            throw new BusinessException(1021, "内容太长了，请分成几篇来保存");
        }
        StoryType type = parseType(request.storyType());
        Visibility visibility = parseVisibility(request.visibility(), Visibility.PUBLIC);

        String title = request.title() == null ? "" : request.title().trim();
        if (title.isEmpty()) {
            title = StoryTitles.fromContent(content);
        }
        if (title.length() > MAX_TITLE_LENGTH) {
            throw new BusinessException(1022, "标题太长了，请缩短一些");
        }

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        Story story = new Story();
        story.setUserId(userId);
        story.setTitle(title);
        story.setContent(content);
        story.setStoryType(type.name());
        story.setVisibility(visibility.name());
        story.setCreatedAt(now);
        story.setUpdatedAt(now);
        applyLocation(story, request);

        storyMapper.insert(story);
        return toView(story, List.of());
    }

    /** The user's own stories, newest first. Pass the last id you received as beforeId to get the next page. */
    public List<StoryView> listMine(Long userId, Long beforeId, Integer limit) {
        int size = limit == null ? DEFAULT_LIMIT : Math.min(Math.max(limit, 1), MAX_LIMIT);
        LambdaQueryWrapper<Story> query = new LambdaQueryWrapper<Story>()
                .eq(Story::getUserId, userId)
                .orderByDesc(Story::getId)
                .last("LIMIT " + size);
        if (beforeId != null) {
            query.lt(Story::getId, beforeId);
        }
        List<Story> stories = storyMapper.selectList(query);
        Map<Long, List<Long>> photoIds = photoService.idsByStory(stories.stream().map(Story::getId).toList());
        return stories.stream()
                .map(story -> toView(story, photoIds.getOrDefault(story.getId(), List.of())))
                .toList();
    }

    @Transactional
    public StoryView changeVisibility(Long userId, Long storyId, String visibilityText) {
        Story story = findOwned(userId, storyId);
        Visibility visibility = parseVisibility(visibilityText, null);
        story.setVisibility(visibility.name());
        story.setUpdatedAt(LocalDateTime.now(ZoneOffset.UTC));
        storyMapper.updateById(story);
        List<Long> photoIds = photoService.idsByStory(List.of(story.getId())).getOrDefault(story.getId(), List.of());
        return toView(story, photoIds);
    }

    @Transactional
    public void delete(Long userId, Long storyId) {
        Story story = findOwned(userId, storyId);
        photoService.deleteForStory(story.getId());
        storyMapper.deleteById(story.getId());
    }

    private Story findOwned(Long userId, Long storyId) {
        Story story = storyMapper.selectOne(new LambdaQueryWrapper<Story>()
                .eq(Story::getId, storyId)
                .eq(Story::getUserId, userId));
        if (story == null) {
            // Same answer for "does not exist" and "belongs to someone else"
            throw new BusinessException(1023, "找不到这篇故事");
        }
        return story;
    }

    /** A place is optional, but when given it needs a name, a latitude and a longitude. */
    private static void applyLocation(Story story, CreateStoryRequest request) {
        String placeName = trimToNull(request.placeName());
        Double latitude = request.latitude();
        Double longitude = request.longitude();
        if (placeName == null && latitude == null && longitude == null) {
            return;
        }
        if (placeName == null || latitude == null || longitude == null) {
            throw new BusinessException(1026, "地点信息不完整，请重新选择地点");
        }
        if (!Double.isFinite(latitude) || !Double.isFinite(longitude)
                || latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            throw new BusinessException(1027, "地点位置不对，请重新选择地点");
        }
        if (placeName.length() > MAX_PLACE_NAME_LENGTH) {
            throw new BusinessException(1028, "地点名称太长，请重新选择地点");
        }
        story.setPlaceName(placeName);
        story.setLatitude(BigDecimal.valueOf(latitude).setScale(6, RoundingMode.HALF_UP));
        story.setLongitude(BigDecimal.valueOf(longitude).setScale(6, RoundingMode.HALF_UP));
        story.setProvince(limit(trimToNull(request.province()), MAX_REGION_LENGTH));
        story.setCity(limit(trimToNull(request.city()), MAX_REGION_LENGTH));
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static String limit(String value, int max) {
        return value == null || value.length() <= max ? value : value.substring(0, max);
    }

    private static StoryType parseType(String value) {
        try {
            return StoryType.valueOf(value == null ? "" : value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new BusinessException(1024, "请选择故事类型");
        }
    }

    private static Visibility parseVisibility(String value, Visibility whenMissing) {
        if (value == null || value.isBlank()) {
            if (whenMissing == null) {
                throw new BusinessException(1025, "请选择谁可以看到");
            }
            return whenMissing;
        }
        try {
            return Visibility.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new BusinessException(1025, "请选择谁可以看到");
        }
    }

    private static StoryView toView(Story story, List<Long> photoIds) {
        return new StoryView(
                story.getId(),
                story.getTitle(),
                story.getContent(),
                story.getStoryType(),
                story.getVisibility(),
                story.getPlaceName(),
                story.getLatitude() == null ? null : story.getLatitude().doubleValue(),
                story.getLongitude() == null ? null : story.getLongitude().doubleValue(),
                story.getProvince(),
                story.getCity(),
                photoIds,
                story.getCreatedAt().toInstant(ZoneOffset.UTC),
                story.getUpdatedAt().toInstant(ZoneOffset.UTC));
    }
}