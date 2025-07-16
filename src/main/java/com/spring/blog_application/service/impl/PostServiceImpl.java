package com.spring.blog_application.service.impl;

import com.spring.blog_application.dao.PostRepository;
import com.spring.blog_application.dao.TagRepository;
import com.spring.blog_application.dao.UserRepository;
import com.spring.blog_application.exception.NotFoundException;
import com.spring.blog_application.model.Post;
import com.spring.blog_application.model.Tag;
import com.spring.blog_application.model.User;
import com.spring.blog_application.service.PostService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.spring.blog_application.constants.BlogConstants.AUTHOR_NOT_FOUND;
import static com.spring.blog_application.constants.BlogConstants.POST_NOT_FOUND;

@Service
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final TagRepository tagRepository;
    private final UserRepository userRepository;

    public PostServiceImpl(PostRepository postRepository,
                           TagRepository tagRepository,
                           UserRepository userRepository) {
        this.postRepository = postRepository;
        this.tagRepository = tagRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void savePostWithTags(Post post, String tagInput, String username) {
        User author = userRepository.findByUserName(username)
                .orElseThrow(() -> new NotFoundException("Author not found"));
        post.setAuthor(username);
        post.setTags(parseTags(tagInput));
        post.setPostPublishedAt(LocalDateTime.now());
        postRepository.save(post);
    }

    @Override
    public void savePostAsAdmin(Post post, Long authorId, String tagInput) {
        String username = userRepository.findById(authorId)
                .map(User::getUserName)
                .orElseThrow(() -> new NotFoundException(AUTHOR_NOT_FOUND));

        post.setAuthor(username);
        post.setTags(parseTags(tagInput));
        post.setPostPublishedAt(LocalDateTime.now());
        postRepository.save(post);
    }

    @Override
    public void updatePostWithTags(Post post, String tagInput) {
        Post existingPost = postRepository.findById(post.getPostId())
                .orElseThrow(() -> new NotFoundException(POST_NOT_FOUND));

        existingPost.setPostTitle(post.getPostTitle());
        existingPost.setPostContent(post.getPostContent());
        existingPost.setPostExcerpt(post.getPostExcerpt());

        if (post.isPostIsPublished() && !existingPost.isPostIsPublished()) {
            existingPost.setPostIsPublished(true);
            existingPost.setPostPublishedAt(LocalDateTime.now());
        }

        existingPost.setTags(parseTags(tagInput));
        postRepository.save(existingPost);
    }

    @Override
    public void updatePostWithTagsAsAdmin(Post post, String tagInput, Long authorId) {
        Post existingPost = postRepository.findById(post.getPostId())
                .orElseThrow(() -> new NotFoundException(POST_NOT_FOUND));

        existingPost.setPostTitle(post.getPostTitle());
        existingPost.setPostContent(post.getPostContent());
        existingPost.setPostExcerpt(post.getPostExcerpt());
        existingPost.setPostIsPublished(post.isPostIsPublished());
        existingPost.setPostPublishedAt(post.getPostPublishedAt());

        if (authorId != null) {
            String username = userRepository.findById(authorId)
                    .map(User::getUserName)
                    .orElseThrow(() -> new NotFoundException(AUTHOR_NOT_FOUND));
            existingPost.setAuthor(username);
        }

        existingPost.setTags(parseTags(tagInput));
        postRepository.save(existingPost);
    }

    @Override
    public void deletePost(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(POST_NOT_FOUND));
        postRepository.delete(post);
    }

    @Override
    public Post getPostById(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(POST_NOT_FOUND));
    }

    @Override
    public String getCommaSeparatedTagsForPost(Long postId) {
        Post post = getPostById(postId);
        List<Tag> tags = post.getTags();

        StringBuilder sb = new StringBuilder();
        for (Tag tag : tags) {
            sb.append(tag.getTagName()).append(",");
        }

        if (!tags.isEmpty()) {
            sb.setLength(sb.length() - 1);
        }

        return sb.toString();
    }

    @Override
    public List<String> getAllAuthors() {
        return postRepository.findDistinctAuthorUsernames();
    }

    @Override
    public Page<Post> searchPostsByQueryAuthorsAndTags(String query, List<String> authors,
                                                       List<String> tags, Pageable pageable) {
        if ((query != null && !query.isBlank()) ||
                (authors != null && !authors.isEmpty()) ||
                (tags != null && !tags.isEmpty())) {
            return postRepository.searchWithFilters(query, authors, tags, pageable);
        }
        return postRepository.findAll(pageable);
    }

    private List<Tag> parseTags(String tagInput) {
        List<Tag> tags = new ArrayList<>();
        if (tagInput != null && !tagInput.trim().isEmpty()) {
            String[] tagNames = tagInput.split(",");
            for (String name : tagNames) {
                String tagName = name.trim().toLowerCase();
                if (!tagName.isEmpty()) {
                    Tag tag = tagRepository.findByTagName(tagName)
                            .orElseGet(() -> tagRepository.save(new Tag(tagName)));
                    tags.add(tag);
                }
            }
        }
        return tags;
    }
}