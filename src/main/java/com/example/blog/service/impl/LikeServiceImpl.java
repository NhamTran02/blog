package com.example.blog.service.impl;

import com.example.blog.exception.BlogApiException;
import com.example.blog.exception.ResourceNotFoundException;
import com.example.blog.model.Like;
import com.example.blog.model.Post;
import com.example.blog.model.User;
import com.example.blog.repository.LikeRepository;
import com.example.blog.repository.PostRepository;
import com.example.blog.repository.UserRepository;
import com.example.blog.service.LikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {

    private final LikeRepository likeRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    @Transactional
    public void likePost(Long postId) {
        User currentUser = getCurrentUser();
        Post post = getPost(postId);

        if (likeRepository.existsByUserAndPost(currentUser, post)) {
            throw new BlogApiException(HttpStatus.BAD_REQUEST, "You have already liked this post");
        }

        Like like = Like.builder()
                .user(currentUser)
                .post(post)
                .build();

        likeRepository.save(like);
    }

    @Transactional
    public void unlikePost(Long postId) {
        User currentUser = getCurrentUser();
        Post post = getPost(postId);

        Like like = likeRepository.findByUserAndPost(currentUser, post)
                .orElseThrow(() -> new BlogApiException(HttpStatus.BAD_REQUEST, "You haven't liked this post"));

        likeRepository.delete(like);
    }

    private Post getPost(Long postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "id", postId));
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new BlogApiException(HttpStatus.UNAUTHORIZED, "User not found"));
    }
}