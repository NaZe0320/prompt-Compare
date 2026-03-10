package com.example.boardPrompt.post.application;

import com.example.boardPrompt.post.domain.Post;
import com.example.boardPrompt.post.infrastructure.PostRepository;
import com.example.boardPrompt.post.presentation.CreatePostRequest;
import com.example.boardPrompt.post.presentation.CreatePostResponse;
import com.example.boardPrompt.post.presentation.PostListItemResponse;
import com.example.boardPrompt.post.presentation.UpdatePostRequest;
import com.example.boardPrompt.global.exception.ForbiddenException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PostService 테스트")
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private PostService postService;

    private Post post;
    private CreatePostRequest createRequest;
    private UpdatePostRequest updateRequest;

    @BeforeEach
    void setUp() {
        post = Post.create("제목", "내용", "홍길동");
        createRequest = new CreatePostRequest("제목", "내용", "홍길동");
        updateRequest = new UpdatePostRequest("수정 제목", "수정 내용", "홍길동");
    }

    @Test
    @DisplayName("게시글 등록 시 저장된 응답을 반환한다")
    void create() {
        Post saved = Post.create("제목", "내용", "홍길동");
        when(postRepository.save(any(Post.class))).thenReturn(saved);

        CreatePostResponse result = postService.create(createRequest);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("제목");
        assertThat(result.getContent()).isEqualTo("내용");
        assertThat(result.getAuthorName()).isEqualTo("홍길동");
        verify(postRepository).save(any(Post.class));
    }

    @Test
    @DisplayName("목록 조회 시 최신순으로 반환한다")
    void findAll() {
        when(postRepository.findAll(any(Sort.class))).thenReturn(List.of(post));

        List<PostListItemResponse> result = postService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("제목");
        assertThat(result.get(0).getAuthorName()).isEqualTo("홍길동");
    }

    @Test
    @DisplayName("id로 조회 시 존재하면 응답을 반환한다")
    void findById_found() {
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));

        Optional<CreatePostResponse> result = postService.findById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("제목");
        assertThat(result.get().getContent()).isEqualTo("내용");
    }

    @Test
    @DisplayName("id로 조회 시 없으면 empty를 반환한다")
    void findById_notFound() {
        when(postRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<CreatePostResponse> result = postService.findById(999L);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("작성자일 때 수정하면 수정된 응답을 반환한다")
    void update_success() {
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(postRepository.save(any(Post.class))).thenReturn(post);

        Optional<CreatePostResponse> result = postService.update(1L, updateRequest, "홍길동");

        assertThat(result).isPresent();
        verify(postRepository).save(post);
    }

    @Test
    @DisplayName("존재하지 않는 id로 수정하면 empty를 반환한다")
    void update_notFound() {
        when(postRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<CreatePostResponse> result = postService.update(999L, updateRequest, "홍길동");

        assertThat(result).isEmpty();
        verify(postRepository, never()).save(any());
    }

    @Test
    @DisplayName("작성자가 아닐 때 수정하면 ForbiddenException이 발생한다")
    void update_forbidden() {
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));

        assertThatThrownBy(() -> postService.update(1L, updateRequest, "다른사람"))
                .isInstanceOf(ForbiddenException.class)
                .hasMessage("작성자만 수정할 수 있습니다.");
        verify(postRepository, never()).save(any());
    }

    @Test
    @DisplayName("작성자일 때 삭제하면 true를 반환한다")
    void deleteById_success() {
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        doNothing().when(postRepository).deleteById(1L);

        boolean result = postService.deleteById(1L, "홍길동");

        assertThat(result).isTrue();
        verify(postRepository).deleteById(1L);
    }

    @Test
    @DisplayName("존재하지 않는 id로 삭제하면 false를 반환한다")
    void deleteById_notFound() {
        when(postRepository.findById(999L)).thenReturn(Optional.empty());

        boolean result = postService.deleteById(999L, "홍길동");

        assertThat(result).isFalse();
        verify(postRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("작성자가 아닐 때 삭제하면 ForbiddenException이 발생한다")
    void deleteById_forbidden() {
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));

        assertThatThrownBy(() -> postService.deleteById(1L, "다른사람"))
                .isInstanceOf(ForbiddenException.class)
                .hasMessage("작성자만 삭제할 수 있습니다.");
        verify(postRepository, never()).deleteById(any());
    }
}
