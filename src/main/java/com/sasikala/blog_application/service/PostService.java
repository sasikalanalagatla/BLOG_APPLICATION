package com.sasikala.blog_application.service;

import com.sasikala.blog_application.model.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PostService {
    void savePostWithTags(Post post, String tagInput);

    void updatePostWithTags(Post post, String tagInput);

    void deletePost(Long id);

    Post getPostById(Long postId);

    Page<Post> getAllPosts(Pageable pageable);

    Page<Post> searchPosts(String query, Pageable pageable);

    String getCommaSeparatedTagsForPost(Long postId);

    Page<Post> searchPostsByQueryAndAuthors(String query, List<String> authors, Pageable pageable);

    List<String> getAllAuthors();

    Page<Post> searchPostsByQueryAuthorsAndTags(String query, List<String> authors, List<String> tags,
                                                Pageable pageable);


}