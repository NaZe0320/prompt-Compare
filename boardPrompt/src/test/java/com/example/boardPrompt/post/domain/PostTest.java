package com.example.boardPrompt.post.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Post 도메인")
class PostTest {

    @Test
    @DisplayName("create로 게시글을 생성하면 title, content, authorId, createdAt이 설정된다")
    void create() {
        String title = "제목";
        String content = "내용";
        Long authorId = 1L;

        Post post = Post.create(title, content, authorId);

        assertThat(post.getTitle()).isEqualTo(title);
        assertThat(post.getContent()).isEqualTo(content);
        assertThat(post.getAuthorId()).isEqualTo(authorId);
        assertThat(post.getCreatedAt()).isNotNull();
        assertThat(post.getId()).isNull();
    }

    @Test
    @DisplayName("update로 title과 content를 변경한다")
    void update() {
        Post post = Post.create("제목1", "내용1", 1L);
        String newTitle = "수정 제목";
        String newContent = "수정 내용";

        post.update(newTitle, newContent);

        assertThat(post.getTitle()).isEqualTo(newTitle);
        assertThat(post.getContent()).isEqualTo(newContent);
    }
}
