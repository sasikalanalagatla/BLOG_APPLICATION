package com.sasikala.blog_application.service;

import com.sasikala.blog_application.model.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PostService {
    void savePostWithTags(Post post, String tagInput);

    void updatePostWithTags(Post post, String tagInput);

    void deletePost(Long id);

    Post getPostById(Long postId);

    Page<Post> getAllPosts(Pageable pageable);

    Page<Post> searchPosts(String query, Pageable pageable);

    String getCommaSeparatedTagsForPost(Long postId);

    Page<Post> getPostsByPublishedStatus(boolean isPublished, Pageable pageable);
}