package com.sasikala.blog_application.dao;

import com.sasikala.blog_application.model.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TagRepository extends JpaRepository<Tag,Long> {
    boolean existsByTagName(String tagName);
    Optional<Tag> findByTagName(String tagName);
    List<Tag> findByTagNameIn(List<String> tagNames);
}
