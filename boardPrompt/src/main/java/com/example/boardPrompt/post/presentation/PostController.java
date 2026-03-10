package com.example.boardPrompt.post.presentation;

import com.example.boardPrompt.post.application.CreatePostService;
import com.example.boardPrompt.post.domain.Post;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final CreatePostService createPostService;

    @PostMapping
    public ResponseEntity<CreatePostResponse> create(@Valid @RequestBody CreatePostRequest request) {
        Post post = createPostService.create(request.getTitle(), request.getContent());
        return ResponseEntity.status(HttpStatus.CREATED).body(CreatePostResponse.from(post));
    }
}
