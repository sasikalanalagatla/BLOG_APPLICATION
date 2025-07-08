package com.sasikala.blog_application.service.impl;

import com.sasikala.blog_application.dao.PostRepository;
import com.sasikala.blog_application.dao.TagRepository;
import com.sasikala.blog_application.dto.PostDto;
import com.sasikala.blog_application.exception.AlreadyExistException;
import com.sasikala.blog_application.exception.NotFoundException;
import com.sasikala.blog_application.mapper.PostMapper;
import com.sasikala.blog_application.model.Post;
import com.sasikala.blog_application.model.Tag;
import com.sasikala.blog_application.service.PostService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final TagRepository tagRepository;

    public PostServiceImpl(PostRepository postRepository, TagRepository tagRepository) {
        this.postRepository = postRepository;
        this.tagRepository = tagRepository;
    }

    @Override
    public void savePost(PostDto postDto) {
        if (postRepository.existsByPostTitle(postDto.getPostTitle())) {
            throw new AlreadyExistException("Post title already exists: " + postDto.getPostTitle());
        }

        List<Tag> tags = new ArrayList<>();
        List<String> tagNames = postDto.getTags();

        if (tagNames != null) {
            for (String tagName : tagNames) {
                Optional<Tag> optionalTag = tagRepository.findByTagName(tagName);
                if (optionalTag.isPresent()) {
                    tags.add(optionalTag.get());
                }
            }
        }

        Post post = PostMapper.toEntity(postDto, tags);
        postRepository.save(post);
    }

    @Override
    public List<PostDto> getAllPosts() {
        List<PostDto> postDtoList = new ArrayList<>();
        List<Post> postList = postRepository.findAll();

        for (Post post : postList) {
            PostDto dto = PostMapper.toDto(post);
            postDtoList.add(dto);
        }

        return postDtoList;
    }

    @Override
    public Optional<PostDto> getById(Long id) {
        Optional<Post> optionalPost = postRepository.findById(id);

        if (optionalPost.isPresent()) {
            PostDto dto = PostMapper.toDto(optionalPost.get());
            return Optional.of(dto);
        } else {
            return Optional.empty();
        }
    }

    @Override
    public Post getPostById(Long id) {
        return postRepository.findById(id).orElseThrow(() -> new NotFoundException("Post not found"));
    }

    @Override
    public void updatePost(PostDto postDto) {
        Post existingPost = postRepository.findById(postDto.getPostId())
                .orElseThrow(() -> new NotFoundException("Post not found"));

        List<String> tagNames = postDto.getTags();
        List<Tag> tags = (tagNames != null) ? tagRepository.findByTagNameIn(tagNames) : new ArrayList<>();

        Post updatedPost = PostMapper.toEntity(postDto, tags);
        updatedPost.setPostCreatedAt(existingPost.getPostCreatedAt());
        updatedPost.setComments(existingPost.getComments());
        postRepository.save(updatedPost);
    }

}