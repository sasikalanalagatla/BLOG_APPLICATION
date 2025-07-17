package com.spring.blog_application.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class WebSecurityConfig {

    @Bean
    public static PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/comments/posts/*/comment", "/logout")
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers( "/register", "/login").permitAll()
                        .requestMatchers("/", "/posts/{id}").permitAll()
                        .requestMatchers("/comments/posts/*/comment").permitAll()                        .requestMatchers("/posts/create", "/posts/edit/**", "/posts/delete/**",
                                "/posts/save", "/posts/update")
                        .hasAnyRole("AUTHOR", "ADMIN")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/")
                        .permitAll()
                )
                .exceptionHandling(handling -> handling
                        .accessDeniedPage("/access-denied")
                );

        return http.build();
    }

    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurity(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/api/**")
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/posts/**","/api/comments/**","/api/users/**").permitAll()
                        .requestMatchers( "/api/users/register").permitAll()
                        .requestMatchers("/api/posts/", "/api/posts/{id}").permitAll()
                        .requestMatchers("/api/comments/{postId}").permitAll()
                        .requestMatchers("/api/posts/create", "/api/posts/edit/**", "/api/posts/delete/**")
                        .hasAnyRole("AUTHOR", "ADMIN")
                        .anyRequest().authenticated()
                )
                .httpBasic(httpBasic -> {});

        return http.build();
    }
}