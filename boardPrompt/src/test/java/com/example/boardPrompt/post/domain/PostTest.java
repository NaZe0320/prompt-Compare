package com.example.boardPrompt.post.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Post 도메인 테스트")
class PostTest {

    @Test
    @DisplayName("create로 게시글을 생성하면 제목·내용·작성자가 설정되고 createdAt이 있다")
    void create() {
        Post post = Post.create("제목", "내용", "홍길동");

        assertThat(post.getTitle()).isEqualTo("제목");
        assertThat(post.getContent()).isEqualTo("내용");
        assertThat(post.getAuthorName()).isEqualTo("홍길동");
        assertThat(post.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("update로 제목·내용·작성자를 수정할 수 있다")
    void update() {
        Post post = Post.create("제목", "내용", "홍길동");

        post.update("새 제목", "새 내용", "김철수");

        assertThat(post.getTitle()).isEqualTo("새 제목");
        assertThat(post.getContent()).isEqualTo("새 내용");
        assertThat(post.getAuthorName()).isEqualTo("김철수");
    }

    @Test
    @DisplayName("update 시 authorName이 null이면 빈 문자열로 저장된다")
    void update_authorNameNull() {
        Post post = Post.create("제목", "내용", "홍길동");

        post.update("제목2", "내용2", null);

        assertThat(post.getAuthorName()).isEqualTo("");
    }
}
