package com.sasikala.blog_application.controller;

import com.sasikala.blog_application.dao.TagRepository;
import com.sasikala.blog_application.dto.PostDto;
import com.sasikala.blog_application.service.PostService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/posts")
public class PostController {

    private final TagRepository tagRepository;
    private final PostService postService;

    public PostController(TagRepository tagRepository, PostService postService) {
        this.tagRepository = tagRepository;
        this.postService = postService;
    }

    @GetMapping("/new")
    public String createPostForm(Model model, @RequestParam(value = "success", required = false) String success) {
        model.addAttribute("postDto", new PostDto());
        model.addAttribute("allTags", tagRepository.findAll());
        if (success != null) {
            model.addAttribute("successMessage", "Post created successfully!");
        }
        return "create_post";
    }

    @PostMapping("/save")
    public String savePost(@ModelAttribute("postDto") PostDto postDto) {
        postService.savePost(postDto);
        return "redirect:/posts/new?success";
    }
}