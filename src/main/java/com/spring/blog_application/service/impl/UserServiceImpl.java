package com.spring.blog_application.service.impl;

import com.spring.blog_application.dao.UserRepository;
import com.spring.blog_application.model.User;
import com.spring.blog_application.service.UserService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.spring.blog_application.constants.BlogConstants.ROLE_AUTHOR;
import static com.spring.blog_application.constants.BlogConstants.USER_NOT_FOUND;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User getUserByUsername(String username) {
        return userRepository.findByUserName(username)
                .orElseThrow(() -> new UsernameNotFoundException(USER_NOT_FOUND+ username));
    }

    @Override
    public List<User> getAllAuthors() {
        return userRepository.findByRole(ROLE_AUTHOR);
    }
}