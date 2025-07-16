package com.spring.blog_application.dao;

import com.spring.blog_application.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByPostPostId(Long postId);

    @Query("SELECT c FROM Comment c JOIN FETCH c.post WHERE c.commentId = :id")
    Optional<Comment> findByIdWithPost(@Param("id") Long id);
}