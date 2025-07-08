package com.sasikala.blog_application.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TagDto {
    private Long tagId;
    @NotBlank
    private String tagName;
}
