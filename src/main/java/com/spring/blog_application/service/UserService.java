package com.spring.blog_application.service;

import com.spring.blog_application.model.User;
import java.util.List;

public interface UserService {

    User getUserByUsername(String username);

    List<User> getAllAuthors();
}