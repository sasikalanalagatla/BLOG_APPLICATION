package com.spring.blog_application.controller;

import com.spring.blog_application.model.Comment;
import com.spring.blog_application.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/edit")
    public String editCommentForm(@RequestParam("id") Long commentId, Model model) {
        Comment comment = commentService.findById(commentId);
        String loggedInUser = SecurityContextHolder.getContext().getAuthentication().getName();
        String postAuthor = comment.getPost().getAuthor();
        boolean isAdmin = SecurityContextHolder.getContext().getAuthentication().getAuthorities().
                toString().contains("ROLE_ADMIN");

        if (!loggedInUser.equals(postAuthor) && !isAdmin) {
            return "error/403";
        }

        model.addAttribute("comment", comment);
        return "edit_comment";
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/update")
    public String updateComment(@RequestParam("id") Long commentId,
                                @Valid @ModelAttribute("comment") Comment comment,
                                BindingResult result) {
        Comment existingComment = commentService.findById(commentId);
        String loggedInUser = SecurityContextHolder.getContext().getAuthentication().getName();
        String postAuthor = existingComment.getPost().getAuthor();
        boolean isAdmin = SecurityContextHolder.getContext().getAuthentication().getAuthorities().
                toString().contains("ROLE_ADMIN");

        if (!loggedInUser.equals(postAuthor) && !isAdmin) {
            return "error/403";
        }

        if (result.hasErrors()) {
            comment.setPost(existingComment.getPost());
            return "edit_comment";
        }

        existingComment.setCommenterName(comment.getCommenterName());
        existingComment.setCommenterEmail(comment.getCommenterEmail());
        existingComment.setCommentContent(comment.getCommentContent());

        commentService.saveComment(existingComment);
        return "redirect:/posts/" + existingComment.getPost().getPostId();
    }

    @PostMapping("/delete/{commentId}")
    public String deleteComment(@PathVariable Long commentId, RedirectAttributes redirectAttributes) {
        Comment comment = commentService.findById(commentId);
        String loggedInUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        String postAuthor = comment.getPost().getAuthor();
        boolean isAdmin = SecurityContextHolder.getContext().getAuthentication().getAuthorities().
                toString().contains("ROLE_ADMIN");

        if (!loggedInUsername.equals(postAuthor) && !isAdmin) {
            redirectAttributes.addFlashAttribute("error",
                    "You are not allowed to delete this comment.");
            return "redirect:/";
        }

        commentService.deleteById(commentId);
        return "redirect:/posts/" + comment.getPost().getPostId();
    }
}