package com.sasikala.blog_application.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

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
    private String tagName;

    @CreationTimestamp
    private LocalDateTime tagCreatedAt;

    @UpdateTimestamp
    private LocalDateTime tagUpdatedAt;

    @ManyToMany(mappedBy = "tags")
    private List<Post> posts;
}
