package com.sasikala.blog_application.service;

import com.sasikala.blog_application.model.Comment;

import java.util.List;

public interface CommentService {
    void saveComment(Comment comment);

    List<Comment> getCommentsForPost(Long postId);

    Comment findById(Long id);

    void deleteById(Long id);
}