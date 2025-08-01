package com.example.blog.controller;

import com.example.blog.dto.post.PostRequest;
import com.example.blog.dto.post.PostResponse;
import com.example.blog.service.PostService;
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
@RequestMapping("/v1/posts")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Posts", description = "Post management APIs")
@io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Bad request - Invalid input"),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing token"),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden - Not enough permissions"),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Not found - Post does not exist")
})
public class PostController {

    private final PostService postService;

    @GetMapping
    @Operation(
        summary = "Get all posts with pagination",
        description = "Retrieve a paginated list of all blog posts",
        parameters = {
            @io.swagger.v3.oas.annotations.Parameter(name = "page", description = "Page number (0-based)"),
            @io.swagger.v3.oas.annotations.Parameter(name = "size", description = "Number of items per page"),
            @io.swagger.v3.oas.annotations.Parameter(name = "sort", description = "Sort field and direction (e.g. createdAt,desc)")
        },
        responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Successfully retrieved posts",
                content = @io.swagger.v3.oas.annotations.media.Content(
                    mediaType = "application/json",
                    schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = Page.class)
                )
            )
        }
    )
    public ResponseEntity<Page<PostResponse>> getAllPosts(
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(postService.getAllPosts(pageable));
    }

    @GetMapping("/search")
    @Operation(
        summary = "Search posts by keyword",
        description = "Search posts containing the specified keyword in title or content",
        parameters = {
            @io.swagger.v3.oas.annotations.Parameter(name = "keyword", description = "Search keyword", required = true),
            @io.swagger.v3.oas.annotations.Parameter(name = "page", description = "Page number (0-based)"),
            @io.swagger.v3.oas.annotations.Parameter(name = "size", description = "Number of items per page")
        },
        responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Successfully retrieved matching posts",
                content = @io.swagger.v3.oas.annotations.media.Content(
                    mediaType = "application/json",
                    schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = Page.class)
                )
            )
        }
    )
    public ResponseEntity<Page<PostResponse>> searchPosts(
            @RequestParam String keyword,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(postService.searchPosts(keyword, pageable));
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Get post by ID",
        description = "Retrieve a specific post by its ID",
        responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Successfully retrieved post",
                content = @io.swagger.v3.oas.annotations.media.Content(
                    mediaType = "application/json",
                    schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = PostResponse.class)
                )
            )
        }
    )
    public ResponseEntity<PostResponse> getPostById(@PathVariable Long id) {
        return ResponseEntity.ok(postService.getPostById(id));
    }

    @PostMapping
    @Operation(
        summary = "Create a new post",
        description = "Create a new blog post",
        responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "201",
                description = "Post created successfully",
                content = @io.swagger.v3.oas.annotations.media.Content(
                    mediaType = "application/json",
                    schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = PostResponse.class)
                )
            )
        }
    )
    public ResponseEntity<PostResponse> createPost(@Valid @RequestBody PostRequest postRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(postService.createPost(postRequest));
    }

    @PutMapping("/{id}")
    @Operation(
        summary = "Update an existing post",
        description = "Update a specific post by its ID",
        responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Post updated successfully",
                content = @io.swagger.v3.oas.annotations.media.Content(
                    mediaType = "application/json",
                    schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = PostResponse.class)
                )
            )
        }
    )
    public ResponseEntity<PostResponse> updatePost(
            @PathVariable Long id,
            @Valid @RequestBody PostRequest postRequest) {
        return ResponseEntity.ok(postService.updatePost(id, postRequest));
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Delete a post",
        description = "Delete a specific post by its ID",
        responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "204",
                description = "Post deleted successfully"
            )
        }
    )
    public ResponseEntity<Void> deletePost(@PathVariable Long id) {
        postService.deletePost(id);
        return ResponseEntity.noContent().build();
    }
}