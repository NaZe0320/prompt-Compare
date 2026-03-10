package com.example.boardPrompt.post.application;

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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetPostService")
class GetPostServiceTest {

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private GetPostService getPostService;

    @Test
    @DisplayName("getById 시 존재하면 Post를 반환한다")
    void getById_found() {
        Long id = 1L;
        Post post = Post.create("제목", "내용", 1L);
        when(postRepository.findById(id)).thenReturn(Optional.of(post));

        Optional<Post> result = getPostService.getById(id);

        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("제목");
        verify(postRepository).findById(id);
    }

    @Test
    @DisplayName("getById 시 없으면 empty를 반환한다")
    void getById_notFound() {
        Long id = 999L;
        when(postRepository.findById(id)).thenReturn(Optional.empty());

        Optional<Post> result = getPostService.getById(id);

        assertThat(result).isEmpty();
        verify(postRepository).findById(id);
    }
}
