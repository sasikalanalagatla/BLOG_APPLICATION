package com.sasikala.blog_application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class PostDto {
    private Long postId;

    @NotBlank
    private String postTitle;

    @NotBlank
    @Size(max = 250)
    private String postExcerpt;

    @NotBlank
    private String postContent;

    @NotBlank
    private String author;

    private boolean postIsPublished;

    private List<String> tags;
}