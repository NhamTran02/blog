package com.example.blog.controller;

import com.example.blog.service.LikeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/posts/{postId}/likes")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Likes", description = "Like management APIs")
@io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Bad request - Invalid input"),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing token"),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden - Not enough permissions"),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Not found - Post does not exist")
})
public class LikeController {

    private final LikeService likeService;

    @PostMapping
    @Operation(
        summary = "Like a post",
        description = "Add a like to a specific post",
        parameters = {
            @io.swagger.v3.oas.annotations.Parameter(name = "postId", description = "ID of the post to like", required = true)
        },
        responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "204",
                description = "Post liked successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "409",
                description = "Conflict - Post already liked by the user"
            )
        }
    )
    public ResponseEntity<Void> likePost(@PathVariable Long postId) {
        likeService.likePost(postId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping
    @Operation(
        summary = "Unlike a post",
        description = "Remove a like from a specific post",
        parameters = {
            @io.swagger.v3.oas.annotations.Parameter(name = "postId", description = "ID of the post to unlike", required = true)
        },
        responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "204",
                description = "Post unliked successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "404",
                description = "Not found - Like does not exist"
            )
        }
    )
    public ResponseEntity<Void> unlikePost(@PathVariable Long postId) {
        likeService.unlikePost(postId);
        return ResponseEntity.ok().build();
    }
}