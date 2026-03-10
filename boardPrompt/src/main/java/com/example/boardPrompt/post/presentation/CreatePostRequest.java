package com.example.boardPrompt.post.presentation;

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
    @Size(max = 500)
    private String title;

    @NotBlank(message = "content is required")
    private String content;

    @NotNull(message = "authorId is required")
    private Long authorId;
}
