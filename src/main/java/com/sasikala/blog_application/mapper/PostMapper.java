package com.sasikala.blog_application.mapper;

import com.sasikala.blog_application.dto.PostDto;
import com.sasikala.blog_application.model.Post;
import com.sasikala.blog_application.model.Tag;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PostMapper {

    public static PostDto toDto(Post post) {
        PostDto dto = new PostDto();
        dto.setPostId(post.getPostId());
        dto.setPostTitle(post.getPostTitle());
        dto.setPostExcerpt(post.getPostExcerpt());
        dto.setPostContent(post.getPostContent());
        dto.setAuthor(post.getAuthor());
        dto.setPostIsPublished(post.isPostIsPublished());

        if (post.getTags() != null) {
            List<String> tagNames = new ArrayList<>();
            for (Tag tag : post.getTags()) {
                tagNames.add(tag.getTagName());
            }
            dto.setTags(tagNames);
        }

        return dto;
    }

    public static Post toEntity(PostDto dto, List<Tag> tags) {
        Post post = new Post();
        post.setPostId(dto.getPostId());
        post.setPostTitle(dto.getPostTitle());
        post.setPostExcerpt(dto.getPostExcerpt());
        post.setPostContent(dto.getPostContent());
        post.setAuthor(dto.getAuthor());
        post.setPostIsPublished(dto.isPostIsPublished());
        post.setTags(tags);

        if (dto.isPostIsPublished()) {
            post.setPostPublishedAt(LocalDateTime.now());
        }

        return post;
    }
}