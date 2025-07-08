package com.sasikala.blog_application.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class PostDto {
    private Long postId;
    @NotBlank
    private String postTitle;
    @NotBlank
    private String postExcerpt;
    @NotBlank
    private String postContent;
    @NotBlank
    private String author;
    private boolean published;
    private List<String> tags;
}