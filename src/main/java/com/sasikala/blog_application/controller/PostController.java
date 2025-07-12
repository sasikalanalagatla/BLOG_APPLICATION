package com.sasikala.blog_application.controller;

import com.sasikala.blog_application.model.Comment;
import com.sasikala.blog_application.model.Post;
import com.sasikala.blog_application.service.CommentService;
import com.sasikala.blog_application.service.PostService;
import com.sasikala.blog_application.service.TagService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/posts")
public class PostController {

    private final PostService postService;
    private final TagService tagService;
    private final CommentService commentService;

    public PostController(PostService postService,
                          TagService tagService,
                          CommentService commentService) {
        this.postService = postService;
        this.tagService = tagService;
        this.commentService = commentService;
    }

    @GetMapping("/all")
    public String showAllPosts(@RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               @RequestParam(defaultValue = "desc") String sort,
                               Model model) {
        List<Post> posts = postService.getPagedPostsSortedByDate(page, size, sort);
        int totalPages = (int) Math.ceil((double) postService.getAllPosts().size() / size);

        model.addAttribute("posts", posts);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("sort", sort);
        return "view_all_posts";
    }

    @GetMapping("/create")
    public String showCreatePostForm(Model model) {
        model.addAttribute("post", new Post());
        model.addAttribute("allTags", tagService.getAllTags());
        return "create_post";
    }

    @PostMapping("/save")
    public String savePost(@ModelAttribute("post") Post post,
                           @RequestParam("tagInput") String tagInput) {
        postService.savePostWithTags(post, tagInput);
        return "redirect:/posts/all";
    }

    @PostMapping("/update")
    public String updatePost(@ModelAttribute("post") Post post,
                             @RequestParam("tagInput") String tagInput) {
        postService.updatePostWithTags(post, tagInput);
        return "redirect:/posts/all";
    }

    @GetMapping("/edit/{id}")
    public String showEditPostForm(@PathVariable Long id, Model model) {
        Post post = postService.getPostById(id);
        model.addAttribute("post", post);
        model.addAttribute("allTags", tagService.getAllTags());
        model.addAttribute("tagInput", postService.getCommaSeparatedTagsForPost(id));
        return "edit_post";
    }

    @GetMapping("/{id}")
    public String viewPostDetails(@PathVariable Long id, Model model) {
        Post post = postService.getPostById(id);
        List<Comment> comments = commentService.getCommentsForPost(id);

        model.addAttribute("post", post);
        model.addAttribute("comment", new Comment());
        model.addAttribute("comments", comments);
        return "view_post";
    }

    @PostMapping("/{id}/comment")
    public String addComment(@PathVariable Long id, @ModelAttribute("comment") Comment comment) {
        Post post = postService.getPostById(id);
        comment.setPost(post);
        commentService.saveComment(comment);
        return "redirect:/posts/" + id;
    }

    @GetMapping("/delete/{id}")
    public String deletePost(@PathVariable Long id) {
        postService.deletePost(id);
        return "redirect:/posts/all";
    }

    @GetMapping("/search")
    public String searchPosts(@RequestParam String query,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size,
                              @RequestParam(defaultValue = "desc") String sort,
                              Model model) {
        List<Post> allMatchedPosts = postService.fullTextSearch(query);
        List<Post> sortedPosts = postService.sortPostsManually(allMatchedPosts, sort);

        int start = page * size;
        int end = Math.min(start + size, sortedPosts.size());
        List<Post> pagedPosts = sortedPosts.subList(start, end);

        int totalPages = (int) Math.ceil((double) sortedPosts.size() / size);

        model.addAttribute("posts", pagedPosts);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("sort", sort);
        model.addAttribute("query", query);

        return "view_all_posts";
    }
}