package com.spring.blog_application.controller;

import com.spring.blog_application.model.Comment;
import com.spring.blog_application.model.Post;
import com.spring.blog_application.service.CommentService;
import com.spring.blog_application.service.PostService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import static com.spring.blog_application.constants.BlogConstants.*;

@Controller
@RequestMapping("/comments")
public class CommentController {

    private final CommentService commentService;
    private final PostService postService;

    public CommentController(CommentService commentService,PostService postService) {
        this.commentService = commentService;
        this.postService = postService;
    }

    @GetMapping("/edit")
    public String editCommentForm(@RequestParam("id") Long commentId, Model model) {
        Comment comment = commentService.findById(commentId);
        String loggedInUser = SecurityContextHolder.getContext().getAuthentication().getName();
        String postAuthor = comment.getPost().getAuthor();
        boolean isAdmin = SecurityContextHolder.getContext().getAuthentication().getAuthorities().
                toString().contains(ROLE_ADMIN);

        if (!loggedInUser.equals(postAuthor) && !isAdmin) {
            return REDIRECT_ACCESS_DENIED;
        }

        model.addAttribute("comment", comment);

        return VIEW_EDIT_COMMENT;
    }

    @PostMapping("/update")
    public String updateComment(@RequestParam("id") Long commentId,
                                @Valid @ModelAttribute("comment") Comment comment,
                                BindingResult result) {
        Comment existingComment = commentService.findById(commentId);
        String loggedInUser = SecurityContextHolder.getContext().getAuthentication().getName();
        String postAuthor = existingComment.getPost().getAuthor();
        boolean isAdmin = SecurityContextHolder.getContext().getAuthentication().getAuthorities().
                toString().contains(ROLE_ADMIN);

        if (!loggedInUser.equals(postAuthor) && !isAdmin) {
            return REDIRECT_ACCESS_DENIED;
        }

        if (result.hasErrors()) {
            comment.setPost(existingComment.getPost());

            return VIEW_EDIT_COMMENT;
        }

        existingComment.setCommenterName(comment.getCommenterName());
        existingComment.setCommenterEmail(comment.getCommenterEmail());
        existingComment.setCommentContent(comment.getCommentContent());

        commentService.saveComment(existingComment);

        return REDIRECT_POST_DETAIL_PREFIX + existingComment.getPost().getPostId();
    }

    @PostMapping("/delete/{commentId}")
    public String deleteComment(@PathVariable Long commentId, RedirectAttributes redirectAttributes) {
        Comment comment = commentService.findById(commentId);
        String loggedInUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        String postAuthor = comment.getPost().getAuthor();
        boolean isAdmin = SecurityContextHolder.getContext().getAuthentication().getAuthorities().
                toString().contains(ROLE_ADMIN);

        if (!loggedInUsername.equals(postAuthor) && !isAdmin) {
            redirectAttributes.addFlashAttribute("error",
                    "You are not allowed to delete this comment.");

            return REDIRECT_HOME;
        }

        commentService.deleteById(commentId);

        return REDIRECT_POST_DETAIL_PREFIX + comment.getPost().getPostId();
    }

    @PostMapping("/posts/{id}/comment")
    public String addComment(@PathVariable Long id,
                             @ModelAttribute("comment") Comment comment) {
        Post post = postService.getPostById(id);
        comment.setPost(post);
        commentService.saveComment(comment);

        return REDIRECT_POST_DETAIL_PREFIX + id;
    }
}