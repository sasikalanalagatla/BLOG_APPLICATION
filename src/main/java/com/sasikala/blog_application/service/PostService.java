package com.sasikala.blog_application.service;

import com.sasikala.blog_application.dto.PostDto;
import com.sasikala.blog_application.model.Post;

import java.util.List;
import java.util.Optional;

public interface PostService {
    void savePost(PostDto postDto);
    List<PostDto> getAllPosts();
    Optional<PostDto> getById(Long id);
    Post getPostById(Long postId);
    void updatePost(PostDto postDto);
}