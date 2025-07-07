package com.sasikala.blog_application.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@Table(name = "posts")
public class Post {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long postId;

    @Column(nullable = false, unique = true)
    @NotBlank
    private String postTitle;

    @Size(max = 250)
    @Column(nullable = false)
    private String postExcerpt;

    private String postContent;

    @NotBlank
    private String author;

    private LocalDateTime postPublishedAt;

    @Column(nullable = false)
    private boolean postIsPublished;

    @CreationTimestamp
    private LocalDateTime postCreatedAt;

    @UpdateTimestamp
    private LocalDateTime postUpdatedAt;

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Comment> comments;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "post_tags",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private List<Tag> tags;
}