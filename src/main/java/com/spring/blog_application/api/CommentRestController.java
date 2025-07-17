package com.spring.blog_application.api;

import com.spring.blog_application.model.Comment;
import com.spring.blog_application.model.Post;
import com.spring.blog_application.service.CommentService;
import com.spring.blog_application.service.PostService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/comments")
public class CommentRestController {

    private final PostService postService;
    private final CommentService commentService;

    public CommentRestController(PostService postService, CommentService commentService) {
        this.postService = postService;
        this.commentService = commentService;
    }

    @PostMapping("/{postId}")
    public ResponseEntity<Comment> addCommentToPost(@PathVariable Long postId,
                                                    @RequestBody Comment comment) {
        Post post = postService.getPostById(postId);
        comment.setPost(post);
        commentService.saveComment(comment);
        return ResponseEntity.status(HttpStatus.CREATED).body(comment);
    }

    @PutMapping("/edit/{id}")
    public ResponseEntity<Object> updateComment(@PathVariable("id") Long commentId,
                                           @RequestBody Comment updatedComment,
                                           Principal principal) {
        Comment existingComment = commentService.findById(commentId);
        if (existingComment == null) {
            return ResponseEntity.status(404).body("Comment not found");
        }

        Post post = existingComment.getPost();
        if (!post.getAuthor().equals(principal.getName())) {
            return ResponseEntity.status(403).body("Access denied: Not your post");
        }

        existingComment.setCommenterName(updatedComment.getCommenterName());
        existingComment.setCommenterEmail(updatedComment.getCommenterEmail());
        existingComment.setCommentContent(updatedComment.getCommentContent());

        commentService.saveComment(existingComment);

        return ResponseEntity.ok(existingComment);
    }

    @DeleteMapping("/delete/{commentId}")
    public ResponseEntity<String> deleteComment(@PathVariable Long commentId, Principal principal) {
        Comment comment = commentService.findById(commentId);
        if (comment == null) {
            return ResponseEntity.status(404).body("Comment not found");
        }

        Post post = comment.getPost();
        if (!post.getAuthor().equals(principal.getName())) {
            return ResponseEntity.status(403).body("Access denied: Not your post");
        }

        commentService.deleteById(commentId);
        return ResponseEntity.ok("Comment deleted successfully");
    }
}