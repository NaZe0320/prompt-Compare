package com.example.boardPrompt.post.application;

import com.example.boardPrompt.post.domain.Post;
import com.example.boardPrompt.post.infrastructure.PostRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CreatePostService")
class CreatePostServiceTest {

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private CreatePostService createPostService;

    @Test
    @DisplayName("create 시 Post를 생성해 저장하고 반환한다")
    void create() {
        String title = "제목";
        String content = "내용";
        Long authorId = 1L;
        Post saved = Post.create(title, content, authorId);
        when(postRepository.save(any(Post.class))).thenReturn(saved);

        Post result = createPostService.create(title, content, authorId);

        assertThat(result.getTitle()).isEqualTo(title);
        assertThat(result.getContent()).isEqualTo(content);
        assertThat(result.getAuthorId()).isEqualTo(authorId);
        verify(postRepository).save(any(Post.class));
    }
}
