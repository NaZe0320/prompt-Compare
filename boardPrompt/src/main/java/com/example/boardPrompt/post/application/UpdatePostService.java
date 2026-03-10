package com.example.boardPrompt.post.application;

import com.example.boardPrompt.global.exception.ForbiddenException;
import com.example.boardPrompt.post.domain.Post;
import com.example.boardPrompt.post.infrastructure.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdatePostService {

    private final PostRepository postRepository;

    public Optional<Post> update(Long id, String title, String content, Long requestAuthorId) {
        Post post = postRepository.findById(id)
                .orElse(null);
        if (post == null) {
            return Optional.empty();
        }
        if (post.getAuthorId() == null || !post.getAuthorId().equals(requestAuthorId)) {
            throw new ForbiddenException("작성자만 수정할 수 있습니다.");
        }
        post.update(title, content);
        return Optional.of(postRepository.save(post));
    }
}
