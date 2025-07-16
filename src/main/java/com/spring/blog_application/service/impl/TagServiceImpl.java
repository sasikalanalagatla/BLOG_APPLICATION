package com.spring.blog_application.service.impl;

import com.spring.blog_application.dao.TagRepository;
import com.spring.blog_application.model.Tag;
import com.spring.blog_application.service.TagService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TagServiceImpl implements TagService {

    private final TagRepository tagRepository;

    public TagServiceImpl(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    @Override
    public List<Tag> getAllTags() {
        return tagRepository.findAll();
    }
}