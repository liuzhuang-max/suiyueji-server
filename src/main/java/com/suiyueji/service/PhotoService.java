package com.suiyueji.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.suiyueji.common.BusinessException;
import com.suiyueji.config.PhotoProperties;
import com.suiyueji.dto.PhotoView;
import com.suiyueji.entity.Story;
import com.suiyueji.entity.StoryPhoto;
import com.suiyueji.entity.Visibility;
import com.suiyueji.mapper.StoryMapper;
import com.suiyueji.mapper.StoryPhotoMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class PhotoService {

    private static final Logger log = LoggerFactory.getLogger(PhotoService.class);

    private final PhotoProperties properties;
    private final StoryMapper storyMapper;
    private final StoryPhotoMapper photoMapper;
    private final ImageProcessor imageProcessor;

    public PhotoService(PhotoProperties properties, StoryMapper storyMapper,
                        StoryPhotoMapper photoMapper, ImageProcessor imageProcessor) {
        this.properties = properties;
        this.storyMapper = storyMapper;
        this.photoMapper = photoMapper;
        this.imageProcessor = imageProcessor;
    }

    @Transactional
    public PhotoView add(Long userId, Long storyId, byte[] bytes) {
        Story story = storyMapper.selectOne(new LambdaQueryWrapper<Story>()
                .eq(Story::getId, storyId)
                .eq(Story::getUserId, userId));
        if (story == null) {
            throw new BusinessException(1023, "找不到这篇故事");
        }

        int max = properties.getMaxPerStory();
        Long count = photoMapper.selectCount(new LambdaQueryWrapper<StoryPhoto>().eq(StoryPhoto::getStoryId, storyId));
        if (count >= max) {
            throw new BusinessException(1040, "每篇故事最多放" + max + "张照片");
        }

        ImageProcessor.CleanImage image = imageProcessor.toCleanJpeg(bytes);

        StoryPhoto photo = new StoryPhoto();
        photo.setStoryId(storyId);
        photo.setUserId(userId);
        photo.setFileName(UUID.randomUUID().toString().replace("-", "") + ".jpg");
        photo.setWidth(image.width());
        photo.setHeight(image.height());
        photo.setSizeBytes(image.bytes().length);
        photo.setCreatedAt(LocalDateTime.now(ZoneOffset.UTC));
        photoMapper.insert(photo);

        try {
            Files.write(directory().resolve(photo.getFileName()), image.bytes());
        } catch (IOException e) {
            // the exception rolls the database row back too
            throw new IllegalStateException("Could not save the photo file", e);
        }
        return new PhotoView(photo.getId(), storyId, image.width(), image.height());
    }

    /** The owner may always read a photo; everyone else only while its story is public. */
    public byte[] get(Long userId, Long photoId) {
        StoryPhoto photo = photoMapper.selectById(photoId);
        Story story = photo == null ? null : storyMapper.selectById(photo.getStoryId());
        boolean allowed = story != null
                && (story.getUserId().equals(userId) || Visibility.PUBLIC.name().equals(story.getVisibility()));
        if (!allowed) {
            throw new BusinessException(1043, "找不到这张照片");
        }

        Path dir = directory();
        Path file = dir.resolve(photo.getFileName()).normalize();
        if (!file.startsWith(dir) || !Files.isRegularFile(file)) {
            log.warn("The file of photo {} is missing", photoId);
            throw new BusinessException(1043, "找不到这张照片");
        }
        try {
            return Files.readAllBytes(file);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read the photo file", e);
        }
    }

    /** For each story id, the ids of its photos in the order they were added. */
    public Map<Long, List<Long>> idsByStory(Collection<Long> storyIds) {
        if (storyIds.isEmpty()) {
            return Map.of();
        }
        List<StoryPhoto> photos = photoMapper.selectList(new LambdaQueryWrapper<StoryPhoto>()
                .in(StoryPhoto::getStoryId, storyIds)
                .orderByAsc(StoryPhoto::getId));
        Map<Long, List<Long>> result = new HashMap<>();
        for (StoryPhoto photo : photos) {
            result.computeIfAbsent(photo.getStoryId(), key -> new ArrayList<>()).add(photo.getId());
        }
        return result;
    }

    /** Removes the rows and the files of every photo of a story. */
    public void deleteForStory(Long storyId) {
        LambdaQueryWrapper<StoryPhoto> query = new LambdaQueryWrapper<StoryPhoto>().eq(StoryPhoto::getStoryId, storyId);
        List<StoryPhoto> photos = photoMapper.selectList(query);
        if (photos.isEmpty()) {
            return;
        }
        photoMapper.delete(query);
        Path dir = directory();
        for (StoryPhoto photo : photos) {
            try {
                Files.deleteIfExists(dir.resolve(photo.getFileName()).normalize());
            } catch (IOException e) {
                log.warn("Could not delete the file of photo {}", photo.getId());
            }
        }
    }

    private Path directory() {
        Path dir = Paths.get(properties.getDir()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create the photo folder " + dir, e);
        }
        return dir;
    }
}