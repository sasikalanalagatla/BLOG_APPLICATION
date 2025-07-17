package com.spring.blog_application.api;

import com.spring.blog_application.model.Post;
import com.spring.blog_application.service.PostService;
import com.spring.blog_application.service.TagService;
import com.spring.blog_application.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/posts")
public class PostRestController {
    private final PostService postService;
    private final TagService tagService;
    private final UserService userService;

    public PostRestController(PostService postService,
                              TagService tagService,
                              UserService userService) {
        this.postService = postService;
        this.tagService = tagService;
        this.userService = userService;
    }

    @PostMapping("/create")
    public ResponseEntity<String> createPost(@RequestBody Post post,
                                             @RequestParam String tagInput,
                                             @RequestParam(required = false) Long authorId) {
        try {
            postService.savePostWithTags(post, tagInput, post.getAuthor());
            return ResponseEntity.ok("Post created successfully");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Failed to create post: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Post> getPostById(@PathVariable Long id) {
        Post post = postService.getPostById(id);
        return ResponseEntity.ok(post);
    }

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> getAllPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "desc") String sort,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) List<String> authors,
            @RequestParam(required = false) List<String> tags,
            @RequestParam(defaultValue = "false") boolean queryOnly) {

        if (queryOnly) {
            authors = null;
            tags = null;
            sort = "desc";
        }

        Sort.Direction direction = sort.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, "postPublishedAt"));

        Page<Post> postPage = postService.searchPostsByQueryAuthorsAndTags(query, authors, tags, pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("posts", postPage.getContent());
        response.put("currentPage", postPage.getNumber());
        response.put("totalPages", postPage.getTotalPages());
        response.put("totalItems", postPage.getTotalElements());
        response.put("query", query);
        response.put("sort", sort);
        response.put("selectedAuthors", authors);
        response.put("selectedTags", tags);
        response.put("allAuthors", postService.getAllAuthors());
        response.put("allTags", tagService.getAllTags());

        return ResponseEntity.ok(response);
    }

    @PutMapping("/edit/{id}")
    public ResponseEntity<Object> updatePost(@PathVariable Long id,
                                        @RequestBody Post updatedPost,
                                        @RequestParam String tagInput,
                                        Principal principal) {
        try {
            Post existingPost = postService.getPostById(id);
            String currentUser = principal.getName(); // Logged-in user

            if (!existingPost.getAuthor().equals(currentUser) && !isAdmin(currentUser)) {
                return ResponseEntity.status(403).body("Access Denied: You are not the post owner or admin");
            }

            existingPost.setPostTitle(updatedPost.getPostTitle());
            existingPost.setPostExcerpt(updatedPost.getPostExcerpt());
            existingPost.setPostContent(updatedPost.getPostContent());

            postService.updatePostWithTags(existingPost, tagInput);

            return ResponseEntity.ok(existingPost);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deletePost(@PathVariable Long id, Principal principal) {
        try {
            Post post = postService.getPostById(id);
            String currentUser = principal.getName();

            // Allow only if currentUser is author of post OR has ADMIN role
            if (!post.getAuthor().equals(currentUser) && !isAdmin(currentUser)) {
                return ResponseEntity.status(403).body("Access Denied: You are not the post owner or admin");
            }

            postService.deletePost(id);
            return ResponseEntity.ok("Post deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(404).body("Post not found or access denied: " + e.getMessage());
        }
    }
    private boolean isAdmin(String username) {
        return userService.getUserByUsername(username)
                .getRole().equals("ROLE_ADMIN");
    }
}
