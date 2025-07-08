package com.sasikala.blog_application.controller;

import com.sasikala.blog_application.dao.TagRepository;
import com.sasikala.blog_application.dto.PostDto;
import com.sasikala.blog_application.mapper.PostMapper;
import com.sasikala.blog_application.model.Post;
import com.sasikala.blog_application.service.PostService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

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

    @GetMapping("/all")
    public String getAllPosts(Model model) {
        List<PostDto> posts = postService.getAllPosts();
        model.addAttribute("posts", posts);
        return "view_all_posts";
    }

    @GetMapping("/{id}")
    public String viewPost(@PathVariable Long id, Model model) {
        Optional<PostDto> optionalPost = postService.getById(id);
        if (optionalPost.isPresent()) {
            model.addAttribute("post", optionalPost.get());
            return "view_post";
        } else {
            return "redirect:/posts/all";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditPostForm(@PathVariable("id") Long postId, Model model) {
        Post post = postService.getPostById(postId);
        PostDto postDto = PostMapper.toDto(post);
        model.addAttribute("postDto", postDto);
        model.addAttribute("allTags", tagRepository.findAll());
        return "create_post";
    }

    @PostMapping("/update")
    public String updatePost(@ModelAttribute("postDto") PostDto postDto, RedirectAttributes redirectAttributes) {
        postService.updatePost(postDto);
        redirectAttributes.addFlashAttribute("successMessage", "Post updated successfully!");
        return "redirect:/posts/" + postDto.getPostId();
    }
}