package com.spring.blog_application.service;

import com.spring.blog_application.model.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PostService {

    void savePostWithTags(Post post, String tagInput, String username);

    void updatePostWithTags(Post post, String tagInput);

    void deletePost(Long id);

    Post getPostById(Long id);

    String getCommaSeparatedTagsForPost(Long postId);

    List<String> getAllAuthors();

    Page<Post> searchPostsByQueryAuthorsAndTags(String query, List<String> authors, List<String> tags, Pageable pageable);

    void savePostAsAdmin(Post post, Long authorId, String tagInput);

    void updatePostWithTagsAsAdmin(Post post, String tagInput, Long authorId);
}