package com.example.blog.service;

import com.example.blog.dto.post.PostRequest;
import com.example.blog.dto.post.PostResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PostService {
    Page<PostResponse> getAllPosts(Pageable pageable);
    Page<PostResponse> searchPosts(String keyword, Pageable pageable);
    PostResponse getPostById(Long id);
    PostResponse createPost(PostRequest postRequest);
    PostResponse updatePost(Long id, PostRequest postRequest);
    void deletePost(Long id);
}
