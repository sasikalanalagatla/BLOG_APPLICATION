package com.sasikala.blog_application.controller;

import com.sasikala.blog_application.model.Comment;
import com.sasikala.blog_application.service.CommentService;
import com.sasikala.blog_application.service.PostService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class CommentController {

    private final CommentService commentService;
    private final PostService postService;

    public CommentController(CommentService commentService, PostService postService) {
        this.commentService = commentService;
        this.postService = postService;
    }

    @GetMapping("/comments.edit")
    public String editCommentForm(@RequestParam("id") Long commentId, Model model) {
        Comment comment = commentService.findById(commentId);
        model.addAttribute("comment", comment);
        return "edit_comment";
    }

    @PostMapping("/comments.update")
    public String updateComment(@RequestParam("id") Long commentId,
                                @Valid @ModelAttribute("comment") Comment comment,
                                BindingResult result,
                                Model model) {
        if (result.hasErrors()) {
            Comment original = commentService.findById(commentId);
            comment.setPost(original.getPost());
            return "edit_comment";
        }

        Comment existingComment = commentService.findById(commentId);
        existingComment.setCommenterName(comment.getCommenterName());
        existingComment.setCommenterEmail(comment.getCommenterEmail());
        existingComment.setCommentContent(comment.getCommentContent());

        commentService.saveComment(existingComment);
        return "redirect:/posts/" + existingComment.getPost().getPostId();
    }

    // POST delete comment
    @PostMapping("/comments.delete")
    public String deleteComment(@RequestParam("id") Long commentId) {
        Comment comment = commentService.findById(commentId);
        Long postId = comment.getPost().getPostId();
        commentService.deleteById(commentId);
        return "redirect:/posts/" + postId;
    }
}