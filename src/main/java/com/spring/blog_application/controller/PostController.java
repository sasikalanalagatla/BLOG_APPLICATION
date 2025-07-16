package com.spring.blog_application.controller;

import com.spring.blog_application.model.Comment;
import com.spring.blog_application.model.Post;
import com.spring.blog_application.service.CommentService;
import com.spring.blog_application.service.PostService;
import com.spring.blog_application.service.TagService;
import com.spring.blog_application.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

import static com.spring.blog_application.constants.BlogConstants.*;

@Controller
public class PostController {

    private final PostService postService;
    private final TagService tagService;
    private final CommentService commentService;
    private final UserService userService;

    public PostController(PostService postService,
                          TagService tagService,
                          CommentService commentService,
                          UserService userService) {
        this.postService = postService;
        this.tagService = tagService;
        this.commentService = commentService;
        this.userService = userService;
    }

    @PreAuthorize("hasRole('AUTHOR') or hasRole('ADMIN')")
    @GetMapping("/posts/create")
    public String showCreatePostForm(Model model, Principal principal) {
        model.addAttribute("post", new Post());
        model.addAttribute("allTags", tagService.getAllTags());

        if (isAdmin(principal)) {
            model.addAttribute("allAuthors", userService.getAllAuthors());
        }

        return VIEW_CREATE_POST;
    }

    @PreAuthorize("hasRole('AUTHOR') or hasRole('ADMIN')")
    @PostMapping("/posts/save")
    public String savePost(@ModelAttribute("post") Post post,
                           @RequestParam("tagInput") String tagInput,
                           @RequestParam(value = "authorId", required = false) Long authorId,
                           Principal principal) {
        if (isAdmin(principal) && authorId != null) {
            postService.savePostAsAdmin(post, authorId, tagInput);
        } else {
            postService.savePostWithTags(post, tagInput, principal.getName());
        }

        return REDIRECT_ALL_POSTS;
    }

    @PreAuthorize("hasRole('AUTHOR') or hasRole('ADMIN')")
    @PostMapping("/posts/update")
    public String updatePost(@ModelAttribute("post") Post updatedPost,
                             @RequestParam("tagInput") String tagInput,
                             @RequestParam(value = "authorId", required = false) Long authorId,
                             Principal principal) {
        Post existingPost = postService.getPostById(updatedPost.getPostId());

        updatedPost.setPostPublishedAt(existingPost.getPostPublishedAt());
        updatedPost.setAuthor(existingPost.getAuthor());

        if (isAdmin(principal)) {
            postService.updatePostWithTagsAsAdmin(updatedPost, tagInput, authorId);
        } else {
            postService.updatePostWithTags(updatedPost, tagInput);
        }

        return REDIRECT_ALL_POSTS;
    }

    @PreAuthorize("hasRole('AUTHOR') or hasRole('ADMIN')")
    @GetMapping("/posts/edit/{id}")
    public String showEditPostForm(@PathVariable Long id, Model model, Principal principal) {
        Post post = postService.getPostById(id);

        if (!isAdmin(principal) && !principal.getName().equals(post.getAuthor())) {
            throw new AccessDeniedException("Unauthorized access");
        }

        model.addAttribute("post", post);
        model.addAttribute("allTags", tagService.getAllTags());
        model.addAttribute("tagInput", postService.getCommaSeparatedTagsForPost(id));

        if (isAdmin(principal)) {
            model.addAttribute("allAuthors", userService.getAllAuthors());
        }

        return VIEW_EDIT_POST;
    }

    @PreAuthorize("hasRole('AUTHOR') or hasRole('ADMIN')")
    @GetMapping("/posts/delete/{id}")
    public String deletePost(@PathVariable Long id, Principal principal) {
        Post post = postService.getPostById(id);

        if (!isAdmin(principal) && !principal.getName().equals(post.getAuthor())) {
            throw new AccessDeniedException("Unauthorized delete access");
        }

        postService.deletePost(id);

        return REDIRECT_ALL_POSTS;
    }

    @GetMapping("/posts/{id}")
    public String viewPostDetails(@PathVariable Long id, Model model, Principal principal) {
        Post post = postService.getPostById(id);
        List<Comment> comments = commentService.getCommentsForPost(id);

        model.addAttribute("post", post);
        model.addAttribute("comment", new Comment());
        model.addAttribute("comments", comments);

        if (principal != null) {
            String loggedInUsername = principal.getName();
            boolean isAdmin = userService.getUserByUsername(loggedInUsername).getRole().equals("ROLE_ADMIN");
            boolean isPostAuthor = post.getAuthor().equals(loggedInUsername);

            model.addAttribute("canModerateComments", isAdmin || isPostAuthor);
        } else {
            model.addAttribute("canModerateComments", false);
        }

        return VIEW_POST;
    }

    @PostMapping("/posts/{id}/comment")
    public String addComment(@PathVariable Long id,
                             @ModelAttribute("comment") Comment comment) {
        Post post = postService.getPostById(id);
        comment.setPost(post);
        commentService.saveComment(comment);

        return REDIRECT_POST_DETAIL_PREFIX + id;
    }

    @GetMapping("/")
    public String showAllPosts(@RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               @RequestParam(defaultValue = "desc") String sort,
                               @RequestParam(required = false) String query,
                               @RequestParam(required = false) List<String> authors,
                               @RequestParam(required = false) List<String> tags,
                               @RequestParam(defaultValue = "false") boolean queryOnly,
                               Model model) {
        if (queryOnly) {
            authors = null;
            tags = null;
            sort = "desc";
        }

        Sort.Direction direction = sort.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, "postPublishedAt"));
        Page<Post> postPage = postService.searchPostsByQueryAuthorsAndTags(query, authors, tags, pageable);

        model.addAttribute("posts", postPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", postPage.getTotalPages());
        model.addAttribute("query", query);
        model.addAttribute("sort", sort);
        model.addAttribute("selectedAuthors", authors);
        model.addAttribute("selectedTags", tags);
        model.addAttribute("allAuthors", postService.getAllAuthors());
        model.addAttribute("allTags", tagService.getAllTags());

        return VIEW_ALL_POSTS;
    }

    private boolean isAdmin(Principal principal) {
        return principal != null &&
                userService.getUserByUsername(principal.getName()).getRole().equals(ROLE_ADMIN);
    }
}