package com.example.boardPrompt.post.application;

import com.example.boardPrompt.post.domain.Post;
import com.example.boardPrompt.post.infrastructure.PostRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetPostListService")
class GetPostListServiceTest {

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private GetPostListService getPostListService;

    @Test
    @DisplayName("getList 시 최신순 목록을 반환한다")
    void getList() {
        Post post1 = Post.create("제목1", "내용1", 1L);
        Post post2 = Post.create("제목2", "내용2", 1L);
        when(postRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(post2, post1));

        List<Post> result = getPostListService.getList();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getTitle()).isEqualTo("제목2");
        assertThat(result.get(1).getTitle()).isEqualTo("제목1");
        verify(postRepository).findAllByOrderByCreatedAtDesc();
    }
}
