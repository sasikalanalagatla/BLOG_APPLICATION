package com.sasikala.blog_application.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.CreatedBy;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@Table(name = "tags")
public class Tag {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long tagId;

    @Column(nullable = false)
    @NotBlank
    private String tagName;

    @CreatedBy
    private LocalDateTime tagCreatedAt;

    @UpdateTimestamp
    private LocalDateTime tagUpdatedAt;

    @ManyToMany(mappedBy = "tags")
    private List<Post> posts;
}
