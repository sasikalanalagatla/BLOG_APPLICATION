package com.sasikala.blog_application.service.impl;

import com.sasikala.blog_application.dao.PostRepository;
import com.sasikala.blog_application.dao.TagRepository;
import com.sasikala.blog_application.exception.NotFoundException;
import com.sasikala.blog_application.model.Post;
import com.sasikala.blog_application.model.Tag;
import com.sasikala.blog_application.service.PostService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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

    public void savePostWithTags(Post post, String tagInput) {
        List<Tag> tags = parseTags(tagInput);
        post.setTags(tags);
        post.setPostPublishedAt(LocalDateTime.now());
        postRepository.save(post);
    }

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

        List<Tag> tags = parseTags(tagInput);
        existingPost.setTags(tags);

        postRepository.save(existingPost);
    }

    @Override
    public List<Post> getAllPosts() {
        return postRepository.findAll();
    }

    public Post getPostById(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Post not found"));
    }

    @Override
    public void deletePost(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Post not found"));
        postRepository.delete(post);
    }

    @Override
    public List<Post> fullTextSearch(String query) {
        List<Post> matchedPosts = new ArrayList<>();
        String lowerCaseQuery = query.toLowerCase();

        List<Post> allPosts = postRepository.findAll();

        for (Post post : allPosts) {
            boolean matches = false;

            if (post.getPostTitle() != null && post.getPostTitle().toLowerCase().contains(lowerCaseQuery)) {
                matches = true;
            } else if (post.getPostContent() != null && post.getPostContent().toLowerCase().contains(lowerCaseQuery)) {
                matches = true;
            } else if (post.getAuthor() != null && post.getAuthor().toLowerCase().contains(lowerCaseQuery)) {
                matches = true;
            } else if (post.getTags() != null) {
                for (Tag tag : post.getTags()) {
                    if (tag.getTagName() != null && tag.getTagName().toLowerCase().contains(lowerCaseQuery)) {
                        matches = true;
                        break;
                    }
                }
            }

            if (matches) {
                matchedPosts.add(post);
            }
        }

        return matchedPosts;
    }

    @Override
    public List<Post> getPagedPostsSortedByDate(int page, int size, String sortDirection) {
        Sort sort = Sort.by("postPublishedAt");
        sort = "asc".equalsIgnoreCase(sortDirection) ? sort.ascending() : sort.descending();
        Page<Post> postPage = postRepository.findAll(PageRequest.of(page, size, sort));
        return postPage.getContent();
    }

    @Override
    public String getCommaSeparatedTagsForPost(Long postId) {
        Post post = getPostById(postId);
        StringBuilder tagString = new StringBuilder();

        for (Tag tag : post.getTags()) {
            if (tagString.length() > 0) {
                tagString.append(",");
            }
            tagString.append(tag.getTagName());
        }

        return tagString.toString();
    }

    public List<Post> sortPostsManually(List<Post> posts, String sort) {
        for (int i = 0; i < posts.size() - 1; i++) {
            for (int j = i + 1; j < posts.size(); j++) {
                LocalDateTime t1 = posts.get(i).getPostPublishedAt();
                LocalDateTime t2 = posts.get(j).getPostPublishedAt();

                boolean shouldSwap = "asc".equalsIgnoreCase(sort) ? t1.isAfter(t2) : t1.isBefore(t2);
                if (shouldSwap) {
                    Post temp = posts.get(i);
                    posts.set(i, posts.get(j));
                    posts.set(j, temp);
                }
            }
        }
        return posts;
    }
}
