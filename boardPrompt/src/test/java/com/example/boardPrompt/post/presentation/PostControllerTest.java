package com.example.boardPrompt.post.presentation;

import com.example.boardPrompt.post.application.CreatePostService;
import com.example.boardPrompt.post.application.DeletePostService;
import com.example.boardPrompt.post.application.GetPostListService;
import com.example.boardPrompt.post.application.GetPostService;
import com.example.boardPrompt.post.application.UpdatePostService;
import com.example.boardPrompt.post.domain.Post;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PostController.class)
@Import(com.example.boardPrompt.global.exception.GlobalExceptionHandler.class)
@DisplayName("PostController")
class PostControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CreatePostService createPostService;
    @MockBean
    private GetPostListService getPostListService;
    @MockBean
    private GetPostService getPostService;
    @MockBean
    private UpdatePostService updatePostService;
    @MockBean
    private DeletePostService deletePostService;

    @Test
    @DisplayName("POST /api/posts - 201 및 생성된 게시글 반환")
    @WithMockUser
    void create_returns201() throws Exception {
        CreatePostRequest request = new CreatePostRequest("제목", "내용", 1L);
        Post post = Post.create("제목", "내용", 1L);
        when(createPostService.create("제목", "내용", 1L)).thenReturn(post);

        mockMvc.perform(post("/api/posts")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("제목"))
                .andExpect(jsonPath("$.content").value("내용"))
                .andExpect(jsonPath("$.authorId").value(1));

        verify(createPostService).create("제목", "내용", 1L);
    }

    @Test
    @DisplayName("POST /api/posts - validation 실패 시 400")
    @WithMockUser
    void create_validationFail_returns400() throws Exception {
        String body = "{\"title\":\"\",\"content\":\"\",\"authorId\":null}";

        mockMvc.perform(post("/api/posts")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/posts - 200 및 목록 반환")
    @WithMockUser
    void list_returns200() throws Exception {
        Post post = Post.create("제목", "내용", 1L);
        when(getPostListService.getList()).thenReturn(List.of(post));

        mockMvc.perform(get("/api/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].title").value("제목"));

        verify(getPostListService).getList();
    }

    @Test
    @DisplayName("GET /api/posts/{id} - 존재 시 200")
    @WithMockUser
    void getById_found_returns200() throws Exception {
        Long id = 1L;
        Post post = Post.create("제목", "내용", 1L);
        when(getPostService.getById(id)).thenReturn(Optional.of(post));

        mockMvc.perform(get("/api/posts/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("제목"));

        verify(getPostService).getById(id);
    }

    @Test
    @DisplayName("GET /api/posts/{id} - 없을 시 404")
    @WithMockUser
    void getById_notFound_returns404() throws Exception {
        when(getPostService.getById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/posts/{id}", 999))
                .andExpect(status().isNotFound());

        verify(getPostService).getById(999L);
    }

    @Test
    @DisplayName("GET /api/posts/{id} - id가 0 이하일 때 400")
    @WithMockUser
    void getById_invalidId_returns400() throws Exception {
        mockMvc.perform(get("/api/posts/{id}", 0))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT /api/posts/{id} - X-Author-Id 없으면 403")
    @WithMockUser
    void update_noHeader_returns403() throws Exception {
        UpdatePostRequest request = new UpdatePostRequest("제목", "내용");

        mockMvc.perform(put("/api/posts/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("PUT /api/posts/{id} - 작성자일 때 200")
    @WithMockUser
    void update_success_returns200() throws Exception {
        Long id = 1L;
        Long authorId = 1L;
        UpdatePostRequest request = new UpdatePostRequest("새 제목", "새 내용");
        Post post = Post.create("제목", "내용", authorId);
        post.update("새 제목", "새 내용");
        when(updatePostService.update(eq(id), eq("새 제목"), eq("새 내용"), eq(authorId)))
                .thenReturn(Optional.of(post));

        mockMvc.perform(put("/api/posts/{id}", id)
                        .with(csrf())
                        .header("X-Author-Id", authorId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("새 제목"));

        verify(updatePostService).update(id, "새 제목", "새 내용", authorId);
    }

    @Test
    @DisplayName("DELETE /api/posts/{id} - X-Author-Id 없으면 403")
    @WithMockUser
    void delete_noHeader_returns403() throws Exception {
        mockMvc.perform(delete("/api/posts/1").with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("DELETE /api/posts/{id} - 작성자일 때 204")
    @WithMockUser
    void delete_success_returns204() throws Exception {
        when(deletePostService.delete(1L, 1L)).thenReturn(true);

        mockMvc.perform(delete("/api/posts/1")
                        .with(csrf())
                        .header("X-Author-Id", 1))
                .andExpect(status().isNoContent());

        verify(deletePostService).delete(1L, 1L);
    }
}
