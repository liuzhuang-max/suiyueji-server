package com.suiyueji.service;

import com.suiyueji.common.BusinessException;
import static org.junit.jupiter.api.Assertions.assertThrows;
import com.suiyueji.dto.CreateStoryRequest;
import com.suiyueji.dto.PhotoView;
import com.suiyueji.dto.StoryView;
import com.suiyueji.entity.User;
import com.suiyueji.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@TestPropertySource(properties = {"app.photos.dir=target/test-photos", "app.photos.max-per-story=2"})
@Transactional
class PhotoServiceTest {

    @Autowired
    private PhotoService photoService;
    @Autowired
    private StoryService storyService;
    @Autowired
    private UserMapper userMapper;

    private Long createUser(String phone) {
        User user = new User();
        user.setPhone(phone);
        userMapper.insert(user);
        return user.getId();
    }

    private static byte[] samplePng() throws IOException {
        BufferedImage image = new BufferedImage(40, 30, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "png", out);
        return out.toByteArray();
    }

    private StoryView newStory(Long userId) {
        return storyService.create(userId, CreateStoryRequest.of(null, "有照片的故事。", "LIFE", null));
    }

    @Test
    void ownerCanAddPhotosUpToTheLimit() throws IOException {
        Long alice = createUser("13900000051");
        StoryView story = newStory(alice);

        PhotoView first = photoService.add(alice, story.id(), samplePng());
        PhotoView second = photoService.add(alice, story.id(), samplePng());
        assertEquals(40, first.width());
        assertEquals(30, first.height());

        assertEquals(1040, assertThrows(BusinessException.class,
                () -> photoService.add(alice, story.id(), samplePng())).getCode());

        StoryView listed = storyService.listMine(alice, null, 1).get(0);
        assertEquals(List.of(first.id(), second.id()), listed.photoIds());
    }

    @Test
    void onlyTheOwnerCanAddPhotos() throws IOException {
        Long alice = createUser("13900000052");
        Long bob = createUser("13900000053");
        StoryView story = newStory(alice);

        assertEquals(1023, assertThrows(BusinessException.class,
                () -> photoService.add(bob, story.id(), samplePng())).getCode());
    }

    @Test
    void photosFollowTheStoryVisibility() throws IOException {
        Long alice = createUser("13900000054");
        Long bob = createUser("13900000055");
        StoryView story = newStory(alice);
        PhotoView photo = photoService.add(alice, story.id(), samplePng());

        // public story: other people can see the photo
        assertEquals((byte) 0xFF, photoService.get(bob, photo.id())[0]);

        // private story: only the owner can
        storyService.changeVisibility(alice, story.id(), "PRIVATE");
        assertEquals(1043, assertThrows(BusinessException.class,
                () -> photoService.get(bob, photo.id())).getCode());
        assertEquals((byte) 0xFF, photoService.get(alice, photo.id())[0]);
    }

    @Test
    void deletingTheStoryRemovesItsPhotos() throws IOException {
        Long alice = createUser("13900000056");
        StoryView story = newStory(alice);
        PhotoView photo = photoService.add(alice, story.id(), samplePng());

        storyService.delete(alice, story.id());

        assertEquals(1043, assertThrows(BusinessException.class,
                () -> photoService.get(alice, photo.id())).getCode());
    }

    @Test
    void rejectsFilesThatAreNotImages() {
        Long alice = createUser("13900000057");
        StoryView story = newStory(alice);

        assertEquals(1041, assertThrows(BusinessException.class,
                () -> photoService.add(alice, story.id(), "hello".getBytes(StandardCharsets.UTF_8))).getCode());
    }
}