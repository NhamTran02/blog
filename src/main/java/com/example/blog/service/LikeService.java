package com.example.blog.service;

public interface LikeService {
    void likePost(Long postId);
    void unlikePost(Long postId);
}
