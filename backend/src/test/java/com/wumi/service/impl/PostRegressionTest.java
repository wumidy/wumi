package com.wumi.service.impl;

import com.wumi.common.BusinessException;
import com.wumi.common.UserContext;
import com.wumi.dto.PostImageRequest;
import com.wumi.dto.PostRequest;
import com.wumi.dto.VideoLink;
import com.wumi.entity.Post;
import com.wumi.entity.PostMedia;
import com.wumi.entity.User;
import com.wumi.mapper.*;
import com.wumi.service.OssService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostRegressionTest {
    @Mock PostMapper posts;
    @Mock PostMediaMapper media;
    @Mock PostCircleMapper circles;
    @Mock FavoriteMapper favorites;
    @Mock LikeMapper likes;
    @Mock PostCleanupMapper cleanup;
    @Mock UserMapper users;
    @Mock OssService oss;
    @InjectMocks PostServiceImpl service;

    private final Post post = new Post();
    private final PostRequest edit = new PostRequest();

    @BeforeEach
    void start() {
        UserContext.set(1L);
        post.setId(7L);
        post.setUserId(1L);
        post.setIsFeatured(0);
        post.setIsAnnouncement(0);
        post.setVisibility(3);
        edit.setContent("修改后的正文");
        TransactionSynchronizationManager.initSynchronization();
    }

    @AfterEach
    void finish() {
        TransactionSynchronizationManager.clearSynchronization();
        UserContext.clear();
    }

    @Test
    void privateFavoriteIsNotSerializedForFormerViewer() {
        post.setVisibility(0);
        UserContext.set(2L);
        when(posts.findById(7L)).thenReturn(post);
        assertNull(service.getPostVO(7L));
        verifyNoInteractions(media, oss);
    }

    @Test
    void narrowingVisibilityClearsOtherUsersButPreservesOwner() {
        when(posts.lockById(7L)).thenReturn(post);
        when(cleanup.participants(7L)).thenReturn(List.of(1L, 2L));
        when(likes.delete(7L, 2L)).thenReturn(1);
        edit.setVisibility(0);
        service.update(7L, edit);
        verify(favorites).delete(7L, 2L);
        verify(favorites, never()).delete(7L, 1L);
        verify(cleanup).removeComments(7L, 2L);
        verify(cleanup).removeNotices(7L, 2L);
        verify(cleanup).clearLikes(7L, null);
        verify(cleanup).recount(7L);
    }

    private PostMedia image(String key) {
        PostMedia item = new PostMedia();
        item.setType(0);
        item.setUrl(key);
        item.setThumbUrl(key);
        return item;
    }

    @Test
    void deleteOnlyRemovedImagesAfterCommit() {
        when(posts.lockById(7L)).thenReturn(post);
        when(media.findByPostId(7L)).thenReturn(List.of(image("keep"), image("remove")));
        PostImageRequest keep = new PostImageRequest();
        keep.setKey("keep");
        edit.setImages(List.of(keep));
        service.update(7L, edit);
        verifyNoInteractions(oss);
        TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
        verify(oss).deleteObject("remove");
        verifyNoMoreInteractions(oss);
    }

    @Test
    void rolledBackEditDoesNotDeleteImages() {
        when(posts.lockById(7L)).thenReturn(post);
        when(media.findByPostId(7L)).thenReturn(List.of(image("original")));
        edit.setImages(List.of());
        service.update(7L, edit);
        TransactionSynchronizationManager.getSynchronizations().forEach(
                callback -> callback.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));
        verifyNoInteractions(oss);
    }

    @Test
    void featuredMediaLimitsAndAnnouncementIntersection() {
        User admin = new User();
        admin.setIsAdmin(1);
        when(users.findById(1L)).thenReturn(admin);
        when(posts.lockById(7L)).thenReturn(post);
        edit.setFeatured(true);
        edit.setImages(IntStream.range(0, 30).mapToObj(i -> {
            PostImageRequest item = new PostImageRequest();
            item.setKey("post/1/%032x.jpg".formatted(i));
            return item;
        }).toList());
        edit.setVideos(List.of(new VideoLink("https://youtu.be/example")));
        service.update(7L, edit);
        verify(media, times(31)).insert(any());
        edit.setAnnouncement(true);
        assertThrows(BusinessException.class, () -> service.update(7L, edit));
        edit.setImages(List.of());
        assertThrows(BusinessException.class, () -> service.update(7L, edit));
    }
}
