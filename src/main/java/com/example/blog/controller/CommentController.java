package com.example.blog.controller;

import com.example.blog.dto.comment.CommentRequest;
import com.example.blog.dto.comment.CommentResponse;
import com.example.blog.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/posts/{postId}/comments")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Comments", description = "Comment management APIs")
@io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Bad request - Invalid input"),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing token"),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden - Not enough permissions"),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Not found - Post or comment does not exist")
})
public class CommentController {

    private final CommentService commentService;

    @GetMapping
    @Operation(
        summary = "Get all comments for a post",
        description = "Retrieve a paginated list of comments for a specific post",
        parameters = {
            @io.swagger.v3.oas.annotations.Parameter(name = "postId", description = "ID of the post", required = true),
            @io.swagger.v3.oas.annotations.Parameter(name = "page", description = "Page number (0-based)"),
            @io.swagger.v3.oas.annotations.Parameter(name = "size", description = "Number of items per page"),
            @io.swagger.v3.oas.annotations.Parameter(name = "sort", description = "Sort field and direction (e.g. createdAt,desc)")
        },
        responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Successfully retrieved comments",
                content = @io.swagger.v3.oas.annotations.media.Content(
                    mediaType = "application/json",
                    schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = Page.class)
                )
            )
        }
    )
    public ResponseEntity<Page<CommentResponse>> getCommentsByPost(
            @PathVariable Long postId,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(commentService.getCommentsByPost(postId, pageable));
    }

    @PostMapping
    @Operation(
        summary = "Create a new comment",
        description = "Create a new comment for a specific post",
        parameters = {
            @io.swagger.v3.oas.annotations.Parameter(name = "postId", description = "ID of the post", required = true)
        },
        responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "201",
                description = "Comment created successfully",
                content = @io.swagger.v3.oas.annotations.media.Content(
                    mediaType = "application/json",
                    schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = CommentResponse.class)
                )
            )
        }
    )
    public ResponseEntity<CommentResponse> createComment(
            @PathVariable Long postId,
            @Valid @RequestBody CommentRequest commentRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(commentService.createComment(postId, commentRequest));
    }

    @PutMapping("/{commentId}")
    @Operation(
        summary = "Update an existing comment",
        description = "Update a specific comment by its ID",
        parameters = {
            @io.swagger.v3.oas.annotations.Parameter(name = "postId", description = "ID of the post", required = true),
            @io.swagger.v3.oas.annotations.Parameter(name = "commentId", description = "ID of the comment", required = true)
        },
        responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Comment updated successfully",
                content = @io.swagger.v3.oas.annotations.media.Content(
                    mediaType = "application/json",
                    schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = CommentResponse.class)
                )
            )
        }
    )
    public ResponseEntity<CommentResponse> updateComment(
            @PathVariable Long postId,
            @PathVariable Long commentId,
            @Valid @RequestBody CommentRequest commentRequest) {
        return ResponseEntity.ok(commentService.updateComment(postId, commentId, commentRequest));
    }

    @DeleteMapping("/{commentId}")
    @Operation(
        summary = "Delete a comment",
        description = "Delete a specific comment by its ID",
        parameters = {
            @io.swagger.v3.oas.annotations.Parameter(name = "postId", description = "ID of the post", required = true),
            @io.swagger.v3.oas.annotations.Parameter(name = "commentId", description = "ID of the comment", required = true)
        },
        responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "204",
                description = "Comment deleted successfully"
            )
        }
    )
    public ResponseEntity<Void> deleteComment(
            @PathVariable Long postId,
            @PathVariable Long commentId) {
        commentService.deleteComment(postId, commentId);
        return ResponseEntity.noContent().build();
    }
}