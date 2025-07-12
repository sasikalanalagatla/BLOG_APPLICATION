package com.sasikala.blog_application.service.impl;

import com.sasikala.blog_application.dao.CommentRepository;
import com.sasikala.blog_application.exception.NotFoundException;
import com.sasikala.blog_application.model.Comment;
import com.sasikala.blog_application.service.CommentService;
import org.springframework.stereotype.Service;

import java.util.List;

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
                .orElseThrow(() -> new NotFoundException("Comment not found"));
    }

    @Override
    public void deleteById(Long id) {
        commentRepository.deleteById(id);
    }
}