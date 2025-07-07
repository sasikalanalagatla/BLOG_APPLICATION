package com.sasikala.blog_application.service.impl;

import com.sasikala.blog_application.dao.TagRepository;
import com.sasikala.blog_application.exception.AlreadyExistException;
import com.sasikala.blog_application.model.Tag;
import com.sasikala.blog_application.service.TagService;
import org.springframework.stereotype.Service;

@Service
public class TagServiceImpl implements TagService {

    private final TagRepository tagRepository;

    public TagServiceImpl(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    @Override
    public String createTag(String tagName) {
        if (tagRepository.existsByTagName(tagName)) {
            throw new AlreadyExistException("Tag Already exist");
        }

        Tag tag = new Tag();
        tag.setTagName(tagName);
        tagRepository.save(tag);

        return "Tag created successfully";
    }
}