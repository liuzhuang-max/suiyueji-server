package com.suiyueji.service;

import com.suiyueji.common.BusinessException;
import com.suiyueji.dto.CreateStoryRequest;
import com.suiyueji.dto.StoryView;
import com.suiyueji.entity.User;
import com.suiyueji.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class StoryServiceTest {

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

    private int createError(Long userId, CreateStoryRequest request) {
        return assertThrows(BusinessException.class, () -> storyService.create(userId, request)).getCode();
    }

    @Test
    void createsWithAutoTitleAndPublicByDefault() {
        Long user = createUser("13900000011");

        StoryView story = storyService.create(user,
                CreateStoryRequest.of(null, "  今天去公园散步了。天气很好。 ", "life", null));

        assertNotNull(story.id());
        assertNotNull(story.createdAt());
        assertEquals("今天去公园散步了", story.title());
        assertEquals("今天去公园散步了。天气很好。", story.content());
        assertEquals("LIFE", story.storyType());
        assertEquals("PUBLIC", story.visibility());
        assertNull(story.placeName());
        assertNull(story.latitude());
    }

    @Test
    void keepsGivenTitleAndVisibility() {
        Long user = createUser("13900000012");

        StoryView story = storyService.create(user,
                CreateStoryRequest.of("我的第一次远行", "那年我第一次坐火车去北京。", "TRAVEL", "private"));

        assertEquals("我的第一次远行", story.title());
        assertEquals("TRAVEL", story.storyType());
        assertEquals("PRIVATE", story.visibility());
    }

    @Test
    void rejectsInvalidInput() {
        Long user = createUser("13900000013");

        assertEquals(1020, createError(user, CreateStoryRequest.of(null, "   ", "LIFE", null)));
        assertEquals(1021, createError(user, CreateStoryRequest.of(null, "字".repeat(10_001), "LIFE", null)));
        assertEquals(1024, createError(user, CreateStoryRequest.of(null, "内容。", "FUN", null)));
        assertEquals(1025, createError(user, CreateStoryRequest.of(null, "内容。", "LIFE", "SECRET")));
    }

    @Test
    void listsNewestFirstAndOnlyOwnStories() {
        Long alice = createUser("13900000021");
        Long bob = createUser("13900000022");
        StoryView first = storyService.create(alice, CreateStoryRequest.of(null, "第一篇。", "LIFE", null));
        StoryView second = storyService.create(alice, CreateStoryRequest.of(null, "第二篇。", "CAREER", null));
        StoryView third = storyService.create(alice, CreateStoryRequest.of(null, "第三篇。", "TRAVEL", null));
        storyService.create(bob, CreateStoryRequest.of(null, "别人的故事。", "LIFE", null));

        List<StoryView> all = storyService.listMine(alice, null, null);
        assertEquals(List.of(third.id(), second.id(), first.id()), all.stream().map(StoryView::id).toList());

        List<StoryView> firstPage = storyService.listMine(alice, null, 2);
        assertEquals(2, firstPage.size());
        List<StoryView> secondPage = storyService.listMine(alice, firstPage.get(1).id(), 2);
        assertEquals(List.of(first.id()), secondPage.stream().map(StoryView::id).toList());
    }

    @Test
    void onlyTheOwnerCanChangeOrDelete() {
        Long alice = createUser("13900000031");
        Long bob = createUser("13900000032");
        StoryView story = storyService.create(alice, CreateStoryRequest.of(null, "我的故事。", "LIFE", null));

        assertEquals(1023, assertThrows(BusinessException.class,
                () -> storyService.changeVisibility(bob, story.id(), "PRIVATE")).getCode());
        assertEquals(1023, assertThrows(BusinessException.class,
                () -> storyService.delete(bob, story.id())).getCode());

        StoryView changed = storyService.changeVisibility(alice, story.id(), "PRIVATE");
        assertEquals("PRIVATE", changed.visibility());

        storyService.delete(alice, story.id());
        assertTrue(storyService.listMine(alice, null, null).isEmpty());
    }

    @Test
    void storesAndReturnsALocation() {
        Long user = createUser("13900000041");

        StoryView story = storyService.create(user, new CreateStoryRequest(
                null, "我去了颐和园。", "TRAVEL", null,
                "颐和园", 39.999947, 116.275469, "北京市", "北京市"));

        assertEquals("颐和园", story.placeName());
        assertEquals(39.999947, story.latitude(), 0.000001);
        assertEquals(116.275469, story.longitude(), 0.000001);
        assertEquals("北京市", story.province());
        assertEquals("北京市", story.city());

        // read it back from the database
        StoryView fromList = storyService.listMine(user, null, 1).get(0);
        assertEquals("颐和园", fromList.placeName());
        assertEquals(116.275469, fromList.longitude(), 0.000001);
    }

    @Test
    void rejectsAnIncompleteLocation() {
        Long user = createUser("13900000042");

        assertEquals(1026, createError(user, new CreateStoryRequest(
                null, "内容。", "LIFE", null, "颐和园", null, null, null, null)));
        assertEquals(1026, createError(user, new CreateStoryRequest(
                null, "内容。", "LIFE", null, null, 39.9, 116.2, null, null)));
    }

    @Test
    void rejectsImpossibleCoordinates() {
        Long user = createUser("13900000043");

        assertEquals(1027, createError(user, new CreateStoryRequest(
                null, "内容。", "LIFE", null, "某地", 95.0, 116.2, null, null)));
        assertEquals(1027, createError(user, new CreateStoryRequest(
                null, "内容。", "LIFE", null, "某地", 39.9, 181.0, null, null)));
    }
}