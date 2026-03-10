package com.example.boardPrompt.post.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "posts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(length = 100)
    private String authorName;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private Post(String title, String content, String authorName) {
        this.title = title;
        this.content = content;
        this.authorName = authorName;
        this.createdAt = LocalDateTime.now();
    }

    public static Post create(String title, String content, String authorName) {
        return new Post(title, content, authorName);
    }

    public void update(String title, String content, String authorName) {
        this.title = title;
        this.content = content;
        this.authorName = authorName != null ? authorName : "";
    }
}
