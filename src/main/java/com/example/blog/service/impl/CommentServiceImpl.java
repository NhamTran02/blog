package com.example.blog.service.impl;

import com.example.blog.dto.comment.CommentRequest;
import com.example.blog.dto.comment.CommentResponse;
import com.example.blog.exception.BlogApiException;
import com.example.blog.exception.ResourceNotFoundException;
import com.example.blog.model.Comment;
import com.example.blog.model.Post;
import com.example.blog.model.User;
import com.example.blog.repository.CommentRepository;
import com.example.blog.repository.PostRepository;
import com.example.blog.repository.UserRepository;
import com.example.blog.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<CommentResponse> getCommentsByPost(Long postId, Pageable pageable) {
        Post post = getPost(postId);
        User currentUser = getCurrentUser();

        return commentRepository.findByPost(post, pageable)
                .map(comment -> mapToCommentResponse(comment, currentUser));
    }

    @Transactional
    public CommentResponse createComment(Long postId, CommentRequest commentRequest) {
        Post post = getPost(postId);
        User currentUser = getCurrentUser();

        Comment comment = Comment.builder()
                .content(commentRequest.getContent())
                .post(post)
                .createdBy(currentUser)
                .build();

        Comment savedComment = commentRepository.save(comment);
        return mapToCommentResponse(savedComment, currentUser);
    }

    @Transactional
    public CommentResponse updateComment(Long postId, Long commentId, CommentRequest commentRequest) {
        Comment comment = getComment(commentId);
        validateCommentPostMatch(comment, postId);
        validateCommentOwnership(comment);

        comment.setContent(commentRequest.getContent());
        Comment updatedComment = commentRepository.save(comment);
        return mapToCommentResponse(updatedComment, getCurrentUser());
    }

    @Transactional
    public void deleteComment(Long postId, Long commentId) {
        Comment comment = getComment(commentId);
        validateCommentPostMatch(comment, postId);
        validateCommentOwnership(comment);

        commentRepository.delete(comment);
    }

    private Post getPost(Long postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "id", postId));
    }

    private Comment getComment(Long commentId) {
        return commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", commentId));
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new BlogApiException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private void validateCommentPostMatch(Comment comment, Long postId) {
        if (!comment.getPost().getId().equals(postId)) {
            throw new BlogApiException(HttpStatus.BAD_REQUEST, "Comment does not belong to post");
        }
    }

    private void validateCommentOwnership(Comment comment) {
        User currentUser = getCurrentUser();
        boolean isOwner=comment.getCreatedBy().equals(currentUser);
        boolean isAdmin = currentUser.getRole().name().equalsIgnoreCase("ADMIN");
        if (!isOwner && !isAdmin) {
            throw new BlogApiException(HttpStatus.FORBIDDEN, "You can only update or delete your own posts unless you are an admin");
        }
    }

    private CommentResponse mapToCommentResponse(Comment comment, User currentUser) {
        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .createdAt(comment.getCreatedAt())
                .username(comment.getCreatedBy().getUsername())
                .postId(comment.getPost().getId())
                .isEditable(comment.getCreatedBy().equals(currentUser))
                .build();
    }
}