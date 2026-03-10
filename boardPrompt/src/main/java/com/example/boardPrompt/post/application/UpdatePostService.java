package com.example.boardPrompt.post.application;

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

    public Optional<Post> update(Long id, String title, String content) {
        return postRepository.findById(id)
                .map(post -> {
                    post.update(title, content);
                    return postRepository.save(post);
                });
    }
}
