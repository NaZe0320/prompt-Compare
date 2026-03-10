package com.example.boardPrompt.post.application;

import com.example.boardPrompt.global.exception.ForbiddenException;
import com.example.boardPrompt.post.domain.Post;
import com.example.boardPrompt.post.infrastructure.PostRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("UpdatePostService")
class UpdatePostServiceTest {

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private UpdatePostService updatePostService;

    @Test
    @DisplayName("작성자일 때 update 시 수정된 Post를 반환한다")
    void update_success() {
        Long id = 1L;
        Long authorId = 1L;
        Post post = Post.create("제목", "내용", authorId);
        when(postRepository.findById(id)).thenReturn(Optional.of(post));
        when(postRepository.save(post)).thenReturn(post);

        Optional<Post> result = updatePostService.update(id, "새 제목", "새 내용", authorId);

        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("새 제목");
        assertThat(result.get().getContent()).isEqualTo("새 내용");
        verify(postRepository).save(post);
    }

    @Test
    @DisplayName("게시글이 없으면 empty를 반환한다")
    void update_notFound() {
        Long id = 999L;
        when(postRepository.findById(id)).thenReturn(Optional.empty());

        Optional<Post> result = updatePostService.update(id, "제목", "내용", 1L);

        assertThat(result).isEmpty();
        verify(postRepository).findById(id);
    }

    @Test
    @DisplayName("작성자가 아니면 ForbiddenException을 던진다")
    void update_forbidden() {
        Long id = 1L;
        Post post = Post.create("제목", "내용", 1L);
        when(postRepository.findById(id)).thenReturn(Optional.of(post));

        assertThatThrownBy(() -> updatePostService.update(id, "제목", "내용", 2L))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("작성자만 수정");
    }
}
