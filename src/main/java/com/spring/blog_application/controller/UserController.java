package com.spring.blog_application.controller;

import com.spring.blog_application.dao.UserRepository;
import com.spring.blog_application.model.User;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import static com.spring.blog_application.constants.BlogConstants.*;

@Controller
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String loginPage() {
        return VIEW_LOGIN;
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        return VIEW_REGISTER;
    }

    @PostMapping("/register")
    public String processRegistration(@ModelAttribute("user") @Valid User user,
                                      BindingResult result,
                                      Model model) {
        if (result.hasErrors()) {
            return VIEW_REGISTER;
        }

        if (userRepository.findByUserName(user.getUserName()).isPresent()) {
            model.addAttribute("error", "Username already exists!");

            return VIEW_REGISTER;
        }

        user.setRole(ROLE_AUTHOR);
        user.setUserPassword(passwordEncoder.encode(user.getUserPassword()));
        userRepository.save(user);

        return "redirect:/login?registered";
    }
}