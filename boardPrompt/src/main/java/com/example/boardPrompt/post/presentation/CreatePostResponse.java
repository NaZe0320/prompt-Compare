package com.example.boardPrompt.post.presentation;

import com.example.boardPrompt.post.domain.Post;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CreatePostResponse {

    private Long id;
    private String title;
    private String content;
    private LocalDateTime createdAt;
    private Long authorId;

    public static CreatePostResponse from(Post post) {
        return new CreatePostResponse(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getCreatedAt(),
                post.getAuthorId()
        );
    }
}
