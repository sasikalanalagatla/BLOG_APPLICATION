package com.sasikala.blog_application.dao;

import com.sasikala.blog_application.model.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {
    @Query("""
                SELECT DISTINCT p FROM Post p
                LEFT JOIN p.tags t
                WHERE LOWER(p.postTitle) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(p.postContent) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(p.author) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(t.tagName) LIKE LOWER(CONCAT('%', :query, '%'))
            """)
    Page<Post> searchWithPagination(@Param("query") String query, Pageable pageable);

    Page<Post> findByAuthorIn(List<String> authors, Pageable pageable);

    @Query("SELECT DISTINCT p.author FROM Post p WHERE p.author IS NOT NULL")
    List<String> findDistinctAuthors();

    @Query("SELECT p FROM Post p WHERE (p.postTitle LIKE %:query% OR p.postContent LIKE %:query%) " +
            "AND p.author IN :authors")
    Page<Post> findByTitleOrContentContainingAndAuthorIn(@Param("query") String query,
                                                         @Param("authors") List<String> authors,
                                                         Pageable pageable);

    @Query("""
            SELECT DISTINCT p FROM Post p
            LEFT JOIN p.tags t
            WHERE (:query IS NULL OR LOWER(p.postTitle) LIKE LOWER(CONCAT('%', :query, '%'))
                               OR LOWER(p.postContent) LIKE LOWER(CONCAT('%', :query, '%'))
                               OR LOWER(p.author) LIKE LOWER(CONCAT('%', :query, '%')))
            AND (:authors IS NULL OR p.author IN :authors)
            AND (:tags IS NULL OR t.tagName IN :tags)
            """)
    Page<Post> searchWithFilters(@Param("query") String query,
                                 @Param("authors") List<String> authors,
                                 @Param("tags") List<String> tags,
                                 Pageable pageable);
}