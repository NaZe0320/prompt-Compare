package com.example.boardPrompt.post.presentation;

import com.example.boardPrompt.post.application.PostService;
import com.example.boardPrompt.post.presentation.CreatePostRequest;
import com.example.boardPrompt.post.presentation.CreatePostResponse;
import com.example.boardPrompt.post.presentation.PostListItemResponse;
import com.example.boardPrompt.post.presentation.UpdatePostRequest;
import com.example.boardPrompt.global.security.SecurityConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PostController.class)
@Import(SecurityConfig.class)
@DisplayName("PostController API 테스트")
class PostControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PostService postService;

    @Test
    @DisplayName("POST /api/posts - 게시글 등록 성공 시 201과 응답 본문을 반환한다")
    void create() throws Exception {
        CreatePostRequest request = new CreatePostRequest("제목", "내용", "홍길동");
        CreatePostResponse response = new CreatePostResponse(1L, "제목", "내용", "홍길동", LocalDateTime.now());
        when(postService.create(any(CreatePostRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("제목"))
                .andExpect(jsonPath("$.content").value("내용"))
                .andExpect(jsonPath("$.authorName").value("홍길동"));
    }

    @Test
    @DisplayName("GET /api/posts - 목록 조회 시 200과 배열을 반환한다")
    void list() throws Exception {
        when(postService.findAll()).thenReturn(List.of(
                new PostListItemResponse(1L, "제목", "홍길동", LocalDateTime.now())
        ));

        mockMvc.perform(get("/api/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("제목"));
    }

    @Test
    @DisplayName("GET /api/posts/{id} - 존재하는 id 조회 시 200과 본문을 반환한다")
    void get_found() throws Exception {
        when(postService.findById(1L)).thenReturn(Optional.of(
                new CreatePostResponse(1L, "제목", "내용", "홍길동", LocalDateTime.now())
        ));

        mockMvc.perform(get("/api/posts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("제목"));
    }

    @Test
    @DisplayName("GET /api/posts/{id} - 존재하지 않는 id 조회 시 404를 반환한다")
    void get_notFound() throws Exception {
        when(postService.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/posts/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /api/posts/{id} - 작성자일 때 수정 시 200을 반환한다")
    void update_success() throws Exception {
        UpdatePostRequest request = new UpdatePostRequest("수정 제목", "수정 내용", "홍길동");
        CreatePostResponse response = new CreatePostResponse(1L, "수정 제목", "수정 내용", "홍길동", LocalDateTime.now());
        when(postService.update(eq(1L), any(UpdatePostRequest.class), eq("홍길동"))).thenReturn(Optional.of(response));

        mockMvc.perform(put("/api/posts/1")
                        .header("X-Author-Name", "홍길동")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("수정 제목"));
    }

    @Test
    @DisplayName("PUT /api/posts/{id} - 존재하지 않는 id 수정 시 404를 반환한다")
    void update_notFound() throws Exception {
        UpdatePostRequest request = new UpdatePostRequest("수정 제목", "수정 내용", "홍길동");
        when(postService.update(eq(999L), any(UpdatePostRequest.class), eq("홍길동"))).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/posts/999")
                        .header("X-Author-Name", "홍길동")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /api/posts/{id} - 작성자일 때 삭제 시 204를 반환한다")
    void delete_success() throws Exception {
        when(postService.deleteById(1L, "홍길동")).thenReturn(true);

        mockMvc.perform(delete("/api/posts/1").header("X-Author-Name", "홍길동"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /api/posts/{id} - 존재하지 않는 id 삭제 시 404를 반환한다")
    void delete_notFound() throws Exception {
        when(postService.deleteById(999L, "홍길동")).thenReturn(false);

        mockMvc.perform(delete("/api/posts/999").header("X-Author-Name", "홍길동"))
                .andExpect(status().isNotFound());
    }
}
