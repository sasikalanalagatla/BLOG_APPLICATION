package com.spring.blog_application.service.impl;

import com.spring.blog_application.dao.CommentRepository;
import com.spring.blog_application.exception.NotFoundException;
import com.spring.blog_application.model.Comment;
import com.spring.blog_application.service.CommentService;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.spring.blog_application.constants.BlogConstants.COMMENT_NOT_FOUND;

@Service
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;

    public CommentServiceImpl(CommentRepository commentRepository) {
        this.commentRepository = commentRepository;
    }

    @Override
    public void saveComment(Comment comment) {
        commentRepository.save(comment);
    }

    @Override
    public List<Comment> getCommentsForPost(Long postId) {
        return commentRepository.findByPostPostId(postId);
    }

    @Override
    public Comment findById(Long id) {
        return commentRepository.findByIdWithPost(id)
                .orElseThrow(() -> new NotFoundException(COMMENT_NOT_FOUND));
    }

    @Override
    public void deleteById(Long id) {
        commentRepository.deleteById(id);
    }
}