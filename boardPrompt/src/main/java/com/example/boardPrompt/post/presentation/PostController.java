package com.example.boardPrompt.post.presentation;

import com.example.boardPrompt.post.application.PostService;
import com.example.boardPrompt.global.exception.ErrorResponse;
import com.example.boardPrompt.global.exception.ForbiddenException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping
    public ResponseEntity<CreatePostResponse> create(@Valid @RequestBody CreatePostRequest request) {
        CreatePostResponse response = postService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<PostListItemResponse>> list() {
        return ResponseEntity.ok(postService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CreatePostResponse> get(@PathVariable Long id) {
        return postService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePostRequest request,
            @RequestHeader(value = "X-Author-Name", required = false) String requestedBy) {
        try {
            String author = requestedBy != null ? requestedBy.trim() : "";
            return postService.update(id, request, author)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (ForbiddenException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ErrorResponse.forbidden(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @PathVariable Long id,
            @RequestHeader(value = "X-Author-Name", required = false) String requestedBy) {
        try {
            String author = requestedBy != null ? requestedBy.trim() : "";
            return postService.deleteById(id, author)
                    ? ResponseEntity.noContent().build()
                    : ResponseEntity.notFound().build();
        } catch (ForbiddenException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ErrorResponse.forbidden(e.getMessage()));
        }
    }
}
