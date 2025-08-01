package com.example.blog.service;

import com.example.blog.dto.comment.CommentRequest;
import com.example.blog.dto.comment.CommentResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CommentService {
    Page<CommentResponse> getCommentsByPost(Long postId, Pageable pageable);
    CommentResponse createComment(Long postId, CommentRequest commentRequest);
    CommentResponse updateComment(Long postId, Long commentId, CommentRequest commentRequest);
    void deleteComment(Long postId, Long commentId);
}
