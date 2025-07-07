package com.sasikala.blog_application.dao;

import com.sasikala.blog_application.model.Post;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post,Long> {
    boolean existsByPostTitle(String postTitle);
}
