package com.sasikala.blog_application.dao;

import com.sasikala.blog_application.model.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PostRepository extends JpaRepository<Post,Long> {
    boolean existsByPostTitle(String postTitle);

    @Query(value = """
    SELECT * FROM posts
    WHERE LOWER(post_title) LIKE LOWER(CONCAT('%', :query, '%'))
       OR LOWER(post_content) LIKE LOWER(CONCAT('%', :query, '%'))
       OR LOWER(author) LIKE LOWER(CONCAT('%', :query, '%'))
    """, nativeQuery = true)
    List<Post> fullTextSearchNative(@Param("query") String query);

    Page<Post> findAll(Pageable pageable);
}
