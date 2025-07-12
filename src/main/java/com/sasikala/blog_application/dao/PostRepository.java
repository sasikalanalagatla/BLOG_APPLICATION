package com.sasikala.blog_application.dao;

import com.sasikala.blog_application.model.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostRepository extends JpaRepository<Post, Long> {
    @Query("""
    SELECT p FROM Post p
    WHERE LOWER(p.postTitle) LIKE LOWER(CONCAT('%', :query, '%'))
       OR LOWER(p.postContent) LIKE LOWER(CONCAT('%', :query, '%'))
       OR LOWER(p.author) LIKE LOWER(CONCAT('%', :query, '%'))
    """)
    Page<Post> searchWithPagination(@Param("query") String query, Pageable pageable);
    Page<Post> findByPostIsPublished(boolean isPublished, Pageable pageable);
}