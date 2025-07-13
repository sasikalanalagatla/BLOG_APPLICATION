package com.sasikala.blog_application.service.impl;

import com.sasikala.blog_application.dao.PostRepository;
import com.sasikala.blog_application.dao.TagRepository;
import com.sasikala.blog_application.exception.NotFoundException;
import com.sasikala.blog_application.model.Post;
import com.sasikala.blog_application.model.Tag;
import com.sasikala.blog_application.service.PostService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final TagRepository tagRepository;

    public PostServiceImpl(PostRepository postRepository, TagRepository tagRepository) {
        this.postRepository = postRepository;
        this.tagRepository = tagRepository;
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

    @Override
    public void savePostWithTags(Post post, String tagInput) {
        post.setTags(parseTags(tagInput));
        post.setPostPublishedAt(LocalDateTime.now());
        postRepository.save(post);
    }

    @Override
    public void updatePostWithTags(Post post, String tagInput) {
        Post existingPost = postRepository.findById(post.getPostId())
                .orElseThrow(() -> new NotFoundException("Post not found"));

        existingPost.setPostTitle(post.getPostTitle());
        existingPost.setPostContent(post.getPostContent());
        existingPost.setPostExcerpt(post.getPostExcerpt());
        existingPost.setAuthor(post.getAuthor());

        if (post.isPostIsPublished() && !existingPost.isPostIsPublished()) {
            existingPost.setPostIsPublished(true);
            existingPost.setPostPublishedAt(LocalDateTime.now());
        }

        existingPost.setTags(parseTags(tagInput));
        postRepository.save(existingPost);
    }

    @Override
    public void deletePost(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Post not found"));
        postRepository.delete(post);
    }

    @Override
    public Post getPostById(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Post not found"));
    }

    @Override
    public Page<Post> getAllPosts(Pageable pageable) {
        return postRepository.findAll(pageable);
    }

    @Override
    public Page<Post> searchPosts(String query, Pageable pageable) {
        return postRepository.searchWithPagination(query, pageable);
    }

    @Override
    public String getCommaSeparatedTagsForPost(Long postId) {
        Post post = getPostById(postId);
        return String.join(",", post.getTags().stream().map(Tag::getTagName).toList());
    }

    @Override
    public Page<Post> searchPostsByQueryAndAuthors(String query, List<String> authors, Pageable pageable) {
        if (query != null && !query.isEmpty() && authors != null && !authors.isEmpty()) {
            return postRepository.findByTitleOrContentContainingAndAuthorIn(query, authors, pageable);
        } else if (query != null && !query.isEmpty()) {
            return postRepository.searchWithPagination(query, pageable);
        } else {
            return postRepository.findByAuthorIn(authors, pageable);
        }
    }

    @Override
    public List<String> getAllAuthors() {
        return postRepository.findDistinctAuthors();
    }

    @Override
    public Page<Post> searchPostsByQueryAuthorsAndTags(String query, List<String> authors, List<String> tags, Pageable pageable) {
        if ((query != null && !query.isBlank()) ||
                (authors != null && !authors.isEmpty()) ||
                (tags != null && !tags.isEmpty())) {
            return postRepository.searchWithFilters(query, authors, tags, pageable);
        }
        return postRepository.findAll(pageable);
    }


}