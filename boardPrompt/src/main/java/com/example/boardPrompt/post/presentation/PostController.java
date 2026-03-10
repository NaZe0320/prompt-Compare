package com.example.boardPrompt.post.presentation;

import com.example.boardPrompt.post.application.CreatePostService;
import com.example.boardPrompt.post.application.DeletePostService;
import com.example.boardPrompt.post.application.GetPostListService;
import com.example.boardPrompt.post.application.GetPostService;
import com.example.boardPrompt.post.application.UpdatePostService;
import com.example.boardPrompt.post.domain.Post;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
@Validated
public class PostController {

    private final CreatePostService createPostService;
    private final GetPostListService getPostListService;
    private final GetPostService getPostService;
    private final UpdatePostService updatePostService;
    private final DeletePostService deletePostService;

    @PostMapping
    public ResponseEntity<CreatePostResponse> create(@Valid @RequestBody CreatePostRequest request) {
        Post post = createPostService.create(
                request.getTitle(),
                request.getContent(),
                request.getAuthorId()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(CreatePostResponse.from(post));
    }

    @GetMapping
    public ResponseEntity<List<CreatePostResponse>> list() {
        List<CreatePostResponse> body = getPostListService.getList().stream()
                .map(CreatePostResponse::from)
                .toList();
        return ResponseEntity.ok(body);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CreatePostResponse> getById(@PathVariable @Min(value = 1, message = "id must be positive") Long id) {
        return getPostService.getById(id)
                .map(CreatePostResponse::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable @Min(value = 1, message = "id must be positive") Long id,
            @RequestHeader(value = "X-Author-Id", required = false) Long requestAuthorId,
            @Valid @RequestBody UpdatePostRequest request) {
        if (requestAuthorId == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(java.util.Map.of("error", "Forbidden", "message", "X-Author-Id 헤더가 필요합니다."));
        }
        return updatePostService.update(id, request.getTitle(), request.getContent(), requestAuthorId)
                .map(CreatePostResponse::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @PathVariable @Min(value = 1, message = "id must be positive") Long id,
            @RequestHeader(value = "X-Author-Id", required = false) Long requestAuthorId) {
        if (requestAuthorId == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(java.util.Map.of("error", "Forbidden", "message", "X-Author-Id 헤더가 필요합니다."));
        }
        return deletePostService.delete(id, requestAuthorId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
