package com.sasikala.blog_application.service;

import com.sasikala.blog_application.model.Post;

import java.util.List;

public interface PostService {
    void savePostWithTags(Post post, String tagInput);

    List<Post> getAllPosts();

    Post getPostById(Long postId);

    void updatePostWithTags(Post post, String tagInput);

    void deletePost(Long id);

    List<Post> fullTextSearch(String query);

    List<Post> getPagedPostsSortedByDate(int page, int size, String sortDirection);

    String getCommaSeparatedTagsForPost(Long postId);

    List<Post> sortPostsManually(List<Post> allMatchedPosts, String sort);
}