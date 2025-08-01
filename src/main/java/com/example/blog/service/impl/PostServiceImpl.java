package com.example.blog.service.impl;

import com.example.blog.dto.post.PostRequest;
import com.example.blog.dto.post.PostResponse;
import com.example.blog.exception.BlogApiException;
import com.example.blog.exception.ResourceNotFoundException;
import com.example.blog.model.Post;
import com.example.blog.model.User;
import com.example.blog.repository.CommentRepository;
import com.example.blog.repository.LikeRepository;
import com.example.blog.repository.PostRepository;
import com.example.blog.repository.UserRepository;
import com.example.blog.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final LikeRepository likeRepository;
    private final CommentRepository commentRepository;

    @Transactional(readOnly = true)
    public Page<PostResponse> getAllPosts(Pageable pageable) {
        return postRepository.findAll(pageable)
                .map(this::mapToPostResponse);
    }

    @Transactional(readOnly = true)
    public Page<PostResponse> searchPosts(String keyword, Pageable pageable) {
        return postRepository.searchPosts(keyword, pageable)
                .map(this::mapToPostResponse);
    }

    @Transactional(readOnly = true)
    public PostResponse getPostById(Long id) {
        Post post = getPost(id);
        return mapToPostResponse(post);
    }

    @Transactional
    public PostResponse createPost(PostRequest postRequest) {
        User currentUser = getCurrentUser();

        Post post = Post.builder()
                .title(postRequest.getTitle())
                .content(postRequest.getContent())
                .createdBy(currentUser)
                .build();

        Post savedPost = postRepository.save(post);
        return mapToPostResponse(savedPost);
    }

    @Transactional
    public PostResponse updatePost(Long id, PostRequest postRequest) {
        Post post = getPost(id);
        validatePostOwnership(post);

        post.setTitle(postRequest.getTitle());
        post.setContent(postRequest.getContent());

        Post updatedPost = postRepository.save(post);
        return mapToPostResponse(updatedPost);
    }

    @Transactional
    public void deletePost(Long id) {
        Post post = getPost(id);
        validatePostOwnership(post);

        // Delete associated likes and comments first
        likeRepository.deleteByPost(post);
        commentRepository.deleteByPost(post);
        postRepository.delete(post);
    }

    private Post getPost(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "id", id));
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new BlogApiException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private void validatePostOwnership(Post post) {
        User currentUser = getCurrentUser();
        boolean isOwner = post.getCreatedBy().equals(currentUser);
        boolean isAdmin = currentUser.getRole().name().equalsIgnoreCase("ADMIN");

        if (!isOwner && !isAdmin) {
            throw new BlogApiException(HttpStatus.FORBIDDEN, "You can only update or delete your own posts unless you are an admin");
        }
    }


    private PostResponse mapToPostResponse(Post post) {
        User currentUser = getCurrentUser();
        return PostResponse.builder()
                .id(post.getId())
                .title(post.getTitle())
                .content(post.getContent())
                .createdAt(post.getCreatedAt())
                .createdBy(post.getCreatedBy().getUsername())
                .commentsCount((int) commentRepository.countByPost(post))
                .likesCount((int) likeRepository.countByPost(post))
                .likedByCurrentUser(likeRepository.existsByUserAndPost(currentUser, post))
                .build();
    }
}