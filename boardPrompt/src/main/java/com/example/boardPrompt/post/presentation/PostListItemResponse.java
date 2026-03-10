package com.example.boardPrompt.post.presentation;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PostListItemResponse {

    private Long id;
    private String title;
    private String authorName;
    private LocalDateTime createdAt;
}
