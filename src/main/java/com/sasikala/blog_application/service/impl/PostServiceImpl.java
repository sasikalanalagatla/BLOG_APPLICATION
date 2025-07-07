package com.sasikala.blog_application.service.impl;

import com.sasikala.blog_application.dao.PostRepository;
import com.sasikala.blog_application.dao.TagRepository;
import com.sasikala.blog_application.dto.PostDto;
import com.sasikala.blog_application.exception.AlreadyExistException;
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
}