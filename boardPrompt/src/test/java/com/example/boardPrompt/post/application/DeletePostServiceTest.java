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
@DisplayName("DeletePostService")
class DeletePostServiceTest {

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private DeletePostService deletePostService;

    @Test
    @DisplayName("작성자일 때 delete 시 true를 반환하고 삭제한다")
    void delete_success() {
        Long id = 1L;
        Long authorId = 1L;
        Post post = Post.create("제목", "내용", authorId);
        when(postRepository.findById(id)).thenReturn(Optional.of(post));

        boolean result = deletePostService.delete(id, authorId);

        assertThat(result).isTrue();
        verify(postRepository).delete(post);
    }

    @Test
    @DisplayName("게시글이 없으면 false를 반환한다")
    void delete_notFound() {
        Long id = 999L;
        when(postRepository.findById(id)).thenReturn(Optional.empty());

        boolean result = deletePostService.delete(id, 1L);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("작성자가 아니면 ForbiddenException을 던진다")
    void delete_forbidden() {
        Long id = 1L;
        Post post = Post.create("제목", "내용", 1L);
        when(postRepository.findById(id)).thenReturn(Optional.of(post));

        assertThatThrownBy(() -> deletePostService.delete(id, 2L))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("작성자만 삭제");
    }
}
