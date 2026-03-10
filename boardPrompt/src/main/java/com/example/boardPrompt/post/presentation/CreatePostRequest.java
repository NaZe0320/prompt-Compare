package com.example.boardPrompt.post.presentation;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CreatePostRequest {

    @NotBlank(message = "title is required")
    @Size(min = 1, max = 500, message = "title must be between 1 and 500 characters")
    private String title;

    @NotBlank(message = "content is required")
    @Size(min = 1, max = 10000, message = "content must be between 1 and 10000 characters")
    private String content;

    @NotNull(message = "authorId is required")
    @Min(value = 1, message = "authorId must be positive")
    private Long authorId;
}
